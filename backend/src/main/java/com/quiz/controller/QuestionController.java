package com.quiz.controller;

import com.quiz.entity.Question;
import com.quiz.entity.Result;
import com.quiz.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 题目Controller（用户端）
 */
@RestController
public class QuestionController {

    @Autowired
    private QuestionService questionService;

    /**
     * 获取所有题目（需要登录）
     */
    @GetMapping("/getQuestion")
    public Result getQuestion() {
        List<Question> questions = questionService.getAllQuestions();
        return Result.success(questions);
    }
}
