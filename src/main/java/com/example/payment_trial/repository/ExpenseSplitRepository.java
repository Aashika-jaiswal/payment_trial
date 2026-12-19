package com.example.payment_trial.repository;

import com.example.payment_trial.model.ExpenseSplit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface ExpenseSplitRepository extends JpaRepository<ExpenseSplit, Long> {

    @Query("select coalesce(sum(s.amountOwed), 0) from ExpenseSplit s where s.user.id = :userId")
    BigDecimal totalOwedByUser(@Param("userId") Long userId);

    @Query("select coalesce(sum(s.amountOwed), 0) from ExpenseSplit s where s.user.id = :userId and s.expense.group.id = :groupId")
    BigDecimal totalOwedByUserInGroup(@Param("userId") Long userId, @Param("groupId") Long groupId);
}
