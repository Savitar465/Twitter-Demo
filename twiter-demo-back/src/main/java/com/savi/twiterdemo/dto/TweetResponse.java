package com.savi.twiterdemo.dto;

import com.savi.twiterdemo.entity.Post;

public record TweetResponse(Long id, Long senderId, String text, Long timestamp) {

    public static TweetResponse from(Post post) {
        return new TweetResponse(post.getId(), post.getSenderId(), post.getText(), post.getTimestamp());
    }
}
