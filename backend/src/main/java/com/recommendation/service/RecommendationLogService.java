package com.recommendation.service;

import com.recommendation.entity.RecommendationLog;
import com.recommendation.mapper.RecommendationLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecommendationLogService {

    private final RecommendationLogMapper recommendationLogMapper;

    public void batchInsert(String userId, List<String> itemIds) {
        for (String itemId : itemIds) {
            RecommendationLog log = new RecommendationLog();
            log.setUserId(userId);
            log.setItemId(itemId);
            log.setIsClicked(0);
            recommendationLogMapper.insert(log);
        }
    }

    public void markClicked(String userId, String itemId) {
        // Optional: update last matching log to is_clicked=1
    }

    public long countTodayRecommendations() {
        LocalDateTime start = LocalDateTime.now().toLocalDate().atStartOfDay();
        return recommendationLogMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RecommendationLog>()
                        .ge(RecommendationLog::getRecommendedAt, start));
    }

    public long countTodayClicks() {
        LocalDateTime start = LocalDateTime.now().toLocalDate().atStartOfDay();
        return recommendationLogMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RecommendationLog>()
                        .ge(RecommendationLog::getRecommendedAt, start)
                        .eq(RecommendationLog::getIsClicked, 1));
    }
}
