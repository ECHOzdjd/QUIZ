package com.quiz.controller;

import com.quiz.entity.Answer;
import com.quiz.entity.Result;
import com.quiz.service.QuestionService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 管理员题目管理Controller
 */
@RestController
@RequestMapping("/admin")
public class AdminQuestionController {

    @Autowired
    private QuestionService questionService;

    /**
     * 获取题目列表（分页）
     */
    @GetMapping("/questions")
    public Result getQuestionList(@RequestParam(defaultValue = "1") int page,
                                  @RequestParam(defaultValue = "10") int pageSize) {
        Map<String, Object> result = questionService.getQuestionList(page, pageSize);
        return Result.success(result);
    }

    /**
     * 搜索题目
     */
    @GetMapping("/questions/search")
    public Result searchQuestion(@RequestParam String keyword,
                                 @RequestParam(defaultValue = "1") int page,
                                 @RequestParam(defaultValue = "10") int pageSize) {
        Map<String, Object> result = questionService.searchQuestion(keyword, page, pageSize);
        return Result.success(result);
    }

    /**
     * 添加题目
     */
    @PostMapping("/questions")
    public Result addQuestion(@RequestBody Map<String, Object> questionData) {
        String questionText = (String) questionData.get("question");
        List<Map<String, Object>> answersMap = (List<Map<String, Object>>) questionData.get("answers");

        if (StringUtils.isBlank(questionText) || answersMap == null || answersMap.isEmpty()) {
            return Result.error("题目或选项不能为空");
        }

        // 转换answers
        List<Answer> answers = new java.util.ArrayList<>();
        for (Map<String, Object> ansMap : answersMap) {
            Answer answer = new Answer();
            answer.setText((String) ansMap.get("text"));
            answer.setCorrect((Boolean) ansMap.get("correct"));
            answers.add(answer);
        }

        boolean success = questionService.addQuestion(questionText, answers);
        if (success) {
            return Result.success("添加题目成功");
        } else {
            return Result.error("添加题目失败");
        }
    }

    /**
     * 更新题目
     */
    @PutMapping("/questions/{id}")
    public Result updateQuestion(@PathVariable Long id, @RequestBody Map<String, Object> questionData) {
        String questionText = (String) questionData.get("question");
        List<Map<String, Object>> answersMap = (List<Map<String, Object>>) questionData.get("answers");

        if (StringUtils.isBlank(questionText) || answersMap == null || answersMap.isEmpty()) {
            return Result.error("题目或选项不能为空");
        }

        // 转换answers
        List<Answer> answers = new java.util.ArrayList<>();
        for (Map<String, Object> ansMap : answersMap) {
            Answer answer = new Answer();
            answer.setText((String) ansMap.get("text"));
            answer.setCorrect((Boolean) ansMap.get("correct"));
            answers.add(answer);
        }

        boolean success = questionService.updateQuestion(id, questionText, answers);
        if (success) {
            return Result.success("更新题目成功");
        } else {
            return Result.error("更新题目失败");
        }
    }

    /**
     * 删除题目
     */
    @DeleteMapping("/questions/{id}")
    public Result deleteQuestion(@PathVariable Long id) {
        boolean success = questionService.deleteQuestion(id);
        if (success) {
            return Result.success("删除题目成功");
        } else {
            return Result.error("删除题目失败");
        }
    }
}
