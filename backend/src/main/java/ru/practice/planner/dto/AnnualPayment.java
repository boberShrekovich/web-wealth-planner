package ru.practice.planner.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class AnnualPayment {
    private String name;
    private BigDecimal amount;
    private int dayOfPayment;
    private int monthOfPayment;
}
