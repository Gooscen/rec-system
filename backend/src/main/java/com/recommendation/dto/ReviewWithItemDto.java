package com.recommendation.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ReviewWithItemDto {
    private String reviewId;
    private String userId;
    private String itemId;
    private String itemName;
    private BigDecimal rating;
    private String reviewText;
    private LocalDateTime reviewDate;
}
