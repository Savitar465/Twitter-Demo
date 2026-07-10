package com.savi.twiterdemo.repository;

import com.savi.twiterdemo.entity.Post;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostRepository extends JpaRepository<Post, Long> {

    @Query("""
            SELECT p FROM Post p
            WHERE p.senderId = :userId
               OR p.senderId IN (SELECT f.followeeId FROM Follow f WHERE f.followerId = :userId)
            ORDER BY p.timestamp DESC
            """)
    List<Post> findTimeline(@Param("userId") Long userId);
}
