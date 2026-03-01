package com.recommendation.controller;

import com.recommendation.common.Result;
import com.recommendation.entity.UserFavorite;
import com.recommendation.service.ItemService;
import com.recommendation.service.UserFavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final UserFavoriteService favoriteService;
    private final ItemService itemService;

    @GetMapping
    public Result<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication auth) {
        if (auth == null || auth.getPrincipal() == null) {
            return Result.error401("请先登录");
        }
        String userId = (String) auth.getPrincipal();
        var p = favoriteService.listByUser(userId, page, size);
        List<String> itemIds = p.getRecords().stream().map(UserFavorite::getItemId).collect(Collectors.toList());
        Map<String, Object> data = new HashMap<>();
        data.put("list", itemService.listByIds(itemIds));
        data.put("total", p.getTotal());
        return Result.success(data);
    }

    @PostMapping
    public Result<Void> add(@RequestBody Map<String, String> body, Authentication auth) {
        if (auth == null || auth.getPrincipal() == null) {
            return Result.error401("请先登录");
        }
        String itemId = body.get("itemId");
        if (itemId == null || itemId.isBlank()) {
            return Result.error(400, "itemId 必填");
        }
        favoriteService.add((String) auth.getPrincipal(), itemId);
        return Result.success();
    }

    @DeleteMapping
    public Result<Void> remove(@RequestParam String itemId, Authentication auth) {
        if (auth == null || auth.getPrincipal() == null) {
            return Result.error401("请先登录");
        }
        favoriteService.remove((String) auth.getPrincipal(), itemId);
        return Result.success();
    }

    @GetMapping("/check")
    public Result<Boolean> check(@RequestParam String itemId, Authentication auth) {
        if (auth == null || auth.getPrincipal() == null) {
            return Result.success(false);
        }
        boolean favorited = favoriteService.isFavorite((String) auth.getPrincipal(), itemId);
        return Result.success(favorited);
    }
}
