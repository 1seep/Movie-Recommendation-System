package com.movie.controller;

import com.movie.common.Result;
import com.movie.entity.User;
import com.movie.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<User> login(@RequestBody User user, HttpSession session) {
        String captchaCode = (String) session.getAttribute("captchaCode");
        if (captchaCode == null || captchaCode.isEmpty()) {
            return Result.error("请先获取验证码");
        }
        if (user.getCaptcha() == null || !user.getCaptcha().equalsIgnoreCase(captchaCode)) {
            return Result.error("验证码错误");
        }
        session.removeAttribute("captchaCode");
        User loggedInUser = userService.login(user.getUsername(), user.getPassword());
        if (loggedInUser != null) {
            session.setAttribute("userId", loggedInUser.getId());
            session.setAttribute("username", loggedInUser.getUsername());
            System.out.println("登录成功 - 用户ID: " + loggedInUser.getId());
            System.out.println("登录成功 - 用户名: " + loggedInUser.getUsername());
            System.out.println("登录成功 - 角色: " + loggedInUser.getRole());
            return Result.success("登录成功", loggedInUser);
        }
        return Result.error("用户名或密码错误");
    }

    @PostMapping("/register")
    public Result<String> register(@RequestBody User user, HttpSession session) {
        String captchaCode = (String) session.getAttribute("captchaCode");
        if (captchaCode == null || captchaCode.isEmpty()) {
            return Result.error("请先获取验证码");
        }
        if (user.getCaptcha() == null || !user.getCaptcha().equalsIgnoreCase(captchaCode)) {
            return Result.error("验证码错误");
        }
        session.removeAttribute("captchaCode");
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.error("用户名和密码不能为空");
        }
        if (userService.register(user)) {
            return Result.success("注册成功", null);
        }
        return Result.error("用户名已存在");
    }

    @GetMapping("/logout")
    public Result<String> logout(HttpSession session) {
        session.invalidate();
        return Result.success("退出成功", null);
    }

    @GetMapping("/current")
    public Result<User> getCurrentUser(HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        System.out.println("获取当前用户 - userId: " + userId);
        if (userId != null) {
            User user = userService.getById(userId);
            System.out.println("获取当前用户 - 用户名: " + user.getUsername());
            System.out.println("获取当前用户 - 角色: " + user.getRole());
            return Result.success(user);
        }
        return Result.error(401, "未登录");
    }
}