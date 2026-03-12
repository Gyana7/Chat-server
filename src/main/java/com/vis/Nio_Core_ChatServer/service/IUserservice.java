package com.vis.Nio_Core_ChatServer.service;

import com.vis.Nio_Core_ChatServer.dto.RequestLogin;
import com.vis.Nio_Core_ChatServer.dto.RequestRegister;
import com.vis.Nio_Core_ChatServer.dto.ServerResponse;

import com.vis.Nio_Core_ChatServer.enums.UserType;


import java.util.Map;

public interface IUserservice {
    public ServerResponse registerNewUser(RequestRegister register);
    public ServerResponse login(RequestLogin login);
    public Map<String, UserType> getAllUserMap();
}
