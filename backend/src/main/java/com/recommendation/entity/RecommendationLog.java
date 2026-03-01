package com.recommendation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("recommendation_log")
public class RecommendationLog {

    @TableId(type = IdType.AUTO)
    private Long logId;
    private String userId;
    private String itemId;
    private LocalDateTime recommendedAt;
    private Integer isClicked;
}
