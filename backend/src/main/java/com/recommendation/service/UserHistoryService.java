package com.recommendation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recommendation.entity.UserHistory;
import com.recommendation.mapper.UserHistoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserHistoryService {

    private final UserHistoryMapper userHistoryMapper;

    public Page<UserHistory> listByUser(String userId, int page, int size) {
        Page<UserHistory> p = new Page<>(page, size);
        LambdaQueryWrapper<UserHistory> q = new LambdaQueryWrapper<>();
        q.eq(UserHistory::getUserId, userId).orderByDesc(UserHistory::getVisitedAt);
        return userHistoryMapper.selectPage(p, q);
    }

    public void record(String userId, String itemId) {
        UserHistory h = new UserHistory();
        h.setUserId(userId);
        h.setItemId(itemId);
        userHistoryMapper.insert(h);
    }
}
