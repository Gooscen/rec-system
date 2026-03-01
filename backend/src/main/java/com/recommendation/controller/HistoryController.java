package com.recommendation.controller;

import com.recommendation.common.Result;
import com.recommendation.entity.UserHistory;
import com.recommendation.service.ItemService;
import com.recommendation.service.UserHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/history")
@RequiredArgsConstructor
public class HistoryController {

    private final UserHistoryService historyService;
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
        var p = historyService.listByUser(userId, page, size);
        List<String> itemIds = p.getRecords().stream().map(UserHistory::getItemId).collect(Collectors.toList());
        Map<String, Object> data = new HashMap<>();
        data.put("list", itemService.listByIds(itemIds));
        data.put("total", p.getTotal());
        return Result.success(data);
    }

    @PostMapping
    public Result<Void> record(@RequestBody Map<String, String> body, Authentication auth) {
        if (auth == null || auth.getPrincipal() == null) {
            return Result.success();
        }
        String itemId = body.get("itemId");
        if (itemId != null && !itemId.isBlank()) {
            historyService.record((String) auth.getPrincipal(), itemId);
        }
        return Result.success();
    }
}
