package com.quiz.controller;

import com.quiz.entity.Answer;
import com.quiz.entity.Result;
import com.quiz.entity.User;
import com.quiz.service.UserService;
import com.quiz.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理员Controller
 */
@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    /**
     * 管理员登录
     */
    @PostMapping("/login")
    public Result adminLogin(@RequestBody Map<String, String> loginData) {
        String username = loginData.get("username");
        String password = loginData.get("password");

        if (StringUtils.isAnyBlank(username, password)) {
            return Result.error("用户名或密码为空");
        }

        User user = userService.login(username, password);
        if (user != null) {
            // 检查是否是管理员
            if (!"admin".equals(user.getRole())) {
                return Result.error("您不是管理员，无法登录后台");
            }

            Claims claims = Jwts.claims();
            claims.put("id", user.getId());
            claims.put("username", user.getUsername());
            claims.put("role", user.getRole());

            String token = JwtUtil.generateTokenWithClaims(claims);
            
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("role", "admin");
            
            Result result = Result.success("管理员登录成功");
            result.setData(token);
            return result;
        } else {
            return Result.error("用户名或密码错误");
        }
    }

    /**
     * 获取用户列表（分页）
     */
    @GetMapping("/users")
    public Result getUserList(@RequestParam(defaultValue = "1") int page,
                              @RequestParam(defaultValue = "10") int pageSize) {
        Map<String, Object> result = userService.getUserList(page, pageSize);
        return Result.success(result);
    }

    /**
     * 搜索用户
     */
    @GetMapping("/users/search")
    public Result searchUser(@RequestParam String keyword,
                             @RequestParam(defaultValue = "1") int page,
                             @RequestParam(defaultValue = "10") int pageSize) {
        Map<String, Object> result = userService.searchUser(keyword, page, pageSize);
        return Result.success(result);
    }

    /**
     * 添加用户
     */
    @PostMapping("/users")
    public Result addUser(@RequestBody Map<String, String> userData) {
        String username = userData.get("username");
        String password = userData.get("password");
        String role = userData.get("role");

        if (StringUtils.isAnyBlank(username, password, role)) {
            return Result.error("参数不完整");
        }

        if (!"user".equals(role) && !"admin".equals(role)) {
            return Result.error("角色参数错误");
        }

        boolean success = userService.addUser(username, password, role);
        if (success) {
            return Result.success("添加用户成功");
        } else {
            return Result.error("用户名已存在");
        }
    }

    /**
     * 更新用户
     */
    @PutMapping("/users/{id}")
    public Result updateUser(@PathVariable Long id, @RequestBody Map<String, String> userData) {
        String role = userData.get("role");

        if (StringUtils.isBlank(role)) {
            return Result.error("角色不能为空");
        }

        if (!"user".equals(role) && !"admin".equals(role)) {
            return Result.error("角色参数错误");
        }

        boolean success = userService.updateUser(id, role);
        if (success) {
            return Result.success("更新用户成功");
        } else {
            return Result.error("更新用户失败");
        }
    }

    /**
     * 重置用户密码
     */
    @PutMapping("/users/{id}/reset-password")
    public Result resetPassword(@PathVariable Long id) {
        boolean success = userService.resetPassword(id);
        if (success) {
            return Result.success("密码已重置为：123456");
        } else {
            return Result.error("重置密码失败");
        }
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/users/{id}")
    public Result deleteUser(@PathVariable Long id) {
        boolean success = userService.deleteUser(id);
        if (success) {
            return Result.success("删除用户成功");
        } else {
            return Result.error("删除用户失败");
        }
    }
}
