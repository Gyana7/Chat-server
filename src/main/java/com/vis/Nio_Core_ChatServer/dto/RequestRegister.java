package com.vis.Nio_Core_ChatServer.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import com.vis.Nio_Core_ChatServer.enums.UserType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RequestRegister extends Request {

    private String userName;

    private String password;

    private String userId;

    private String loginId;

    private UserType userType;

}
