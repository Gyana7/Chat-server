package com.vis.Nio_Core_ChatServer.repository;

import com.vis.Nio_Core_ChatServer.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IMessageRepository extends JpaRepository<Message,Long> {

    List<Message> findByUserToUserNameAndDeliveredFalse(String userName);
}
