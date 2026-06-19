package com.example.im;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.im.mapper")
public class CampusImServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusImServerApplication.class, args);
    }
}
