package com.recommendation.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`user`")
public class User {

    @TableId
    private String userId;
    private String username;
    private String passwordHash;
    private Integer role;
    private Integer status;
    private String preferenceTags;
    private LocalDateTime createdAt;
}
