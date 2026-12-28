package com.dorm;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 宿舍管理系统启动类
 * <p>
 * Spring Boot 应用入口，启动时自动扫描 com.dorm 下的组件与 com.dorm.mapper 下的 Mapper 接口。
 */
@SpringBootApplication
@MapperScan("com.dorm.mapper")
public class DormApplication {
    /**
     * 启动 Spring 容器并打印启动提示
     */
    public static void main(String[] args) {
        SpringApplication.run(DormApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("  宿舍管理系统启动成功！");
        System.out.println("========================================\n");
    }
}

