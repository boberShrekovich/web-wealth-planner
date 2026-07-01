package ru.practice.planner.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.practice.planner.dto.CalendarRow;
import ru.practice.planner.dto.FinancialRequest;
import ru.practice.planner.service.WealthPlannerService;

import java.util.List;

@RestController
@RequestMapping("/api/wealth-planner")
@RequiredArgsConstructor
public class WealthPlannerController {

    private final WealthPlannerService wealthPlannerService;

    @PostMapping
    public List<CalendarRow> calculateFinancialPlan(@RequestBody FinancialRequest request) {
        return wealthPlannerService.calculatePlan(request);
    }
}
