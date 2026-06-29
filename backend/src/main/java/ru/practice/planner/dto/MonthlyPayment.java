package ru.practice.planner.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class MonthlyPayment {
    private String name;
    private BigDecimal amount;
    private int dayOfPayment;
}
