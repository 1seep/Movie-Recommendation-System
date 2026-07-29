package com.movie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.movie.entity.User;

public interface UserService extends IService<User> {
    User login(String username, String password);
    boolean register(User user);
    User findByUsername(String username);
}