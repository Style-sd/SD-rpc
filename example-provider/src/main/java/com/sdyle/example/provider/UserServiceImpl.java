package com.sdyle.example.provider;

import com.sdyle.example.common.model.User;
import com.sdyle.example.common.service.UserService;

public class UserServiceImpl implements UserService {

    @Override
    public User getUser(User user) {
        System.out.println("用户名:" + user.getName());
        return user;
    }
}
