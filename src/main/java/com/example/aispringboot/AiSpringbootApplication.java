package com.example.aispringboot;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
//Mapper 接口由MapperScan负责扫描。MyBatis 为这些接口生成代理对象，并交给 Spring 管理。
@MapperScan("com.example.aispringboot.mapper")
@SpringBootApplication
public class AiSpringbootApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiSpringbootApplication.class, args);
    }

}
