package com.sdyle.example.springboot.consumer;

import com.sdyle.example.common.model.User;
import com.sdyle.example.common.service.UserService;
import com.sdyle.sdrpc.springboot.starter.annotation.RpcReference;
import org.springframework.stereotype.Service;

@Service
public class ExampleServiceImpl {

    @RpcReference
    private UserService userService;

    public void test() {
        User user = new User();
        user.setName("sdyle");
        User resultUser = userService.getUser(user);
        System.out.println(resultUser.getName());
    }

}
