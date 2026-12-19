package com.example.payment_trial.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class UserBalanceResponse {
    private Long userId;
    private String name;
    private BigDecimal totalPaid;
    private BigDecimal totalOwed;
    /** Positive = others owe this user; negative = this user owes others. */
    private BigDecimal netBalance;
}
