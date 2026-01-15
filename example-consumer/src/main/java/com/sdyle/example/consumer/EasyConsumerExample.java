package com.sdyle.example.consumer;

import com.sdyle.example.common.model.User;
import com.sdyle.example.common.service.UserService;
import com.sdyle.sdrpc.proxy.ServiceProxyFactory;

public class EasyConsumerExample {


    public static void main(String[] args){
        // 动态代理
        UserService userService = ServiceProxyFactory.getProxy(UserService.class);

        User user = new User();
        user.setName("sdyle");

        User newuser = userService.getUser(user);
        User newuser1 = userService.getUser(user);
        if(newuser != null){
            System.out.println(newuser.getName());
        }
        else{
            System.out.println("user == null");
        }

    }
}
