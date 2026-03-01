package com.recommendation.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("review")
public class Review {

    @TableId
    private String reviewId;
    private String userId;
    private String itemId;
    private BigDecimal rating;
    private String reviewText;
    private LocalDateTime reviewDate;
    @TableLogic
    private Integer isDeleted;
}
