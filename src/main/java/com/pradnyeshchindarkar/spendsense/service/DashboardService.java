package com.pradnyeshchindarkar.spendsense.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import static java.util.stream.Stream.concat;

import org.springframework.stereotype.Service;

import com.pradnyeshchindarkar.spendsense.dto.IncomeDTO;
import com.pradnyeshchindarkar.spendsense.dto.RecentTransactionsDTO;
import com.pradnyeshchindarkar.spendsense.dto.ExpenseDTO;
import com.pradnyeshchindarkar.spendsense.entity.UserProfileEntity;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final IncomeService incomeService;
    private final ExpenseService expenseService;
    private final UserProfileService userProfileService;

    public Map<String, Object> getDashboardData() {
        UserProfileEntity currentUser = userProfileService.getCurrentUserProfileEntity();
        Map<String, Object> dashboardData = new LinkedHashMap<>();
        List<IncomeDTO> recentIncomes = incomeService.getRecent5Expenses();
        List<ExpenseDTO> recentExpense = expenseService.getRecent5Expenses();

        List<RecentTransactionsDTO> listRecentTransactions = concat(recentIncomes.stream().map(
                income -> RecentTransactionsDTO.builder()
                        .id(income.getId())
                        .profileId(currentUser.getId())
                        .icon(income.getIcon())
                        .name(income.getName())
                        .amount(income.getAmount())
                        .date(income.getDate())
                        .type("income")
                        .createdAt(income.getCreatedAt())
                        .updatedAt(income.getUpdatedAt())
                        .build()),

                recentExpense.stream().map(
                        expense -> RecentTransactionsDTO.builder()
                                .id(expense.getId())
                                .profileId(currentUser.getId())
                                .icon(expense.getIcon())
                                .name(expense.getName())
                                .amount(expense.getAmount())
                                .date(expense.getDate())
                                .type("expense")
                                .createdAt(expense.getCreatedAt())
                                .updatedAt(expense.getUpdatedAt())
                                .build()))
                .sorted((a, b) -> {
                    int cmp = a.getDate().compareTo(b.getDate());
                    // 0: if a equals b | -1: if a < b | 1: if a > b
                    if (cmp == 0 && a.getCreatedAt() != null && b.getCreatedAt() != null) {
                        return a.getCreatedAt().compareTo(b.getCreatedAt());
                    }
                    return cmp;
                }).toList();

        dashboardData.put("totalBalance", incomeService.getTotalIncomes().subtract(expenseService.getTotalExpenses()));
        dashboardData.put("totalIncome", incomeService.getTotalIncomes());
        dashboardData.put("totalExpense", expenseService.getTotalExpenses());
        dashboardData.put("recent5Expenses", recentExpense);
        dashboardData.put("recent5Incomes", recentIncomes);
        dashboardData.put("recentTransactions", listRecentTransactions);
        return dashboardData;
    }
}
