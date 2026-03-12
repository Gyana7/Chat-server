package com.vis.Nio_Core_ChatServer.service;

import com.vis.Nio_Core_ChatServer.dto.MessageDto;
import com.vis.Nio_Core_ChatServer.dto.RequestMessage;
import com.vis.Nio_Core_ChatServer.dto.ServerResponse;
import com.vis.Nio_Core_ChatServer.entity.Message;

import java.util.List;

public interface IMessageService {
    public ServerResponse sendMessage(RequestMessage requestmessage);
    List<MessageDto> getNewMessages(String username);

}
