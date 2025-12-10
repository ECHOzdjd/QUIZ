package com.quiz.entity;

import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 题目实体类
 */
@Data
public class Question {
    private Long id;
    private String question;
    private String answersJson; // 存储JSON格式的答案数组
    private List<Answer> answers; // 用于业务逻辑
    private Date createTime;
    private Date updateTime;
}
