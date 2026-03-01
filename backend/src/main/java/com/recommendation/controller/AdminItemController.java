package com.recommendation.controller;

import com.recommendation.common.Result;
import com.recommendation.entity.Item;
import com.recommendation.service.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/items")
@RequiredArgsConstructor
public class AdminItemController {

    private final ItemService itemService;

    @GetMapping
    public Result<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category) {
        var p = itemService.listAdmin(page, size, keyword, category);
        Map<String, Object> data = new HashMap<>();
        data.put("list", p.getRecords());
        data.put("total", p.getTotal());
        return Result.success(data);
    }

    @PostMapping
    public Result<Item> save(@RequestBody Item item) {
        itemService.saveOrUpdate(item);
        return Result.success(item);
    }

    @PutMapping("/{itemId}")
    public Result<Void> update(@PathVariable String itemId, @RequestBody Item item) {
        item.setItemId(itemId);
        if (itemService.saveOrUpdate(item)) {
            return Result.success();
        }
        return Result.error(500, "更新失败");
    }

    @PutMapping("/{itemId}/status")
    public Result<Void> updateStatus(@PathVariable String itemId, @RequestBody Map<String, Integer> body) {
        Integer isActive = body.get("isActive");
        if (isActive == null || (isActive != 0 && isActive != 1)) {
            return Result.error(400, "isActive 必须为 0 或 1");
        }
        if (itemService.updateActive(itemId, isActive)) {
            return Result.success();
        }
        return Result.error(500, "更新失败");
    }
}
