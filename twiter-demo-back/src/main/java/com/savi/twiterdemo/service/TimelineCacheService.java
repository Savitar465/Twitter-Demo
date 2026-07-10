package com.savi.twiterdemo.service;

import com.savi.twiterdemo.dto.TweetResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * In-memory timeline cache (fan-out on write, DDIA style).
 * Key: userId — Value: that user's home timeline, newest first.
 */
@Service
@Slf4j
public class TimelineCacheService {

    private final Map<Long, List<TweetResponse>> cache = new ConcurrentHashMap<>();

    public Optional<List<TweetResponse>> get(Long userId) {
        List<TweetResponse> timeline = cache.get(userId);
        if (timeline == null) {
            log.info("[CACHE] ¿Existe cache para el usuario {}? -> NO", userId);
            return Optional.empty();
        }
        log.info("[CACHE] ¿Existe cache para el usuario {}? -> SI, retornando {} tweets desde cache",
                userId, timeline.size());
        return Optional.of(List.copyOf(timeline));
    }

    public void put(Long userId, List<TweetResponse> timeline) {
        cache.put(userId, new ArrayList<>(timeline));
        log.info("[CACHE] Timeline del usuario {} cargado en cache ({} tweets)", userId, timeline.size());
    }

    /** Prepends the post to the user's timeline only if it is already cached. */
    public void addPostIfCached(Long userId, TweetResponse post) {
        cache.computeIfPresent(userId, (id, timeline) -> {
            List<TweetResponse> updated = new ArrayList<>(timeline.size() + 1);
            updated.add(post);
            updated.addAll(timeline);
            log.info("[CACHE] Fan-out: post {} agregado al timeline cacheado del usuario {}", post.id(), id);
            return updated;
        });
    }

    public boolean contains(Long userId) {
        return cache.containsKey(userId);
    }

    public void evict(Long userId) {
        if (cache.remove(userId) != null) {
            log.info("[CACHE] Cache del usuario {} invalidado", userId);
        }
    }
}
