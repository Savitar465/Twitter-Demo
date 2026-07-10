package com.savi.twiterdemo.repository;

import com.savi.twiterdemo.entity.Follow;
import com.savi.twiterdemo.entity.FollowId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FollowRepository extends JpaRepository<Follow, FollowId> {

    @Query("SELECT f.followerId FROM Follow f WHERE f.followeeId = :followeeId")
    List<Long> findFollowerIds(@Param("followeeId") Long followeeId);

    @Query("SELECT f.followeeId FROM Follow f WHERE f.followerId = :followerId")
    List<Long> findFolloweeIds(@Param("followerId") Long followerId);
}
