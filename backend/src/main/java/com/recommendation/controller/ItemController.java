package com.recommendation.controller;

import com.recommendation.common.Result;
import com.recommendation.entity.Item;
import com.recommendation.service.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    @GetMapping("/{itemId}")
    public Result<Item> getById(@PathVariable String itemId) {
        Item item = itemService.getById(itemId);
        if (item == null) {
            return Result.error(404, "商户不存在");
        }
        return Result.success(item);
    }

    @GetMapping("/search")
    public Result<Map<String, Object>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        var p = itemService.search(keyword, category, page, size);
        Map<String, Object> data = new HashMap<>();
        data.put("list", p.getRecords());
        data.put("total", p.getTotal());
        return Result.success(data);
    }
}
