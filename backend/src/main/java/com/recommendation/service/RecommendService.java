package com.recommendation.service;

import com.recommendation.entity.Item;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RecommendService {

    private final RestTemplate restTemplate;
    private final ItemService itemService;
    private final RecommendationLogService recommendationLogService;

    @Value("${algorithm.base-url:http://localhost:8001}")
    private String algorithmBaseUrl;

    @SuppressWarnings("unchecked")
    public List<Item> recommend(String userId, int topK) {
        String url = algorithmBaseUrl + "/recommend?user_id=" + userId + "&top_k=" + topK;
        try {
            Map<String, Object> resp = restTemplate.getForObject(url, Map.class);
            if (resp == null) return List.of();
            List<String> itemIds = (List<String>) resp.get("item_ids");
            if (itemIds == null || itemIds.isEmpty()) return List.of();
            recommendationLogService.batchInsert(userId, itemIds);
            List<Item> items = itemService.listByIds(itemIds);
            List<Item> ordered = new ArrayList<>();
            for (String id : itemIds) {
                items.stream().filter(i -> id.equals(i.getItemId())).findFirst().ifPresent(ordered::add);
            }
            return ordered;
        } catch (Exception e) {
            return List.of();
        }
    }
}
