package com.pradnyeshchindarkar.spendsense.service;

import com.pradnyeshchindarkar.spendsense.repository.IncomeRepository;

import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.pradnyeshchindarkar.spendsense.dto.IncomeDTO;
import com.pradnyeshchindarkar.spendsense.entity.IncomeEntity;
import com.pradnyeshchindarkar.spendsense.entity.CategoryEntity;
import com.pradnyeshchindarkar.spendsense.entity.UserProfileEntity;
import com.pradnyeshchindarkar.spendsense.repository.CategoryRepository;

@Service
@RequiredArgsConstructor
public class IncomeService {
    private final IncomeRepository incomeRepository;
    private final UserProfileService userProfileService;
    private final CategoryRepository categoryRepository;

    public IncomeDTO addIncome(IncomeDTO dto) {
        UserProfileEntity currentUser = userProfileService.getCurrentUserProfileEntity();
        CategoryEntity category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        IncomeEntity income = parseToEntity(dto, currentUser, category);
        income = incomeRepository.save(income);
        return parseToDTO(income);
    }

    public List<IncomeDTO> getAllIncomesForCurrentUser() {
        UserProfileEntity currentUser = userProfileService.getCurrentUserProfileEntity();
        List<IncomeEntity> list = incomeRepository.findByProfileIdOrderByDateDesc(currentUser.getId());
        return list.stream().map(t -> parseToDTO(t)).toList();
    }

    public List<IncomeDTO> getCurrentMonthIncomesForCurrentUser() {
        UserProfileEntity currentUser = userProfileService.getCurrentUserProfileEntity();
        LocalDate now = LocalDate.now();
        LocalDate startDate = now.withDayOfMonth(1);
        LocalDate endDate = now.withDayOfMonth(now.lengthOfMonth());
        List<IncomeEntity> list = incomeRepository.findByProfileIdAndDateBetween(currentUser.getId(), startDate,
                endDate);
        return list.stream().map(t -> parseToDTO(t)).toList();
    }

    public void deleteIncomeById(Long incomeId) {
        UserProfileEntity currentUser = userProfileService.getCurrentUserProfileEntity();
        IncomeEntity income = incomeRepository.findByIdAndProfileId(incomeId, currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Got an Exception deleting income"));
        incomeRepository.delete(income);
    }

    public List<IncomeDTO> getRecent5Expenses() {
        UserProfileEntity currentUser = userProfileService.getCurrentUserProfileEntity();
        List<IncomeEntity> top5Incomes = incomeRepository.findTop5ByProfileIdOrderByDateDesc(currentUser.getId());
        return top5Incomes.stream().map(t -> parseToDTO(t)).toList();
    }

    public BigDecimal getTotalIncomes() {
        UserProfileEntity currentUser = userProfileService.getCurrentUserProfileEntity();
        BigDecimal total = incomeRepository.findTotalIncomeByProfileId(currentUser.getId());
        return total != null ? total : BigDecimal.ZERO;
    }

    public List<IncomeDTO> filterIncome(LocalDate startDate, LocalDate endDate, String name, Sort sort) {
        UserProfileEntity currentUser = userProfileService.getCurrentUserProfileEntity();
        List<IncomeEntity> list = incomeRepository.findByProfileIdAndDateBetweenAndNameContainingIgnoreCase(
                currentUser.getId(), startDate, endDate, name, sort);
        return list.stream().map(t -> parseToDTO(t)).toList();
    }

    // helper methods
    private IncomeDTO parseToDTO(IncomeEntity incomeEnt) {
        return IncomeDTO.builder()
                .id(incomeEnt.getId())
                .name(incomeEnt.getName())
                .icon(incomeEnt.getIcon())
                .date(incomeEnt.getDate())
                .amount(incomeEnt.getAmount())
                .categoryId(incomeEnt.getCategory() != null ? incomeEnt.getCategory().getId() : null)
                .categoryName(incomeEnt.getCategory() != null ? incomeEnt.getCategory().getName() : "N/A")
                .createdAt(incomeEnt.getCreatedAt())
                .updatedAt(incomeEnt.getUpdatedAt())
                .build();
    }

    private IncomeEntity parseToEntity(IncomeDTO incomeDTO, UserProfileEntity profile, CategoryEntity category) {
        return IncomeEntity.builder()
                .name(incomeDTO.getName())
                .icon(incomeDTO.getIcon())
                .date(incomeDTO.getDate())
                .amount(incomeDTO.getAmount())
                .profile(profile)
                .category(category)
                .build();
    }
}