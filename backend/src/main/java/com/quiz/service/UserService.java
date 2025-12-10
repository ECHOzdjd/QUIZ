package com.quiz.service;

import com.quiz.entity.User;
import com.quiz.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户Service
 */
@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    /**
     * 用户登录
     */
    public User login(String username, String password) {
        // MD5加密密码
        String encryptedPassword = DigestUtils.md5DigestAsHex(password.getBytes());
        return userMapper.findByUsernameAndPassword(username, encryptedPassword);
    }

    /**
     * 用户注册
     */
    public boolean register(String username, String password) {
        // 检查用户名是否已存在
        if (userMapper.findByUsername(username) != null) {
            return false;
        }

        User user = new User();
        user.setUsername(username);
        // MD5加密密码
        user.setPassword(DigestUtils.md5DigestAsHex(password.getBytes()));
        user.setRole("user"); // 默认为普通用户
        
        return userMapper.insert(user) > 0;
    }

    /**
     * 添加用户（管理员功能）
     */
    public boolean addUser(String username, String password, String role) {
        // 检查用户名是否已存在
        if (userMapper.findByUsername(username) != null) {
            return false;
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(DigestUtils.md5DigestAsHex(password.getBytes()));
        user.setRole(role);
        
        return userMapper.insert(user) > 0;
    }

    /**
     * 获取用户列表（分页）
     */
    public Map<String, Object> getUserList(int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<User> list = userMapper.findByPage(offset, pageSize);
        int total = userMapper.count();

        // 移除密码字段
        list.forEach(user -> user.setPassword(null));

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        
        return result;
    }

    /**
     * 搜索用户
     */
    public Map<String, Object> searchUser(String keyword, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<User> list = userMapper.searchByKeyword(keyword, offset, pageSize);
        int total = userMapper.countByKeyword(keyword);

        // 移除密码字段
        list.forEach(user -> user.setPassword(null));

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        
        return result;
    }

    /**
     * 更新用户
     */
    public boolean updateUser(Long id, String role) {
        User user = new User();
        user.setId(id);
        user.setRole(role);
        return userMapper.update(user) > 0;
    }

    /**
     * 重置密码为123456
     */
    public boolean resetPassword(Long id) {
        String defaultPassword = "123456";
        String encryptedPassword = DigestUtils.md5DigestAsHex(defaultPassword.getBytes());
        return userMapper.resetPassword(id, encryptedPassword) > 0;
    }

    /**
     * 删除用户
     */
    public boolean deleteUser(Long id) {
        return userMapper.deleteById(id) > 0;
    }

    /**
     * 根据ID查询用户
     */
    public User getUserById(Long id) {
        return userMapper.findById(id);
    }
}
