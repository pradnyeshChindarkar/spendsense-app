package com.pradnyeshchindarkar.spendsense.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.pradnyeshchindarkar.spendsense.repository.CategoryRepository;
import com.pradnyeshchindarkar.spendsense.repository.ExpenseRepository;
import com.pradnyeshchindarkar.spendsense.dto.ExpenseDTO;
import com.pradnyeshchindarkar.spendsense.entity.ExpenseEntity;
import com.pradnyeshchindarkar.spendsense.entity.CategoryEntity;
import com.pradnyeshchindarkar.spendsense.entity.UserProfileEntity;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExpenseService {
    private final ExpenseRepository expenseRepository;
    private final UserProfileService userProfileService;
    private final CategoryRepository categoryRepository;

    public ExpenseDTO addExpense(ExpenseDTO dto) {
        UserProfileEntity currentUser = userProfileService.getCurrentUserProfileEntity();
        CategoryEntity category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        ExpenseEntity expense = parseToEntity(dto, currentUser, category);
        expense = expenseRepository.save(expense);
        return parseToDTO(expense);
    }

    public List<ExpenseDTO> getAllExpensesForCurrentUser() {
        UserProfileEntity currentUser = userProfileService.getCurrentUserProfileEntity();
        List<ExpenseEntity> list = expenseRepository.findByProfileIdOrderByDateDesc(currentUser.getId());
        return list.stream().map(t -> parseToDTO(t)).toList();
    }

    public List<ExpenseDTO> getCurrentMonthExpensesForCurrentUser() {
        UserProfileEntity currentUser = userProfileService.getCurrentUserProfileEntity();
        LocalDate now = LocalDate.now();
        LocalDate startDate = now.withDayOfMonth(1);
        LocalDate endDate = now.withDayOfMonth(now.lengthOfMonth());
        List<ExpenseEntity> list = expenseRepository.findByProfileIdAndDateBetween(currentUser.getId(), startDate,
                endDate);
        return list.stream().map(t -> parseToDTO(t)).toList();
    }

    public void deleteExpenseById(Long id) {
        UserProfileEntity currentUser = userProfileService.getCurrentUserProfileEntity();
        ExpenseEntity expense = expenseRepository.findByIdAndProfileId(id, currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Expense does not belongs to current user"));
        expenseRepository.delete(expense);
    }

    public List<ExpenseDTO> getRecent5Expenses() {
        UserProfileEntity currentUser = userProfileService.getCurrentUserProfileEntity();
        List<ExpenseEntity> top5Expenses = expenseRepository.findTop5ByProfileIdOrderByDateDesc(currentUser.getId());
        return top5Expenses.stream().map(t -> parseToDTO(t)).toList();
    }

    public BigDecimal getTotalExpenses() {
        UserProfileEntity currentUser = userProfileService.getCurrentUserProfileEntity();
        BigDecimal total = expenseRepository.findTotalExpenseByProfileId(currentUser.getId());
        return total != null ? total : BigDecimal.ZERO;
    }

    public List<ExpenseDTO> filterExpense(LocalDate startDate, LocalDate endDate, String name, Sort sort) {
        UserProfileEntity currentUser = userProfileService.getCurrentUserProfileEntity();
        List<ExpenseEntity> list = expenseRepository.findByProfileIdAndDateBetweenAndNameContainingIgnoreCase(
                currentUser.getId(), startDate, endDate, name, sort);
        return list.stream().map(t -> parseToDTO(t)).toList();
    }

    public List<ExpenseDTO> getExpensesOnDate(Long profileId, LocalDate date) {
        List<ExpenseEntity> list = expenseRepository.findByProfileIdAndDate(profileId, date);
        return list.stream().map(t -> parseToDTO(t)).toList();
    }

    // helper methods
    private ExpenseDTO parseToDTO(ExpenseEntity expenseEnt) {
        return ExpenseDTO.builder()
                .id(expenseEnt.getId())
                .name(expenseEnt.getName())
                .icon(expenseEnt.getIcon())
                .date(expenseEnt.getDate())
                .amount(expenseEnt.getAmount())
                .categoryId(expenseEnt.getCategory() != null ? expenseEnt.getCategory().getId() : null)
                .categoryName(expenseEnt.getCategory() != null ? expenseEnt.getCategory().getName() : "N/A")
                .createdAt(expenseEnt.getCreatedAt())
                .updatedAt(expenseEnt.getUpdatedAt())
                .build();
    }

    private ExpenseEntity parseToEntity(ExpenseDTO expenseDTO, UserProfileEntity profile, CategoryEntity category) {
        return ExpenseEntity.builder()
                .name(expenseDTO.getName())
                .icon(expenseDTO.getIcon())
                .date(expenseDTO.getDate())
                .amount(expenseDTO.getAmount())
                .profile(profile)
                .category(category)
                .build();
    }
}