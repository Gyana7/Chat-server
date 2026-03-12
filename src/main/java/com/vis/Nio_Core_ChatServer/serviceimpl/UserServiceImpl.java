package com.vis.Nio_Core_ChatServer.serviceimpl;

import com.vis.Nio_Core_ChatServer.dto.RequestLogin;
import com.vis.Nio_Core_ChatServer.dto.RequestRegister;
import com.vis.Nio_Core_ChatServer.dto.ServerResponse;
import com.vis.Nio_Core_ChatServer.entity.User;
import com.vis.Nio_Core_ChatServer.enums.UserType;
import com.vis.Nio_Core_ChatServer.jwt.JwtService;
import com.vis.Nio_Core_ChatServer.repository.IUserRepository;
import com.vis.Nio_Core_ChatServer.service.IUserservice;
import com.vis.Nio_Core_ChatServer.utility.Constant;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements IUserservice {

    @Autowired
    private IUserRepository _userRepository;

    @Autowired
    private PasswordEncoder _bcryptPassword;

    @Autowired
    private JwtService _jwtService;

    @Override
    @Transactional
    public ServerResponse registerNewUser(RequestRegister register) {
        // check user available or not

        ServerResponse serverRespondto = new ServerResponse();

        //  Check userId
        if (_userRepository.existsByUserId(register.getUserId())) {
            serverRespondto.setStatus("FAILED");
            serverRespondto.setMessage("UserId already exists");
            return serverRespondto;
        }
        if(_userRepository.existsByLoginId(register.getLoginId())){
            serverRespondto.setStatus("FAILED");
            serverRespondto.setMessage("LoginId already exists");
            return serverRespondto;
        }

        // create user class object

        User user = new User();
        user.setUserName(register.getUserName());
        user.setUserId(register.getUserId());
        user.setUserType(register.getUserType());
        user.setLoginId(register.getLoginId());
        // Encript password before saving
        String encriptPassword = _bcryptPassword.encode(register.getPassword());
        user.setPassword(encriptPassword);

        _userRepository.save(user);

        // convert user entity to server response dto

        serverRespondto.setMessage("user saved sucessfully with id"+user.getId());
        serverRespondto.setStatus("SUCESS");
        serverRespondto.setRequestId(user.getId());
        serverRespondto.setUserName(user.getUserName());

        return serverRespondto;
    }

    @Override
    public ServerResponse login(RequestLogin login) {
        ServerResponse loginresponse = new ServerResponse();
        Optional<User> UserName = _userRepository.findByUserName(login.getUserName());
        if(UserName.isEmpty()){
            loginresponse.setStatus(Constant.Failed);
            loginresponse.setMessage(" invalid username sorry User name not found in database");
            return loginresponse;
        }
        // get user object from optional
        User user = UserName.get();
        boolean passwordmatch = _bcryptPassword.matches(login.getPassword(), user.getPassword());

        // call jwtservice for generateToken value
        String jwtToken = _jwtService.generateToken(user.getUserName());


        if(!passwordmatch){
            loginresponse.setStatus(Constant.Failed);
            loginresponse.setMessage("Invalid  pasword");
            return loginresponse;
        }
        loginresponse.setStatus(Constant.Sucess);
        loginresponse.setMessage(" Login sucessfully ");
        loginresponse.setUserName(user.getUserName());
        loginresponse.setJwtToken(jwtToken);
        return loginresponse;
    }

    @Override
    public Map<String, UserType> getAllUserMap() {
        List<User> alluser = _userRepository.findAll();

        Map<String, UserType> usermap = alluser.stream()
                .collect(Collectors.toMap(
                        user -> user.getUserName(),
                        user -> user.getUserType()));


        return usermap;

    }
}
