package com.quiz.controller;

import com.quiz.entity.Result;
import com.quiz.entity.User;
import com.quiz.service.UserService;
import com.quiz.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户Controller（用户端）
 */
@RestController
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result login(@RequestBody Map<String, String> loginData) {
        String username = loginData.get("username");
        String password = loginData.get("password");
        
        System.out.println("用户登录请求 - username: " + username + ", password: " + password);

        if (StringUtils.isAnyBlank(username, password)) {
            return Result.error("用户名或密码为空");
        }

        User user = userService.login(username, password);
        System.out.println("查询用户结果: " + user);
        
        if (user != null) {
            Claims claims = Jwts.claims();
            claims.put("id", user.getId());
            claims.put("username", user.getUsername());
            claims.put("role", user.getRole());

            String token = JwtUtil.generateTokenWithClaims(claims);
            Result result = Result.success("用户登录成功");
            result.setData(token);
            
            // 如果是管理员，在result中标记角色
            if ("admin".equals(user.getRole())) {
                Map<String, Object> data = new java.util.HashMap<>();
                data.put("token", token);
                data.put("role", "admin");
                result.setData(data);
            }
            
            return result;
        } else {
            System.out.println("用户登录失败 - 用户名或密码错误");
            return Result.error("用户登录失败");
        }
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result register(@RequestBody Map<String, String> registerData) {
        String username = registerData.get("username");
        String password = registerData.get("password");

        if (StringUtils.isAnyBlank(username, password)) {
            return Result.error("用户名或密码为空");
        }

        if (username.length() < 3) {
            return Result.error("用户名长度不能少于3个字符");
        }

        if (password.length() < 6) {
            return Result.error("密码长度不能少于6个字符");
        }

        boolean success = userService.register(username, password);
        if (success) {
            return Result.success("注册成功");
        } else {
            return Result.error("用户名已存在");
        }
    }
}
