package com.carrepair.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("com.carrepair.mapper")
public class MybatisPlusConfig {
}
