package com.recommendation.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ReviewSubmitRequest {
    private String itemId;
    private BigDecimal rating;
    private String reviewText;
}
