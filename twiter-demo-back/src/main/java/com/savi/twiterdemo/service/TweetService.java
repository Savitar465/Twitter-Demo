package com.savi.twiterdemo.service;

import com.savi.twiterdemo.dto.TweetResponse;
import com.savi.twiterdemo.entity.Post;
import com.savi.twiterdemo.exception.NotFoundException;
import com.savi.twiterdemo.repository.FollowRepository;
import com.savi.twiterdemo.repository.PostRepository;
import com.savi.twiterdemo.repository.UserRepository;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TweetService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final FollowRepository followRepository;
    private final TimelineCacheService timelineCache;

    /**
     * Timeline is served from cache, never directly from Postgres.
     * Cache miss -> load from DB once and keep it in cache.
     */
    @Transactional(readOnly = true)
    public List<TweetResponse> getTimeline(Long userId) {
        requireUser(userId);
        return timelineCache.get(userId).orElseGet(() -> loadTimelineIntoCache(userId));
    }

    private List<TweetResponse> loadTimelineIntoCache(Long userId) {
        log.info("[BBDD] Cargando timeline del usuario {} desde la BBDD (por unica vez)...", userId);
        List<TweetResponse> timeline = postRepository.findTimeline(userId).stream()
                .map(TweetResponse::from)
                .toList();
        timelineCache.put(userId, timeline);
        return timeline;
    }

    /**
     * Fan-out on write: the post is stored in the DB and then pushed into every
     * follower's timeline that is already in cache (plus the sender's own).
     */
    @Transactional
    public TweetResponse postTweet(Long userId, String message) {
        requireUser(userId);
        Post post = Post.builder()
                .senderId(userId)
                .text(message)
                .timestamp(Instant.now().getEpochSecond())
                .build();
        TweetResponse tweet = TweetResponse.from(postRepository.save(post));

        timelineCache.addPostIfCached(userId, tweet);

        List<Long> followerIds = followRepository.findFollowerIds(userId);
        log.info("[FAN-OUT] El usuario {} publico el post {} y tiene {} seguidores",
                userId, tweet.id(), followerIds.size());
        for (Long followerId : followerIds) {
            if (timelineCache.contains(followerId)) {
                timelineCache.addPostIfCached(followerId, tweet);
            } else {
                log.info("[FAN-OUT] El seguidor {} no tiene timeline en cache, no se hace nada", followerId);
            }
        }
        return tweet;
    }

    private void requireUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new NotFoundException("User not found: " + userId);
        }
    }
}
