package com.vis.Nio_Core_ChatServer.repository;

import com.vis.Nio_Core_ChatServer.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IUserRepository extends JpaRepository<User,Long> {
    boolean existsByLoginId(String LoginId);
    boolean existsByUserId(String UserId);

    // for login check
    Optional<User> findByUserName(String userName);
}
