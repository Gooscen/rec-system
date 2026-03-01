package com.recommendation.controller;

import com.recommendation.common.Result;
import com.recommendation.entity.Item;
import com.recommendation.service.RecommendService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/recommend")
@RequiredArgsConstructor
public class RecommendController {

    private final RecommendService recommendService;

    @GetMapping
    public Result<List<Item>> recommend(
            @RequestParam(defaultValue = "10") int topK,
            Authentication auth) {
        if (auth == null || auth.getPrincipal() == null) {
            return Result.error401("请先登录");
        }
        String userId = (String) auth.getPrincipal();
        List<Item> list = recommendService.recommend(userId, topK);
        return Result.success(list);
    }
}
