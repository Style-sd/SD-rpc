package com.sdyle.example.common.service;

import com.sdyle.example.common.model.User;

public interface UserService {

    /**
     * 获取用户
     *
     */
    User getUser(User user);

    /**
     * 测试mock
     */
    default short getNumber(){
        return 1;
    }

}
