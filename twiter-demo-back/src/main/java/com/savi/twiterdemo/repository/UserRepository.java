package com.savi.twiterdemo.repository;

import com.savi.twiterdemo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
