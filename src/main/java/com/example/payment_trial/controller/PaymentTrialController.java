package com.example.payment_trial.controller;

import com.example.payment_trial.dto.*;
import com.example.payment_trial.model.*;
import com.example.payment_trial.service.ExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class PaymentTrialController {

    private final ExpenseService service;

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public User createUser(@Valid @RequestBody CreateUserRequest req) {
        return service.createUser(req);
    }

    @PostMapping("/groups")
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseGroup createGroup(@Valid @RequestBody CreateGroupRequest req) {
        return service.createGroup(req);
    }

    @PostMapping("/expenses")
    @ResponseStatus(HttpStatus.CREATED)
    public Expense addExpense(@Valid @RequestBody CreateExpenseRequest req) {
        return service.addExpense(req);
    }

    @GetMapping("/groups/{groupId}/expenses")
    public List<Expense> groupExpenses(@PathVariable Long groupId) {
        return service.getGroupExpenses(groupId);
    }

    @GetMapping("/users/{userId}/balance")
    public UserBalanceResponse userBalance(@PathVariable Long userId) {
        return service.getUserBalance(userId);
    }

    @GetMapping("/groups/{groupId}/balances")
    public List<UserBalanceResponse> groupBalances(@PathVariable Long groupId) {
        return service.getGroupBalances(groupId);
    }
}
