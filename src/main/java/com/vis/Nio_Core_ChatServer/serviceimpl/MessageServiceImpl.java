package com.vis.Nio_Core_ChatServer.serviceimpl;

import com.vis.Nio_Core_ChatServer.connection.ConnectionManager;
import com.vis.Nio_Core_ChatServer.dto.MessageDto;
import com.vis.Nio_Core_ChatServer.dto.RequestMessage;
import com.vis.Nio_Core_ChatServer.dto.ServerResponse;
import com.vis.Nio_Core_ChatServer.entity.Message;
import com.vis.Nio_Core_ChatServer.entity.User;
import com.vis.Nio_Core_ChatServer.repository.IMessageRepository;
import com.vis.Nio_Core_ChatServer.repository.IUserRepository;
import com.vis.Nio_Core_ChatServer.service.IMessageService;
import com.vis.Nio_Core_ChatServer.utility.Constant;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@Service
public class MessageServiceImpl implements IMessageService {
    @Autowired
    private IMessageRepository _messageRepository;
    @Autowired
    private IUserRepository _userRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional
    public ServerResponse sendMessage(RequestMessage requestmessage) {
        ServerResponse messageResponse = new ServerResponse();
        Optional<User> sender = _userRepository.findByUserName(requestmessage.getUserFrom());
        if (sender.isEmpty()) {
            messageResponse.setStatus(Constant.Failed);
            messageResponse.setMessage("sender Name not found in database");
            return messageResponse;
        }

        // get sender user object
        User userFrom = sender.get();

        Optional<User> reciver = _userRepository.findByUserName(requestmessage.getUserTo());
        if (reciver.isEmpty()) {
            messageResponse.setStatus(Constant.Failed);
            messageResponse.setMessage("Reciver Name not found in database");
            return messageResponse;
        }
        // reciver user object
        User userTo = reciver.get();

        // create Message class object
        Message message = new Message();
        message.setMessage(requestmessage.getMessage());
        message.setUserFrom(userFrom);
        message.setUserTo(userTo);
        message.setSendAt(LocalDateTime.now());
        _messageRepository.save(message);


        // convert it into server response
        messageResponse.setStatus(Constant.Sucess);
        messageResponse.setMessage(message.getMessage());
        messageResponse.setUserTo(message.getUserTo().getUserName());
        messageResponse.setUserFrom(message.getUserFrom().getUserName());

        try {

            SocketChannel reciverChannel = ConnectionManager.getSocketchannel(requestmessage.getUserTo());
            if (reciverChannel != null) {

                String jsonresponse = objectMapper.writeValueAsString(messageResponse)+ "\n";
                byte[] bytes = jsonresponse.getBytes();
                ByteBuffer buffer = ByteBuffer.wrap(bytes);
                while (buffer.hasRemaining()) {
                    reciverChannel.write(buffer);
                }

                System.out.println("Message delivered to " + requestmessage.getUserTo());
            } else {
                System.out.println("Receiver offline: " + requestmessage.getUserTo());

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    return messageResponse;

    }

    @Override
    public List<MessageDto> getNewMessages(String username) {
        List<Message> messagelist = _messageRepository.findByUserToUserNameAndDeliveredFalse(username);
        for(Message message : messagelist){
            message.setDelivered(true);
            message.setReciveAt(LocalDateTime.now());
        }

        List<Message> savedallmessage = _messageRepository.saveAll(messagelist);

        // convert entity to message dto
        List<MessageDto> messagedtolist = savedallmessage.stream()
                .map(messagedto -> {
                    MessageDto dto = new MessageDto();
                    dto.setMessage(messagedto.getMessage());
                    dto.setUserFrom(messagedto.getUserFrom().getUserName());
                    dto.setUserTo(messagedto.getUserTo().getUserName());
                    return dto;
                }).toList();

return messagedtolist;
    }


}
