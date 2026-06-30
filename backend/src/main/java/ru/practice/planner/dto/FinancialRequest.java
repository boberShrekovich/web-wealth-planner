package ru.practice.planner.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class FinancialRequest {
    private BigDecimal salaryAmount;
    private BigDecimal secondSalaryAmount;
    private int salaryDay;
    private Integer secondSalaryDay;
    private FinancialGoal financialGoal;
    private List<MonthlyPayment> monthlyPayments;
    private List<AnnualPayment> annualPayments;
}
