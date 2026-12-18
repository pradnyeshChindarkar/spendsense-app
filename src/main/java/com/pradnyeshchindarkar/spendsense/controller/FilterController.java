package com.pradnyeshchindarkar.spendsense.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pradnyeshchindarkar.spendsense.dto.FilterDTO;
import com.pradnyeshchindarkar.spendsense.dto.IncomeDTO;
import com.pradnyeshchindarkar.spendsense.dto.ExpenseDTO;
import com.pradnyeshchindarkar.spendsense.service.ExpenseService;
import com.pradnyeshchindarkar.spendsense.service.IncomeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/filter")
@RequiredArgsConstructor
public class FilterController {
    private final IncomeService incomeService;
    private final ExpenseService expenseService;

    @PostMapping 
    public ResponseEntity<?> filterTransactions(@RequestBody FilterDTO filterDTO) {
        LocalDate startDate = filterDTO.getStartDate() != null ? filterDTO.getStartDate() : LocalDate.MIN;
        LocalDate endDate = filterDTO.getEndDate() != null ? filterDTO.getEndDate() : LocalDate.now();
        String keyword = filterDTO.getKeyword().trim() != null ? filterDTO.getKeyword() : "";
        String sortField = filterDTO.getSortField() != null ? filterDTO.getSortField() : "";
        Sort.Direction order = "desc".equalsIgnoreCase(filterDTO.getSortOrder()) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sort = Sort.by(order,sortField);
        if ("income".equalsIgnoreCase(filterDTO.getType())) {
            List<IncomeDTO> listIncomes = incomeService.filterIncome(startDate, endDate, keyword, sort);
            return ResponseEntity.ok(listIncomes);
        }else if("expense".equalsIgnoreCase(filterDTO.getType())){
            List<ExpenseDTO> listExpenses = expenseService.filterExpense(startDate, endDate, keyword, sort);
            return ResponseEntity.ok(listExpenses);
        }else{
            return ResponseEntity.badRequest().body("Invalid type. Must be 'income' or 'expense'.");
        }

    }
}
