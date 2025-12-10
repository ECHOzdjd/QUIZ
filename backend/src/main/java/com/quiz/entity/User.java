package com.quiz.entity;

import lombok.Data;
import java.util.Date;

/**
 * 用户实体类
 */
@Data
public class User {
    private Long id;
    private String username;
    private String password;
    private String role; // user或admin
    private Date createTime;
    private Date updateTime;
}
