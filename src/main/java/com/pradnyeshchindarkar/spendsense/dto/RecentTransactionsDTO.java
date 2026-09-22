package com.pradnyeshchindarkar.spendsense.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder 
@Data 
@AllArgsConstructor 
@NoArgsConstructor 
public class RecentTransactionsDTO {
    Long id;
    Long profileId;
    String icon;
    String name;
    BigDecimal amount;
    LocalDate date;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
    String type;
}
