package com.vis.Nio_Core_ChatServer.service;

import com.vis.Nio_Core_ChatServer.connection.ConnectionManager;
import com.vis.Nio_Core_ChatServer.dto.*;
import com.vis.Nio_Core_ChatServer.entity.Message;
import com.vis.Nio_Core_ChatServer.enums.UserType;
import com.vis.Nio_Core_ChatServer.repository.IMessageRepository;
import com.vis.Nio_Core_ChatServer.utility.Constant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.channels.SocketChannel;
import java.util.List;
import java.util.Map;

@Service
public class RequestProcessor {
    @Autowired
    private IUserservice _userService;
    
    @Autowired
    private IMessageService _messageService;

    private final ObjectMapper _objectMapper = new ObjectMapper();

    public ServerResponse processRequest(String json, SocketChannel socketChannel)throws IOException{
        // JSON -> to Request  only
        Request baseRequest = _objectMapper.readValue(json, Request.class);
        if(baseRequest.getRequestType()==null||baseRequest.getRequestType().isBlank()){
            System.out.println("Request Type is Missing");
        }
        String requestType = baseRequest.getRequestType();
        System.out.println("baserequest type is"+" "+requestType);

        if("MESSAGE".equalsIgnoreCase(requestType)){
            RequestMessage requestMessage = _objectMapper.readValue(json, RequestMessage.class);
            ServerResponse messageResponse = _messageService.sendMessage(requestMessage);
            return messageResponse;

        } else if ("LOGIN".equalsIgnoreCase(requestType)) {
            // convert json to java login dto object
            RequestLogin loginUser = _objectMapper.readValue(json,RequestLogin.class);
            // call userservice Login method
            ServerResponse loginResponse = _userService.login(loginUser);
            // store all online user inside a map with socketchannel
            if("sucess".equalsIgnoreCase(loginResponse.getStatus())){
                ConnectionManager.addUser(loginResponse.getUserName(),socketChannel);
            }
            return loginResponse;


        } else if ("REGISTER".equalsIgnoreCase(requestType)) {
            // call userservice register method()
            RequestRegister registerRequest = _objectMapper.readValue(json, RequestRegister.class);
            ServerResponse serverRegisterResponse = _userService.registerNewUser(registerRequest);
            return serverRegisterResponse;

        } else if ("GetUser".equalsIgnoreCase(requestType)) {
            Map<String, UserType> allUserMap = _userService.getAllUserMap();
            ServerResponse serverResponse = new ServerResponse();
            serverResponse.setMessage("Fetch all user and their Usertype");
            serverResponse.setData(allUserMap);
            return serverResponse;


        } else if ("Getmessage".equalsIgnoreCase(requestType)) {
            RequestGetMessage requestGetMessage = _objectMapper.readValue(json, RequestGetMessage.class);
            List<MessageDto> newMessages = _messageService.getNewMessages(requestGetMessage.getUserName());

            // convert list<Message> to ServerResponse dto class object
            ServerResponse serverResponse = new ServerResponse();
            serverResponse.setStatus(Constant.Sucess);
            serverResponse.setData(newMessages);
            serverResponse.setMessage("message fetch sucessfully");
            return serverResponse;


        } else{
          // throw new RequestTypeMisMatchException("Invalid Request type");
           ServerResponse invalidRequestType = new ServerResponse();
           invalidRequestType.setStatus(Constant.Failure);
           invalidRequestType.setMessage("invalid Request-Type plz Choose valid request-Type");
           return invalidRequestType;
        }

    }


}
