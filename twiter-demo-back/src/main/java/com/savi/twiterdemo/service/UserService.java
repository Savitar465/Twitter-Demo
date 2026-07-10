package com.savi.twiterdemo.service;

import com.savi.twiterdemo.dto.CreateUserRequest;
import com.savi.twiterdemo.dto.UserResponse;
import com.savi.twiterdemo.entity.User;
import com.savi.twiterdemo.exception.NotFoundException;
import com.savi.twiterdemo.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(Long id) {
        return userRepository.findById(id)
                .map(UserResponse::from)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        User user = User.builder()
                .screenName(request.screenName())
                .profileImage(request.profileImage())
                .build();
        return UserResponse.from(userRepository.save(user));
    }
}
