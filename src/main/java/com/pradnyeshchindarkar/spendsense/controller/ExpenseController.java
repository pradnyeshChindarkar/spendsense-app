package com.pradnyeshchindarkar.spendsense.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.pradnyeshchindarkar.spendsense.dto.ExpenseDTO;

import com.pradnyeshchindarkar.spendsense.service.ExpenseService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/expense")
public class ExpenseController {
    private final ExpenseService expenseService;

    @PostMapping
    public ResponseEntity<ExpenseDTO> addExpense(@RequestBody ExpenseDTO dto) {
        ExpenseDTO expense = expenseService.addExpense(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(expense);
    }

    @GetMapping("/expenses")
    public ResponseEntity<List<ExpenseDTO>> getAllExpenses() {
        return ResponseEntity.ok(expenseService.getAllExpensesForCurrentUser());
    }

    @GetMapping
    public ResponseEntity<List<ExpenseDTO>> getCurrentMonthExpenses() {
        return ResponseEntity.ok(expenseService.getCurrentMonthExpensesForCurrentUser());
    }

    @DeleteMapping ("/{id}")
    public ResponseEntity<String> deleteExpense(@PathVariable  Long id){
        expenseService.deleteExpenseById(id);
        return ResponseEntity.ok("Expense Removed");
    }
}
