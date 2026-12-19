package com.example.payment_trial.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateExpenseRequest {
    @NotBlank
    private String description;

    @NotNull @DecimalMin("0.01")
    private BigDecimal amount;

    @NotNull
    private Long paidById;

    @NotNull
    private Long groupId;

    /** Users who share the expense. If empty or missing, all group members share it. */
    private List<Long> participantIds;
}
