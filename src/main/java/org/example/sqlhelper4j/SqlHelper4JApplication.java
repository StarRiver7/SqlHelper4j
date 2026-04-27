package org.example.sqlhelper4j;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("org.example.sqlhelper4j.mapper")
public class SqlHelper4JApplication {

    public static void main(String[] args) {
        SpringApplication.run(SqlHelper4JApplication.class, args);
    }

}
