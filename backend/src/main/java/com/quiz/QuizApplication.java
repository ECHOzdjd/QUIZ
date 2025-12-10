package com.quiz;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Quiz系统主应用类
 */
@SpringBootApplication
@MapperScan("com.quiz.mapper")
public class QuizApplication {

    public static void main(String[] args) {
        SpringApplication.run(QuizApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("Quiz系统后端启动成功！");
        System.out.println("访问地址：http://localhost:8080");
        System.out.println("========================================\n");
    }
}
