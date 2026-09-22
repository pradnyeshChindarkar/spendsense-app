package com.pradnyeshchindarkar.spendsense.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.pradnyeshchindarkar.spendsense.repository.UserProfileRepository;
import com.pradnyeshchindarkar.spendsense.dto.ExpenseDTO;
import com.pradnyeshchindarkar.spendsense.entity.UserProfileEntity;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    private final UserProfileRepository userProfileRepository;
    private final ExpenseService expenseService;
    private final EmailService emailService;

    @Value("${spendsense.frontend.url}")
    private String url;

    @Scheduled(cron = "0 0 22 * * *", zone = "IST")
    public void sendDailyIncomeExpenseReminder() {
        log.info("Job Started: sendDailyIncomeExpenseReminder() method is called");
        List<UserProfileEntity> users = userProfileRepository.findAll();
        for (UserProfileEntity user : users) {
            String body = """
                        <h2>Daily Expense Reminder 💰</h2>

                        <p>Hello %s,</p>

                        <p>
                            This is your daily reminder to update your
                            income and expenses for today.
                        </p>

                        <p>
                            Don't forget to record any transactions you made today.
                        </p>

                        <p>Keep your finances up to date! 👍</p>

                        <br>

                        <p>Regards,<br>
                        <strong>SpendSense</strong></p>
                    """.formatted(user.getFullName());
            emailService.sendMail(user.getEmail(), "Daily Reminder: Add Income and Expenses in SpendSense", body);
        }
        log.info("Job Finished: sendDailyIncomeExpenseReminder()");
    }

    @Scheduled(cron = "0 0 23 * * *", zone = "IST")
    public void sendDailyExpenseSummary() {
        log.info("Job Started: sendDailyExpenseSummary()");
        List<UserProfileEntity> users = userProfileRepository.findAll();
        for (UserProfileEntity user : users) {
            List<ExpenseDTO> expensesToday = expenseService.getExpensesOnDate(user.getId(), LocalDate.now());
            if (!expensesToday.isEmpty()) {
                StringBuilder body = new StringBuilder();
                body.append("""
                        <html>
                                <body style="font-family: Arial, sans-serif;">
                                                <p>Hi %s,</p><br/>

                        """.formatted(user.getFullName()) +
                        """

                                <h2>Today's Daily Expense Summary</h2>

                                <table style="width:100%; border-collapse:collapse;">
                                    <thead>
                                        <tr>
                                            <th style="border:1px solid #ddd; padding:8px; text-align:left;">S.No</th>
                                            <th style="border:1px solid #ddd; padding:8px; text-align:left;">Name</th>
                                            <th style="border:1px solid #ddd; padding:8px; text-align:left;">Amount</th>
                                            <th style="border:1px solid #ddd; padding:8px; text-align:left;">Category</th>
                                        </tr>
                                    </thead>

                                    <tbody>
                                """);

                int serialNo = 1;

                for (ExpenseDTO expense : expensesToday) {
                    body.append("""
                            <tr>
                                <td style="border:1px solid #ddd; padding:8px;">%d</td>
                                <td style="border:1px solid #ddd; padding:8px;">%s</td>
                                <td style="border:1px solid #ddd; padding:8px;">₹%.2f</td>
                                <td style="border:1px solid #ddd; padding:8px;">%s</td>
                            </tr>
                            """.formatted(
                            serialNo++,
                            expense.getName(),
                            expense.getAmount(),
                            expense.getCategoryName()));
                }
                body.append("""
                            </tbody>
                        </table><br/>
                        Best Regards,<br/>SpendSense.
                        </body>
                        </html>
                        """);
                emailService.sendMail(user.getEmail(), "Reminder: Daily Expense Summary", body.toString());
            }
        }
    }
}
