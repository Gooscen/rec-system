package com.recommendation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recommendation.entity.UserFavorite;
import com.recommendation.mapper.UserFavoriteMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserFavoriteService {

    private final UserFavoriteMapper userFavoriteMapper;

    public Page<UserFavorite> listByUser(String userId, int page, int size) {
        Page<UserFavorite> p = new Page<>(page, size);
        LambdaQueryWrapper<UserFavorite> q = new LambdaQueryWrapper<>();
        q.eq(UserFavorite::getUserId, userId).orderByDesc(UserFavorite::getCreatedAt);
        return userFavoriteMapper.selectPage(p, q);
    }

    public boolean isFavorite(String userId, String itemId) {
        return userFavoriteMapper.selectCount(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .eq(UserFavorite::getItemId, itemId)) > 0;
    }

    public boolean add(String userId, String itemId) {
        if (isFavorite(userId, itemId)) return true;
        UserFavorite f = new UserFavorite();
        f.setUserId(userId);
        f.setItemId(itemId);
        return userFavoriteMapper.insert(f) > 0;
    }

    public boolean remove(String userId, String itemId) {
        return userFavoriteMapper.delete(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .eq(UserFavorite::getItemId, itemId)) > 0;
    }
}
