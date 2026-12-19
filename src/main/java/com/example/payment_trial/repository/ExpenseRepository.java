package com.example.payment_trial.repository;

import com.example.payment_trial.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByGroupId(Long groupId);

    @Query("select coalesce(sum(e.amount), 0) from Expense e where e.paidBy.id = :userId")
    BigDecimal totalPaidByUser(@Param("userId") Long userId);

    @Query("select coalesce(sum(e.amount), 0) from Expense e where e.paidBy.id = :userId and e.group.id = :groupId")
    BigDecimal totalPaidByUserInGroup(@Param("userId") Long userId, @Param("groupId") Long groupId);
}
