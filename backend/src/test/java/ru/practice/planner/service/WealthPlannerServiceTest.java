package ru.practice.planner.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import ru.practice.planner.dto.CalendarRow;
import ru.practice.planner.dto.FinancialGoal;
import ru.practice.planner.dto.FinancialRequest;
import ru.practice.planner.dto.MonthlyPayment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class WealthPlannerServiceTest {

    private WealthPlannerService plannerService;

    @BeforeEach
    public void setUp() {
        plannerService = new WealthPlannerService();
    }

    @Test
    void shouldCalculateCorrectFinancialPlan() {
        FinancialRequest request = new FinancialRequest();

        request.setSalaryAmount(BigDecimal.valueOf(100_000));
        request.setSecondSalaryAmount(null);
        request.setSalaryDay(11);
        request.setSecondSalaryDay(null);

        FinancialGoal goal = new FinancialGoal();

        goal.setName("Fishing reel");
        goal.setTotalAmount(BigDecimal.valueOf(60_000));
        goal.setMonthlySavings(BigDecimal.valueOf(20_000));
        request.setFinancialGoal(goal);

        List<MonthlyPayment> monthlyPaymentList = new ArrayList<>();
        MonthlyPayment monthlyPayment = new MonthlyPayment();

        monthlyPayment.setName("Internet");
        monthlyPayment.setAmount(BigDecimal.valueOf(5000));
        monthlyPayment.setDayOfPayment(15);

        monthlyPaymentList.add(monthlyPayment);
        request.setMonthlyPayments(monthlyPaymentList);

        request.setAnnualPayments(new ArrayList<>());


        List<CalendarRow> result = plannerService.calculatePlan(request);

        assertNotNull(result, "The calendar must not be null");
        assertFalse(result.isEmpty(), "The calendar must not be empty");

        assertTrue(result.size() >= 89 && result.size() <= 93, "The calculation period should be around 3 months");

        CalendarRow firstDay = result.get(0);
        assertEquals(LocalDate.now(), firstDay.getDate());
    }

    @Test
    void shouldThrowExceptionWhenBudgetIsIncorrect() {
        FinancialRequest request = new FinancialRequest();

        request.setSalaryAmount(BigDecimal.valueOf(30_000));
        request.setSalaryDay(11);

        FinancialGoal goal = new FinancialGoal();

        goal.setMonthlySavings(BigDecimal.valueOf(60_000));
        goal.setTotalAmount(BigDecimal.valueOf(100_000));
        request.setFinancialGoal(goal);

        request.setMonthlyPayments(new ArrayList<>());
        request.setAnnualPayments(new ArrayList<>());

        assertThrows(IllegalArgumentException.class, () -> {
            plannerService.calculatePlan(request);
        });

    }

    @Test
    void correctReschedulingOfSalaryPaymentFromWeekendToFriday() {
        FinancialRequest request = new FinancialRequest();

        request.setSalaryDay(11);
        request.setSalaryAmount(BigDecimal.valueOf(100_000));

        FinancialGoal goal = new FinancialGoal();

        goal.setTotalAmount(BigDecimal.valueOf(20_000));
        goal.setMonthlySavings(BigDecimal.valueOf(20_000));
        request.setFinancialGoal(goal);

        request.setMonthlyPayments(new ArrayList<>());
        request.setAnnualPayments(new ArrayList<>());

        List<CalendarRow> result = plannerService.calculatePlan(request);

        boolean checkFriday = false;
        boolean checkSaturday = false;

        for (CalendarRow row : result) {
            LocalDate localDate = row.getDate();

            // пятница 10.07
            if (localDate.getYear() == 2026 && localDate.getMonthValue() == 7 && localDate.getDayOfMonth() == 10) {
                assertEquals(0, BigDecimal.valueOf(100_000).compareTo(row.getSalary()));
                checkFriday = true;
            }

            // суббота 11.07
            if (localDate.getYear() == 2026 && localDate.getMonthValue() == 7 && localDate.getDayOfMonth() == 11) {
                assertTrue(row.getSalary() == null || row.getSalary().compareTo(BigDecimal.ZERO) == 0);
                checkSaturday = true;
            }
        }

        assertTrue(checkFriday, "July 10 in the results");
        assertTrue(checkSaturday, "July 11 in the results");

    }

    @Test
    void verificationOfTheSecondSalaryProcessing() {
        FinancialRequest request = new FinancialRequest();

        request.setSalaryAmount(BigDecimal.valueOf(40_000));
        request.setSalaryDay(10);
        request.setSecondSalaryAmount(BigDecimal.valueOf(40_000));
        request.setSecondSalaryDay(25);

        FinancialGoal goal = new FinancialGoal();

        goal.setName("Fishing rod");
        goal.setMonthlySavings(BigDecimal.valueOf(10_000));
        goal.setTotalAmount(BigDecimal.valueOf(10_000));
        request.setFinancialGoal(goal);

        List<MonthlyPayment> monthlyPaymentList = new ArrayList<>();
        MonthlyPayment monthlyPayment = new MonthlyPayment();

        monthlyPayment.setName("Credit");
        monthlyPayment.setAmount(BigDecimal.valueOf(60_000));
        monthlyPayment.setDayOfPayment(15);

        monthlyPaymentList.add(monthlyPayment);
        request.setMonthlyPayments(monthlyPaymentList);

        request.setAnnualPayments(new ArrayList<>());

        List<CalendarRow> result = plannerService.calculatePlan(request);

        assertNotNull(result, "The calendar must not be null");
        assertFalse(result.isEmpty(), "The calendar must not be empty");

        boolean checkedSecondSalaryDay = false;

        for (CalendarRow row : result) {
            LocalDate localDate = row.getDate();

            if (localDate.getYear() == 2026 && localDate.getMonthValue() == 7 && localDate.getDayOfMonth() == 24) {
                assertEquals(0, BigDecimal.valueOf(40_000).compareTo(row.getSalary()));
                checkedSecondSalaryDay = true;
            }
        }

        assertTrue(checkedSecondSalaryDay,"Find the second payday");

    }

}
