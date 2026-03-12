package com.vis.Nio_Core_ChatServer.entity;

import com.vis.Nio_Core_ChatServer.enums.UserType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;



@Entity
@Table(name = "user")
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class User extends Base{
    @Column(name = "username",nullable = false)
    private String userName;
    @Column(name = "userid",unique = true,nullable = false)
    private String userId;
    @Column(name = "loginId",nullable = false,unique = true)
    private String loginId;
    @Column(name = "password",nullable = false)
    private String password;
    @Enumerated(EnumType.STRING)
    @Column(name = "usertype",nullable = false)
    private UserType userType;
}
