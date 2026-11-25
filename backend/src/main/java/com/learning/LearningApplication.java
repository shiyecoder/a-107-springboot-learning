package com.learning;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 学习系统启动类
 */
@SpringBootApplication
@MapperScan("com.learning.mapper")
public class LearningApplication {

    public static void main(String[] args) {
        SpringApplication.run(LearningApplication.class, args);
        System.out.println("==================================================");
        System.out.println("       学习系统启动成功！");
        System.out.println("       访问地址: http://localhost:8080/api");
        System.out.println("       API文档: http://localhost:8080/api/doc.html");
        System.out.println("==================================================");
    }
}








