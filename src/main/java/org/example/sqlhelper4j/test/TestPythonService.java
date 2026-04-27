package org.example.sqlhelper4j.test;

import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

public class TestPythonService {

    public static void main(String[] args) {
        // 创建WebClient实例
        WebClient webClient = WebClient.builder()
                .baseUrl("http://localhost:8000")
                .build();

        // 测试健康检查
        System.out.println("测试健康检查...");
        Mono<Map> healthResponse = webClient.get()
                .uri("/api/health")
                .retrieve()
                .bodyToMono(Map.class);

        healthResponse.blockOptional().ifPresent(response -> {
            System.out.println("健康检查响应: " + response);
        });

        // 测试SQL生成
        System.out.println("\n测试SQL生成...");
        Map<String, String> requestBody = Map.of(
                "query", "查询所有年龄大于25岁的用户",
                "tableSchema", "users(id, name, age)"
        );

        Mono<Map> sqlResponse = webClient.post()
                .uri("/api/generate-sql")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map.class);

        sqlResponse.blockOptional().ifPresent(response -> {
            System.out.println("SQL生成响应: " + response);
            if (response.containsKey("data")) {
                Map<?, ?> data = (Map<?, ?>) response.get("data");
                if (data.containsKey("sql")) {
                    System.out.println("生成的SQL: " + data.get("sql"));
                }
            }
        });
    }
}
