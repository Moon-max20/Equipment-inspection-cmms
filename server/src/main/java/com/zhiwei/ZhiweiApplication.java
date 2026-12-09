package com.zhiwei;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan("com.zhiwei.mapper")
public class ZhiweiApplication {
    public static void main(String[] args) {
        SpringApplication.run(ZhiweiApplication.class, args);
    }
}
