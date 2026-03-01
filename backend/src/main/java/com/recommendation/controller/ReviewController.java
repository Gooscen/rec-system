package com.recommendation.controller;

import com.recommendation.common.Result;
import com.recommendation.dto.ReviewSubmitRequest;
import com.recommendation.dto.ReviewWithItemDto;
import com.recommendation.entity.Review;
import com.recommendation.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping("/my")
    public Result<Map<String, Object>> listMy(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication auth) {
        if (auth == null || auth.getPrincipal() == null) {
            return Result.error401("请先登录");
        }
        String userId = (String) auth.getPrincipal();
        var p = reviewService.listByUserId(userId, page, size);
        Map<String, Object> data = new HashMap<>();
        data.put("list", p.getRecords());
        data.put("total", p.getTotal());
        return Result.success(data);
    }

    @GetMapping
    public Result<Map<String, Object>> listByItem(
            @RequestParam String itemId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        var p = reviewService.listByItemId(itemId, page, size);
        Map<String, Object> data = new HashMap<>();
        data.put("list", p.getRecords());
        data.put("total", p.getTotal());
        return Result.success(data);
    }

    @PostMapping
    public Result<Review> submit(@RequestBody ReviewSubmitRequest req, Authentication auth) {
        if (auth == null || auth.getPrincipal() == null) {
            return Result.error401("请先登录");
        }
        String userId = (String) auth.getPrincipal();
        if (req.getItemId() == null || req.getRating() == null) {
            return Result.error(400, "itemId 和 rating 必填");
        }
        Review r = reviewService.submit(userId, req.getItemId(), req.getRating(), req.getReviewText());
        return Result.success(r);
    }
}
