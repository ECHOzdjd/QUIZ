package com.quiz.service;

import com.alibaba.fastjson.JSON;
import com.quiz.entity.Answer;
import com.quiz.entity.Question;
import com.quiz.mapper.QuestionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 题目Service
 */
@Service
public class QuestionService {

    @Autowired
    private QuestionMapper questionMapper;

    /**
     * 获取所有题目（用于用户端做测试）
     */
    public List<Question> getAllQuestions() {
        List<Question> questions = questionMapper.findAll();
        // 将JSON字符串转换为Answer对象列表
        questions.forEach(this::parseAnswers);
        return questions;
    }

    /**
     * 获取题目列表（分页，用于管理端）
     */
    public Map<String, Object> getQuestionList(int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<Question> list = questionMapper.findByPage(offset, pageSize);
        int total = questionMapper.count();

        // 将JSON字符串转换为Answer对象列表
        list.forEach(this::parseAnswers);

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        
        return result;
    }

    /**
     * 搜索题目
     */
    public Map<String, Object> searchQuestion(String keyword, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<Question> list = questionMapper.searchByKeyword(keyword, offset, pageSize);
        int total = questionMapper.countByKeyword(keyword);

        // 将JSON字符串转换为Answer对象列表
        list.forEach(this::parseAnswers);

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        
        return result;
    }

    /**
     * 添加题目
     */
    public boolean addQuestion(String questionText, List<Answer> answers) {
        Question question = new Question();
        question.setQuestion(questionText);
        question.setAnswersJson(JSON.toJSONString(answers));
        
        return questionMapper.insert(question) > 0;
    }

    /**
     * 更新题目
     */
    public boolean updateQuestion(Long id, String questionText, List<Answer> answers) {
        Question question = new Question();
        question.setId(id);
        question.setQuestion(questionText);
        question.setAnswersJson(JSON.toJSONString(answers));
        
        return questionMapper.update(question) > 0;
    }

    /**
     * 删除题目
     */
    public boolean deleteQuestion(Long id) {
        return questionMapper.deleteById(id) > 0;
    }

    /**
     * 将JSON字符串解析为Answer对象列表
     */
    private void parseAnswers(Question question) {
        if (question.getAnswersJson() != null) {
            List<Answer> answers = JSON.parseArray(question.getAnswersJson(), Answer.class);
            question.setAnswers(answers);
        }
    }
}
