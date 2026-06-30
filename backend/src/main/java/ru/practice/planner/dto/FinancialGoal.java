package ru.practice.planner.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class FinancialGoal {
    private String name;
    private BigDecimal totalAmount;
    private BigDecimal monthlySavings;
}
