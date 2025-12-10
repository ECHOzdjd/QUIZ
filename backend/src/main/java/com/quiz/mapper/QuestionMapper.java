package com.quiz.mapper;

import com.quiz.entity.Question;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 题目Mapper接口
 */
@Mapper
public interface QuestionMapper {

    /**
     * 插入题目
     */
    @Insert("INSERT INTO question(question, answers_json, create_time, update_time) " +
            "VALUES(#{question}, #{answersJson}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Question question);

    /**
     * 根据ID查询题目
     */
    @Select("SELECT * FROM question WHERE id = #{id}")
    Question findById(Long id);

    /**
     * 查询所有题目
     */
    @Select("SELECT * FROM question ORDER BY create_time DESC")
    List<Question> findAll();

    /**
     * 分页查询题目列表
     */
    @Select("SELECT * FROM question ORDER BY create_time DESC LIMIT #{offset}, #{pageSize}")
    List<Question> findByPage(@Param("offset") int offset, @Param("pageSize") int pageSize);

    /**
     * 查询题目总数
     */
    @Select("SELECT COUNT(*) FROM question")
    int count();

    /**
     * 根据关键词搜索题目
     */
    @Select("SELECT * FROM question WHERE question LIKE CONCAT('%', #{keyword}, '%') " +
            "ORDER BY create_time DESC LIMIT #{offset}, #{pageSize}")
    List<Question> searchByKeyword(@Param("keyword") String keyword, @Param("offset") int offset, @Param("pageSize") int pageSize);

    /**
     * 根据关键词搜索题目总数
     */
    @Select("SELECT COUNT(*) FROM question WHERE question LIKE CONCAT('%', #{keyword}, '%')")
    int countByKeyword(String keyword);

    /**
     * 更新题目
     */
    @Update("UPDATE question SET question = #{question}, answers_json = #{answersJson}, update_time = NOW() WHERE id = #{id}")
    int update(Question question);

    /**
     * 删除题目
     */
    @Delete("DELETE FROM question WHERE id = #{id}")
    int deleteById(Long id);
}
