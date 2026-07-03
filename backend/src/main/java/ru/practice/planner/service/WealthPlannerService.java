package ru.practice.planner.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.practice.planner.dto.AnnualPayment;
import ru.practice.planner.dto.CalendarRow;
import ru.practice.planner.dto.FinancialRequest;
import ru.practice.planner.dto.MonthlyPayment;
import ru.practice.planner.exception.UnprocessableEntityException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class WealthPlannerService {

    public List<CalendarRow> calculatePlan(FinancialRequest request) {
        validateRequest(
                request.getSalaryAmount(),
                request.getSecondSalaryAmount(),
                request.getFinancialGoal().getMonthlySavings(),
                request.getMonthlyPayments(),
                request.getAnnualPayments()
        );

        BigDecimal goalAmount = request.getFinancialGoal().getTotalAmount(); // полная стоимость цели
        BigDecimal monthlySavings = request.getFinancialGoal().getMonthlySavings(); // откладываемая сумма

        int monthToGoal = goalAmount.divide(monthlySavings, 0, RoundingMode.CEILING).intValue();

        LocalDate startDate = LocalDate.now();
        LocalDate finalDate = startDate.plusMonths(monthToGoal);

        log.info("Calculation. Duration in months: {}. Start date: {}, End date: {}",monthToGoal, startDate, finalDate);

        return generateCalendar(request, startDate, finalDate);

    }

    private void validateRequest(BigDecimal salary, BigDecimal secondSalary, BigDecimal monthlySavings,
                                 List<MonthlyPayment> monthlyPayments, List<AnnualPayment> annualPayments) {
        log.info("salary: {}", salary);
        log.info("secondSalary: {}", secondSalary);
        log.info("monthlySavings: {}", monthlySavings);
        log.info("monthlyPayments (amount): {}", monthlyPayments.size());
        for (MonthlyPayment mp : monthlyPayments) {
            log.info("  - name: {}, amount: {}, day: {}", mp.getName(), mp.getAmount(), mp.getDayOfPayment());
        }
        log.info("annualPayments (amount): {}", annualPayments.size());
        for (AnnualPayment ap : annualPayments) {
            log.info("  - name: {}, amount: {}, month: {}, day: {}", ap.getName(), ap.getAmount(), ap.getMonthOfPayment(), ap.getDayOfPayment());
        }

        BigDecimal totalSalary = salary;

        if (secondSalary != null) {
            totalSalary = secondSalary.add(salary);
        }

        log.info("totalSalary: {}", totalSalary);

        BigDecimal totalOfMonthlyPayments = monthlyPayments
                .stream()
                .map(MonthlyPayment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        log.info("totalOfMonthlyPayments: {}", totalOfMonthlyPayments);

        BigDecimal totalOfAnnualPayments = annualPayments
                .stream()
                .map(AnnualPayment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        log.info("totalOfAnnualPayments: {}", totalOfAnnualPayments);

        totalOfAnnualPayments = totalOfAnnualPayments.divide(BigDecimal.valueOf(12), 4, RoundingMode.HALF_UP);

        log.info("totalOfAnnualPayments (per month): {}", totalOfAnnualPayments);
        log.info("monthlySavings: {}", monthlySavings);

        BigDecimal totalAmount = totalOfMonthlyPayments.add(totalOfAnnualPayments).add(monthlySavings);

        log.info("totalAmount: {}", totalAmount);
        log.info(" {} < {} ?", totalSalary, totalAmount);

        // если зарплата меньше всех вычетов
        if (totalSalary.compareTo(totalAmount) < 0) {
            log.error("ERROR! totalSalary ({}) < totalAmount ({})", totalSalary, totalAmount);
            throw new UnprocessableEntityException("The total amount of monthly payments and contributions" +
                    " for the purpose exceeds your total income!!!");
        }

    }

    // перенос дат с выходных
    private LocalDate adjustDate(LocalDate localDate) {
        DayOfWeek dayOfWeek = localDate.getDayOfWeek();

        if (dayOfWeek == DayOfWeek.SATURDAY) {
            return localDate.minusDays(1);
        }

        if (dayOfWeek == DayOfWeek.SUNDAY) {
            return localDate.minusDays(2);
        }

        return localDate;
    }

    private List<CalendarRow> generateCalendar(
            FinancialRequest request,
            LocalDate currentDate,
            LocalDate finalDate) {

        List<CalendarRow> calendar = new ArrayList<>();
        BigDecimal balance = BigDecimal.ZERO;

        for (; !currentDate.isAfter(finalDate); currentDate = currentDate.plusDays(1)) {
            CalendarRow calendarRow = new CalendarRow();
            BigDecimal income = BigDecimal.ZERO; // доходы
            BigDecimal expenses = BigDecimal.ZERO; // месячные расходы
            BigDecimal annualExpenses = BigDecimal.ZERO;

            if (isPaymentDay(currentDate, request.getSalaryDay())) {
                balance = balance.add(request.getSalaryAmount());
                income = request.getSalaryAmount();
                balance = balance.subtract(request.getFinancialGoal().getMonthlySavings());
            }

            // проверка второй зарплаты
            if (request.getSecondSalaryDay() != null && isPaymentDay(currentDate, request.getSecondSalaryDay())) {
                balance = balance.add(request.getSecondSalaryAmount());
                income = request.getSecondSalaryAmount(); // Записываем её сумму в доход этого дня
            }

            for (MonthlyPayment monthlyPayment : request.getMonthlyPayments()) {
                if (isPaymentDay(currentDate, monthlyPayment.getDayOfPayment())) {
                    balance = balance.subtract(monthlyPayment.getAmount());
                    expenses = expenses.add(monthlyPayment.getAmount());
                }
            }

            for (AnnualPayment annualPayment : request.getAnnualPayments()) {
                if (isAnnualPaymentDay(currentDate, annualPayment.getMonthOfPayment(), annualPayment.getDayOfPayment())) {
                    balance = balance.subtract(annualPayment.getAmount());
                    annualExpenses = annualExpenses.add(annualPayment.getAmount());
                }
            }

            int totalDaysInMonth = YearMonth.from(currentDate).lengthOfMonth();
            int daysLeft = totalDaysInMonth - currentDate.getDayOfMonth() + 1;

            BigDecimal dailySpendingLimit = BigDecimal.ZERO;
            if (balance.compareTo(BigDecimal.ZERO) > 0) {
                dailySpendingLimit = balance.divide(BigDecimal.valueOf(daysLeft), 2, RoundingMode.HALF_UP);
                balance = balance.subtract(dailySpendingLimit);
            }

            calendarRow.setDate(currentDate);
            calendarRow.setSalary(income);
            calendarRow.setMonthlyPayment(expenses);
            calendarRow.setAnnualPayment(annualExpenses);
            calendarRow.setDailySpendingLimit(dailySpendingLimit);
            calendarRow.setGoalStatus(balance);

            calendar.add(calendarRow);
        }

        return calendar;
    }

    private boolean isPaymentDay(LocalDate currentDate, int paymentDay) {
        if (currentDate.getDayOfMonth() == paymentDay &&
            currentDate.getDayOfWeek().getValue() < 6 ) {
            return true;
        }

        if (currentDate.getDayOfWeek().getValue() == 5) {
            int saturday = currentDate.plusDays(1).getDayOfMonth();
            int sunday = currentDate.plusDays(2).getDayOfMonth();

            if (paymentDay == saturday || paymentDay == sunday) {
                return true;
            }
        }

        return false;
    }

    private boolean isAnnualPaymentDay(LocalDate currentDate, int paymentMonth, int paymentDay) {
        if (currentDate.getMonth().getValue() == paymentMonth &&
            currentDate.getDayOfMonth() == paymentDay &&
            currentDate.getDayOfWeek().getValue() < 6) {
            return true;
        }

        if (currentDate.getDayOfWeek().getValue() == 5) {
            LocalDate saturday = currentDate.plusDays(1);
            LocalDate sunday = currentDate.plusDays(2);

            if (paymentDay == saturday.getDayOfMonth() && paymentMonth == saturday.getMonth().getValue()) {
                return true;
            }

            if (paymentDay == sunday.getDayOfMonth() && paymentMonth == sunday.getMonth().getValue()) {
                return true;
            }
        }

        return false;
    }
}
