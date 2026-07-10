package com.savi.twiterdemo.dto;

import com.savi.twiterdemo.entity.User;

public record UserResponse(Long id, String screenName, String profileImage) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getScreenName(), user.getProfileImage());
    }
}
