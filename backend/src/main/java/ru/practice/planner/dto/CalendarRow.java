package ru.practice.planner.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CalendarRow { // выходные данные
    private LocalDate date;
    private BigDecimal salary;
    private BigDecimal monthlyPayment;
    private BigDecimal annualPayment;
    private BigDecimal dailySpendingLimit;
    private BigDecimal goalStatus;
}
