package com.recommendation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recommendation.entity.Item;
import com.recommendation.mapper.ItemMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemMapper itemMapper;

    public Item getById(String itemId) {
        return itemMapper.selectById(itemId);
    }

    public List<Item> listByIds(List<String> itemIds) {
        if (itemIds == null || itemIds.isEmpty()) return List.of();
        return itemMapper.selectBatchIds(itemIds);
    }

    public Page<Item> search(String keyword, String category, int page, int size) {
        Page<Item> p = new Page<>(page, size);
        LambdaQueryWrapper<Item> q = new LambdaQueryWrapper<>();
        q.eq(Item::getIsActive, 1);
        if (keyword != null && !keyword.isBlank()) {
            q.and(w -> w.like(Item::getItemName, keyword).or().like(Item::getAddress, keyword));
        }
        if (category != null && !category.isBlank()) {
            q.eq(Item::getCategory, category);
        }
        q.orderByDesc(Item::getAvgRating);
        return itemMapper.selectPage(p, q);
    }

    public Page<Item> listAdmin(int page, int size, String keyword, String category) {
        Page<Item> p = new Page<>(page, size);
        LambdaQueryWrapper<Item> q = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            q.like(Item::getItemName, keyword);
        }
        if (category != null && !category.isBlank()) {
            q.eq(Item::getCategory, category);
        }
        q.orderByDesc(Item::getCreatedAt);
        return itemMapper.selectPage(p, q);
    }

    public boolean saveOrUpdate(Item item) {
        if (item.getItemId() == null || item.getItemId().isBlank()) {
            item.setItemId("i_" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 24));
            item.setIsActive(1);
            return itemMapper.insert(item) > 0;
        }
        return itemMapper.updateById(item) > 0;
    }

    public boolean updateActive(String itemId, Integer isActive) {
        Item item = itemMapper.selectById(itemId);
        if (item == null) return false;
        item.setIsActive(isActive);
        return itemMapper.updateById(item) > 0;
    }
}
