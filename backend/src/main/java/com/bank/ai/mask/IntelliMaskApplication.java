package com.bank.ai.mask;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.bank.ai.mask.mapper")
public class IntelliMaskApplication {

    public static void main(String[] args) {
        SpringApplication.run(IntelliMaskApplication.class, args);
    }
}
