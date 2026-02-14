package com.ityang.hdcode;


import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@MapperScan("com.ityang.hdcode.dao.mapper")
@EnableScheduling
@EnableTransactionManagement
public class CampusEmotionalApplication {
    public static void main(String[] args) {
        SpringApplication.run(CampusEmotionalApplication.class, args);
    }
}
