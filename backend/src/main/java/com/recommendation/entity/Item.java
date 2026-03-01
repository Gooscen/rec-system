package com.recommendation.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("item")
public class Item {

    @TableId
    private String itemId;
    private String itemName;
    private String category;
    private String address;
    private BigDecimal avgRating;
    private Integer isActive;
    private String sourcePlatform;
    private LocalDateTime createdAt;
}
