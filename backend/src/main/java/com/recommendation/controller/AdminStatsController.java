package com.recommendation.controller;

import com.recommendation.common.Result;
import com.recommendation.mapper.ItemMapper;
import com.recommendation.mapper.RecommendationLogMapper;
import com.recommendation.mapper.UserMapper;
import com.recommendation.service.RecommendationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
public class AdminStatsController {

    private final UserMapper userMapper;
    private final ItemMapper itemMapper;
    private final RecommendationLogMapper recommendationLogMapper;
    private final RecommendationLogService recommendationLogService;

    @GetMapping
    public Result<Map<String, Object>> stats() {
        long totalUsers = userMapper.selectCount(null);
        long totalItems = itemMapper.selectCount(null);
        long todayRec = recommendationLogService.countTodayRecommendations();
        long todayClick = recommendationLogService.countTodayClicks();
        double clickRate = todayRec > 0 ? (double) todayClick / todayRec : 0;

        Map<String, Object> data = new HashMap<>();
        data.put("totalUsers", totalUsers);
        data.put("totalItems", totalItems);
        data.put("todayRecommendations", todayRec);
        data.put("todayClicks", todayClick);
        data.put("clickRate", Math.round(clickRate * 10000) / 100.0);

        var list = recommendationLogMapper.selectList(null);
        Map<String, Long> exposure = list.stream()
                .collect(Collectors.groupingBy(com.recommendation.entity.RecommendationLog::getItemId, Collectors.counting()));
        List<Map<String, Object>> topExposure = exposure.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(10)
                .map(e -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("itemId", e.getKey());
                    m.put("count", e.getValue());
                    return m;
                })
                .toList();
        data.put("topExposure", topExposure);

        return Result.success(data);
    }
}
