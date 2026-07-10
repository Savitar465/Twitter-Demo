package com.savi.twiterdemo.controller;

import com.savi.twiterdemo.dto.PostTweetRequest;
import com.savi.twiterdemo.dto.TweetResponse;
import com.savi.twiterdemo.service.TweetService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/{userId}")
@RequiredArgsConstructor
public class TweetController {

    private final TweetService tweetService;

    @GetMapping("/timeline")
    public List<TweetResponse> getTimeline(@PathVariable Long userId) {
        return tweetService.getTimeline(userId);
    }

    @PostMapping("/tweets")
    @ResponseStatus(HttpStatus.CREATED)
    public TweetResponse postTweet(@PathVariable Long userId, @RequestBody PostTweetRequest request) {
        return tweetService.postTweet(userId, request.message());
    }
}
