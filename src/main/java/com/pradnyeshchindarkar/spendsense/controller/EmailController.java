package com.pradnyeshchindarkar.spendsense.controller;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pradnyeshchindarkar.spendsense.entity.UserProfileEntity;
import com.pradnyeshchindarkar.spendsense.service.EmailService;
import com.pradnyeshchindarkar.spendsense.service.ExcelService;
import com.pradnyeshchindarkar.spendsense.service.ExpenseService;
import com.pradnyeshchindarkar.spendsense.service.IncomeService;
import com.pradnyeshchindarkar.spendsense.service.UserProfileService;

import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/email")
@RequiredArgsConstructor
public class EmailController {
    private final ExcelService excelService;
    private final IncomeService incomeService;
    private final ExpenseService expenseService;
    private final UserProfileService userProfileService;
    private final EmailService emailService;

    @GetMapping("/income-excel")
    public ResponseEntity<Void> emailIncomeExcel() throws IOException, MessagingException {
        UserProfileEntity profile = userProfileService.getCurrentUserProfileEntity();
        ByteArrayOutputStream boutstream = new ByteArrayOutputStream();
        excelService.writeIncomesToExcel(boutstream, incomeService.getCurrentMonthIncomesForCurrentUser());
        emailService.sendMailWithAttachment(profile.getEmail(), "Your Income Report", "Please find attached income excel report", boutstream.toByteArray(), "income.xlsx");
        return ResponseEntity.ok(null);
    }

    @GetMapping("/expense-excel")    
    public ResponseEntity<Void> emailExpenseExcel() throws IOException, MessagingException {
        UserProfileEntity profile = userProfileService.getCurrentUserProfileEntity();
        ByteArrayOutputStream boutstream = new ByteArrayOutputStream();
        excelService.writeExpenseToExcel(boutstream, expenseService.getCurrentMonthExpensesForCurrentUser());
        emailService.sendMailWithAttachment(profile.getEmail(), "Your Expense Report", "Please find attached expense excel report", boutstream.toByteArray(), "expense.xlsx");
        return ResponseEntity.ok(null);
    }
}
