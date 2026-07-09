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
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class WealthPlannerService {

    public List<CalendarRow> calculatePlan(FinancialRequest request) {
        if (request.getSecondSalaryAmount() == null ||
                request.getSecondSalaryAmount().compareTo(BigDecimal.ZERO) == 0) {

            request.setSecondSalaryDay(null);
            request.setSecondSalaryAmount(BigDecimal.ZERO);
        }

        LocalDate startDate = calculateStartDate(
                LocalDate.now(),
                request.getSalaryDay(),
                request.getSecondSalaryDay()
        );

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

        LocalDate finalDate = startDate.plusMonths(monthToGoal);

        log.info("Calculation. Duration in months: {}. Start date: {}, End date: {}",monthToGoal, startDate, finalDate);

        generateCalendar(request, startDate, finalDate, true);

        return generateCalendar(request, startDate, finalDate, false);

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
            LocalDate finalDate,
            boolean isSimulation) {

        log.info("LOGS GenerateCalendar");
        log.info("Start date: {}", currentDate);
        log.info("Final date: {}", finalDate);
        log.info("Is simulation: {}", isSimulation);

        List<CalendarRow> calendar = new ArrayList<>();
        BigDecimal balance = BigDecimal.valueOf(1000);
        BigDecimal goalAmount = request.getFinancialGoal().getTotalAmount();

        // доходы и обязательные платежи
        BigDecimal monthlyIncome = request.getSalaryAmount();
        if (request.getSecondSalaryAmount() != null) {
            monthlyIncome = monthlyIncome.add(request.getSecondSalaryAmount());
        }

        BigDecimal totalMonthlyPayments = BigDecimal.ZERO;
        for (MonthlyPayment payment : request.getMonthlyPayments()) {
            totalMonthlyPayments = totalMonthlyPayments.add(payment.getAmount());
        }

        BigDecimal totalAnnualPayments = BigDecimal.ZERO;
        for (AnnualPayment payment : request.getAnnualPayments()) {
            totalAnnualPayments = totalAnnualPayments.add(payment.getAmount());
        }
        BigDecimal monthlyAnnualAmortization = totalAnnualPayments.divide(
                BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP
        );

        BigDecimal cleanMonthlyBudget = monthlyIncome
                .subtract(totalMonthlyPayments)
                .subtract(request.getFinancialGoal().getMonthlySavings())
                .subtract(monthlyAnnualAmortization
        );

        if (cleanMonthlyBudget.compareTo(BigDecimal.ZERO) < 0) {
            throw new UnprocessableEntityException(
                    "Monthly budget is negative! Income: " + monthlyIncome +
                            ", Expenses: " + cleanMonthlyBudget
            );
        }



        BigDecimal totalGoalAccumulated = BigDecimal.ZERO;
        int lastProcessedMonth = -1;

        BigDecimal fixedDailyLimit = BigDecimal.ZERO;
        BigDecimal fixedDailyGoalSavings = BigDecimal.ZERO;

        LocalDate initialStartDate = currentDate;
        LocalDate nextSalaryDate = findNextSalaryDate(currentDate, request.getSalaryDay());
        boolean firstIteration = true;

        BigDecimal goalRemaining = request.getFinancialGoal().getTotalAmount();

        for (; !currentDate.isAfter(finalDate); currentDate = currentDate.plusDays(1)) {
            if (firstIteration || isPaymentDay(currentDate, request.getSalaryDay())) {
                firstIteration = false;

                LocalDate nextSalary = findNextSalaryDate(
                        isPaymentDay(currentDate, request.getSalaryDay()) ? currentDate.plusDays(3) : currentDate,
                        request.getSalaryDay()
                );

                // количество дней до следующей зарплаты
                long daysInPeriod = ChronoUnit.DAYS.between(currentDate, nextSalary);
                if (daysInPeriod <= 0) {
                    daysInPeriod = 30;
                }

                fixedDailyLimit = cleanMonthlyBudget.divide(
                        BigDecimal.valueOf(daysInPeriod), 2, RoundingMode.HALF_UP
                );
                fixedDailyGoalSavings = request.getFinancialGoal().getMonthlySavings().divide(
                        BigDecimal.valueOf(daysInPeriod), 2, RoundingMode.HALF_UP
                );
            }

            BigDecimal income = BigDecimal.ZERO; // доходы
            BigDecimal expenses = BigDecimal.ZERO; // месячные расходы
            BigDecimal annualExpenses = BigDecimal.ZERO;

            if (isPaymentDay(currentDate, request.getSalaryDay())) {
                balance = balance.add(request.getSalaryAmount());
                //income = request.getSalaryAmount();
                income = income.add(request.getSalaryAmount());
            }

            // проверка второй зарплаты
            if (request.getSecondSalaryDay() != null && isPaymentDay(currentDate, request.getSecondSalaryDay())) {
                BigDecimal secondSalary = request.getSecondSalaryAmount();
                if (secondSalary != null && secondSalary.compareTo(BigDecimal.ZERO) > 0) {
                    balance = balance.add(secondSalary);
                    income = income.add(secondSalary);

                }
            }

            for (MonthlyPayment monthlyPayment : request.getMonthlyPayments()) {
                if (isPaymentDay(currentDate, monthlyPayment.getDayOfPayment())) {
                    balance = balance.subtract(monthlyPayment.getAmount());
                    expenses = expenses.add(monthlyPayment.getAmount());
                }
            }

            for (AnnualPayment annualPayment : request.getAnnualPayments()) {
                if (isAnnualPaymentDay(
                        currentDate,
                        annualPayment.getMonthOfPayment(),
                        annualPayment.getDayOfPayment()
                )) {
                    balance = balance.subtract(annualPayment.getAmount());
                    annualExpenses = annualExpenses.add(annualPayment.getAmount());
                }
            }

            balance = balance.subtract(fixedDailyLimit);
            //balance = balance.subtract(fixedDailyGoalSavings);

            totalGoalAccumulated = totalGoalAccumulated.add(fixedDailyGoalSavings);

            if (isSimulation && totalGoalAccumulated.compareTo(goalAmount) >= 0) {
                if (totalGoalAccumulated.compareTo(goalAmount) > 0) {
                    BigDecimal excess = totalGoalAccumulated.subtract(goalAmount);
                    balance = balance.add(excess);
                    totalGoalAccumulated = goalAmount;
                    log.info("   Excess returned to balance: {}", excess);
                }

                break;
            }

            if (isSimulation && balance.compareTo(BigDecimal.valueOf(-1000)) < 0) {
                log.error("Total goal accumulated so far: {}", totalGoalAccumulated);
                throw new UnprocessableEntityException("Simulation mode error! The balance may be negative on date: " + currentDate);
            }

            if (!isSimulation &&!currentDate.isBefore(LocalDate.now())) {
                goalRemaining = goalRemaining.subtract(fixedDailyGoalSavings);

                CalendarRow calendarRow = new CalendarRow();

                calendarRow.setDate(currentDate);
                calendarRow.setSalary(income);
                calendarRow.setMonthlyPayment(expenses);
                calendarRow.setAnnualPayment(annualExpenses);
                calendarRow.setDailySpendingLimit(fixedDailyLimit);
                calendarRow.setGoalStatus(goalRemaining);

                calendar.add(calendarRow);
            }
        }

        if (isSimulation && totalGoalAccumulated.compareTo(goalAmount) < 0) {
            BigDecimal remainingGoal = goalAmount.subtract(totalGoalAccumulated);
        }

        return calendar;
    }

    private boolean isPaymentDay(LocalDate currentDate, int paymentDay) {
        int maxDay = YearMonth.from(currentDate).lengthOfMonth();
        int actualDay = Math.min(paymentDay, maxDay);
        LocalDate targetDate = adjustDate(currentDate.withDayOfMonth(actualDay));

        return targetDate.equals(currentDate);
    }

    private boolean isAnnualPaymentDay(LocalDate currentDate, int paymentMonth, int paymentDay) {
        LocalDate targetDate = LocalDate.of(currentDate.getYear(), paymentMonth, paymentDay);

        return adjustDate(targetDate).equals(currentDate);

    }

    private LocalDate calculateStartDate(LocalDate currentDate, int salaryDay, Integer secondSalaryDay) {
        if (secondSalaryDay == null) {
            LocalDate currentMonthSalary = adjustDate(currentDate.withDayOfMonth(salaryDay));

            if (!currentMonthSalary.isAfter(currentDate)) {
                return currentMonthSalary;
            }

            LocalDate lastMonthSalary = adjustDate(currentDate.minusMonths(1).withDayOfMonth(salaryDay));

            return lastMonthSalary;

        } else {
            LocalDate firstSalary = adjustDate(currentDate.withDayOfMonth(salaryDay));
            LocalDate secondSalary = adjustDate(currentDate.withDayOfMonth(secondSalaryDay));

            if (!secondSalary.isAfter(currentDate)) {
                return secondSalary;
            }

            if (!firstSalary.isAfter(currentDate)) {
                return firstSalary;
            }

            LocalDate lastMonthSecondSalary = adjustDate(currentDate.minusMonths(1).withDayOfMonth(secondSalaryDay));

            return lastMonthSecondSalary;
        }
    }

    private LocalDate findNextSalaryDate(LocalDate currentDate, int salaryDay) {
        // дату зарплаты в текущем месяце
        LocalDate nextSalary = currentDate.withDayOfMonth(salaryDay);

        if (nextSalary.isBefore(currentDate) || nextSalary.equals(currentDate)) {
            // следующая зарплата в следующем месяце
            nextSalary = currentDate.plusMonths(1).withDayOfMonth(salaryDay);
        }

        return nextSalary;
    }

}
