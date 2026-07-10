package com.savi.twiterdemo.service;

import com.savi.twiterdemo.entity.Follow;
import com.savi.twiterdemo.exception.NotFoundException;
import com.savi.twiterdemo.repository.FollowRepository;
import com.savi.twiterdemo.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class FollowService {

    private final FollowRepository followRepository;
    private final UserRepository userRepository;
    private final TimelineCacheService timelineCache;

    @Transactional
    public void follow(Long followerId, Long followeeId) {
        requireUser(followerId);
        requireUser(followeeId);
        if (followerId.equals(followeeId)) {
            throw new IllegalArgumentException("A user cannot follow themselves");
        }
        followRepository.save(new Follow(followerId, followeeId));
        log.info("[FOLLOW] Usuario {} ahora sigue al usuario {}", followerId, followeeId);
        // The follower's timeline changed: drop the cache so the next
        // getTimeline reloads it from the DB including the new followee.
        timelineCache.evict(followerId);
    }

    @Transactional(readOnly = true)
    public List<Long> getFollowing(Long userId) {
        requireUser(userId);
        return followRepository.findFolloweeIds(userId);
    }

    private void requireUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new NotFoundException("User not found: " + userId);
        }
    }
}
