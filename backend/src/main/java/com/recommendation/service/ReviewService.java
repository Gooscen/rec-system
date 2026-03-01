package com.recommendation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recommendation.dto.ReviewWithItemDto;
import com.recommendation.entity.Review;
import com.recommendation.mapper.ReviewMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewMapper reviewMapper;
    private final ItemService itemService;

    public Page<Review> listByItemId(String itemId, int page, int size) {
        Page<Review> p = new Page<>(page, size);
        LambdaQueryWrapper<Review> q = new LambdaQueryWrapper<>();
        q.eq(Review::getItemId, itemId).orderByDesc(Review::getReviewDate);
        return reviewMapper.selectPage(p, q);
    }

    public Page<ReviewWithItemDto> listByUserId(String userId, int page, int size) {
        Page<Review> p = new Page<>(page, size);
        LambdaQueryWrapper<Review> q = new LambdaQueryWrapper<>();
        q.eq(Review::getUserId, userId).orderByDesc(Review::getReviewDate);
        Page<Review> reviewPage = reviewMapper.selectPage(p, q);
        List<Review> records = reviewPage.getRecords();
        if (records.isEmpty()) {
            Page<ReviewWithItemDto> empty = new Page<>(page, size, 0L);
            empty.setRecords(List.<ReviewWithItemDto>of());
            return empty;
        }
        List<String> itemIds = records.stream().map(Review::getItemId).distinct().toList();
        Map<String, String> itemNameMap = itemService.listByIds(itemIds).stream()
                .collect(Collectors.toMap(com.recommendation.entity.Item::getItemId, com.recommendation.entity.Item::getItemName, (a, b) -> a));
        List<ReviewWithItemDto> dtos = records.stream().map(r -> {
            ReviewWithItemDto dto = new ReviewWithItemDto();
            dto.setReviewId(r.getReviewId());
            dto.setUserId(r.getUserId());
            dto.setItemId(r.getItemId());
            dto.setItemName(itemNameMap.getOrDefault(r.getItemId(), ""));
            dto.setRating(r.getRating());
            dto.setReviewText(r.getReviewText());
            dto.setReviewDate(r.getReviewDate());
            return dto;
        }).toList();
        Page<ReviewWithItemDto> result = new Page<>(reviewPage.getCurrent(), reviewPage.getSize(), reviewPage.getTotal());
        result.setRecords(dtos);
        return result;
    }

    public Review submit(String userId, String itemId, java.math.BigDecimal rating, String reviewText) {
        Review r = new Review();
        r.setReviewId("r_" + UUID.randomUUID().toString().replace("-", "").substring(0, 24));
        r.setUserId(userId);
        r.setItemId(itemId);
        r.setRating(rating);
        r.setReviewText(reviewText);
        reviewMapper.insert(r);
        return r;
    }
}
