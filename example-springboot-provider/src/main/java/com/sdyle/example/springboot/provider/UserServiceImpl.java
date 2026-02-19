package com.sdyle.example.springboot.provider;

import com.sdyle.example.common.model.User;
import com.sdyle.example.common.service.UserService;
import com.sdyle.sdrpc.springboot.starter.annotation.RpcService;
import org.springframework.stereotype.Service;

@Service
@RpcService
public class UserServiceImpl implements UserService {

    @Override
    public User getUser(User user) {
        System.out.println("用户名:" + user.getName());
        return user;
    }
}
