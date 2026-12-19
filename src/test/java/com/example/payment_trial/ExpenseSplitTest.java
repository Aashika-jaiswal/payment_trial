package com.example.payment_trial;

import com.example.payment_trial.service.ExpenseService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExpenseSplitTest {

    @Test
    void splitAlwaysSumsToTotal() {
        List<BigDecimal> shares = ExpenseService.splitEqually(new BigDecimal("100.00"), 3);
        assertEquals(List.of(new BigDecimal("33.34"), new BigDecimal("33.33"), new BigDecimal("33.33")), shares);
        assertEquals(new BigDecimal("100.00"), shares.stream().reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    @Test
    void evenSplit() {
        assertEquals(List.of(new BigDecimal("50.00"), new BigDecimal("50.00")),
                ExpenseService.splitEqually(new BigDecimal("100.00"), 2));
    }
}
