package com.example.payment_trial.service;

import com.example.payment_trial.dto.*;
import com.example.payment_trial.model.*;
import com.example.payment_trial.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final UserRepository userRepository;
    private final ExpenseGroupRepository groupRepository;
    private final ExpenseRepository expenseRepository;
    private final ExpenseSplitRepository splitRepository;

    public User createUser(CreateUserRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        return userRepository.save(user);
    }

    public ExpenseGroup createGroup(CreateGroupRequest req) {
        List<User> users = userRepository.findAllById(req.getMemberIds());
        if (users.size() != new HashSet<>(req.getMemberIds()).size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more members not found");
        }
        ExpenseGroup group = new ExpenseGroup();
        group.setName(req.getName());
        group.getMembers().addAll(users);
        return groupRepository.save(group);
    }

    @Transactional
    public Expense addExpense(CreateExpenseRequest req) {
        User payer = getUser(req.getPaidById());
        ExpenseGroup group = groupRepository.findById(req.getGroupId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));

        if (!group.getMembers().contains(payer)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payer is not in the group");
        }

        List<User> participants;
        if (req.getParticipantIds() == null || req.getParticipantIds().isEmpty()) {
            participants = new ArrayList<>(group.getMembers());
        } else {
            participants = userRepository.findAllById(new HashSet<>(req.getParticipantIds()));
            if (participants.size() != new HashSet<>(req.getParticipantIds()).size()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more participants not found");
            }
            if (!group.getMembers().containsAll(participants)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Participant is not in the group");
            }
        }

        BigDecimal total = req.getAmount().setScale(2, RoundingMode.HALF_UP);

        Expense expense = new Expense();
        expense.setDescription(req.getDescription());
        expense.setAmount(total);
        expense.setPaidBy(payer);
        expense.setGroup(group);

        List<BigDecimal> shares = splitEqually(total, participants.size());
        for (int i = 0; i < participants.size(); i++) {
            ExpenseSplit split = new ExpenseSplit();
            split.setExpense(expense);
            split.setUser(participants.get(i));
            split.setAmountOwed(shares.get(i));
            expense.getSplits().add(split);
        }
        return expenseRepository.save(expense);
    }

    /**
     * Splits an amount into n shares in paise/cents so that the shares always add up
     * exactly to the total. Leftover cents go one each to the first few people.
     * e.g. 100.00 / 3 -> 33.34, 33.33, 33.33
     */
    public static List<BigDecimal> splitEqually(BigDecimal total, int n) {
        long totalCents = total.movePointRight(2).longValueExact();
        long base = totalCents / n;
        long remainder = totalCents % n;
        List<BigDecimal> shares = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            long cents = base + (i < remainder ? 1 : 0);
            shares.add(BigDecimal.valueOf(cents, 2));
        }
        return shares;
    }

    public List<Expense> getGroupExpenses(Long groupId) {
        return expenseRepository.findByGroupId(groupId);
    }

    public UserBalanceResponse getUserBalance(Long userId) {
        User user = getUser(userId);
        return build(user, expenseRepository.totalPaidByUser(userId), splitRepository.totalOwedByUser(userId));
    }

    public List<UserBalanceResponse> getGroupBalances(Long groupId) {
        ExpenseGroup group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        List<UserBalanceResponse> result = new ArrayList<>();
        for (User u : group.getMembers()) {
            result.add(build(u,
                    expenseRepository.totalPaidByUserInGroup(u.getId(), groupId),
                    splitRepository.totalOwedByUserInGroup(u.getId(), groupId)));
        }
        return result;
    }

    private UserBalanceResponse build(User u, BigDecimal paid, BigDecimal owed) {
        return new UserBalanceResponse(u.getId(), u.getName(), paid, owed, paid.subtract(owed));
    }

    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User " + id + " not found"));
    }
}
