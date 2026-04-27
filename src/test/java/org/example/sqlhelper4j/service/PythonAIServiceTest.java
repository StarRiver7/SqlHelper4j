package org.example.sqlhelper4j.service;

import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

public class PythonAIServiceTest {

    @Test
    public void testGenerateSQL() {
        // 创建WebClient实例
        WebClient webClient = WebClient.builder()
                .baseUrl("http://localhost:8000")
                .build();

        // 创建PythonAIService实例
        PythonAIService pythonAIService = new PythonAIService(webClient);

        // 测试SQL生成
        String query = "查询所有年龄大于25岁的用户";
        String tableSchema = "users(id, name, age, email)";

        System.out.println("测试SQL生成...");
        System.out.println("查询: " + query);
        System.out.println("表结构: " + tableSchema);

        var response = pythonAIService.generateSQL(query, tableSchema).blockOptional().orElse(null);

        if (response != null) {
            System.out.println("生成成功: " + response.isSuccess());
            System.out.println("生成的SQL: " + response.getSql());
        } else {
            System.out.println("生成失败: 响应为null");
        }
    }

    @Test
    public void testHealthCheck() {
        // 创建WebClient实例
        WebClient webClient = WebClient.builder()
                .baseUrl("http://localhost:8000")
                .build();

        // 创建PythonAIService实例
        PythonAIService pythonAIService = new PythonAIService(webClient);

        // 测试健康检查
        System.out.println("测试健康检查...");
        var response = pythonAIService.healthCheck().block();

        if (response != null) {
            System.out.println("健康检查成功: " + response.get("code"));
            System.out.println("消息: " + response.get("message"));
        } else {
            System.out.println("健康检查失败: 响应为null");
        }
    }
}
