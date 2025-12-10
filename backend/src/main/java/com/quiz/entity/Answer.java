package com.quiz.entity;

import lombok.Data;

/**
 * 答案选项实体类
 */
@Data
public class Answer {
    private String text;
    private Boolean correct;

    public Answer() {}

    public Answer(String text, Boolean correct) {
        this.text = text;
        this.correct = correct;
    }
}
