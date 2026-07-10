package com.savi.twiterdemo.controller;

import com.savi.twiterdemo.service.FollowService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/{userId}")
@RequiredArgsConstructor
public class FollowController {

    private final FollowService followService;

    @PostMapping("/follow/{followeeId}")
    @ResponseStatus(HttpStatus.CREATED)
    public void follow(@PathVariable Long userId, @PathVariable Long followeeId) {
        followService.follow(userId, followeeId);
    }

    @GetMapping("/following")
    public List<Long> getFollowing(@PathVariable Long userId) {
        return followService.getFollowing(userId);
    }
}
