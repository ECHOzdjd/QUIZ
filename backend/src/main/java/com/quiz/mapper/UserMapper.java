package com.quiz.mapper;

import com.quiz.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper {

    /**
     * 根据用户名查询用户
     */
    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(String username);

    /**
     * 根据用户名和密码查询用户
     */
    @Select("SELECT * FROM user WHERE username = #{username} AND password = #{password}")
    User findByUsernameAndPassword(@Param("username") String username, @Param("password") String password);

    /**
     * 插入用户
     */
    @Insert("INSERT INTO user(username, password, role, create_time, update_time) " +
            "VALUES(#{username}, #{password}, #{role}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    /**
     * 根据ID查询用户
     */
    @Select("SELECT * FROM user WHERE id = #{id}")
    User findById(Long id);

    /**
     * 分页查询用户列表
     */
    @Select("SELECT * FROM user ORDER BY create_time DESC LIMIT #{offset}, #{pageSize}")
    List<User> findByPage(@Param("offset") int offset, @Param("pageSize") int pageSize);

    /**
     * 查询用户总数
     */
    @Select("SELECT COUNT(*) FROM user")
    int count();

    /**
     * 根据关键词搜索用户
     */
    @Select("SELECT * FROM user WHERE username LIKE CONCAT('%', #{keyword}, '%') " +
            "ORDER BY create_time DESC LIMIT #{offset}, #{pageSize}")
    List<User> searchByKeyword(@Param("keyword") String keyword, @Param("offset") int offset, @Param("pageSize") int pageSize);

    /**
     * 根据关键词搜索用户总数
     */
    @Select("SELECT COUNT(*) FROM user WHERE username LIKE CONCAT('%', #{keyword}, '%')")
    int countByKeyword(String keyword);

    /**
     * 更新用户
     */
    @Update("UPDATE user SET role = #{role}, update_time = NOW() WHERE id = #{id}")
    int update(User user);

    /**
     * 重置密码
     */
    @Update("UPDATE user SET password = #{password}, update_time = NOW() WHERE id = #{id}")
    int resetPassword(@Param("id") Long id, @Param("password") String password);

    /**
     * 删除用户
     */
    @Delete("DELETE FROM user WHERE id = #{id}")
    int deleteById(Long id);
}
