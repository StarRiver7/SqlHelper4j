package org.example.sqlhelper4j.service;

import org.example.sqlhelper4j.pojo.dto.SQLGenerateRequest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

@Service
public class PythonAIService {

    // 构造器注入
    private final WebClient webClient;

    public PythonAIService(WebClient webClient) {
        this.webClient = webClient;
    }

    /**
     * 生成sql语句
     * @param query 查询语句
     * @param tableSchema 表结构
     */
    public Mono<String> generateSQL(String query, String tableSchema) {
        // 封装请求参数
        SQLGenerateRequest request = new SQLGenerateRequest();
        request.setQuery(query);
        request.setTableSchema(tableSchema);

        // 发送POST请求并获取响应
        return webClient.post()
                .uri("/api/generate-sql")
                .bodyValue(request)
                // 发起请求并获取响应
                .retrieve()
                // 将响应体转换为Map
                .bodyToMono(Map.class)
                // 直接提取并返回sql字符串
                .map(response -> {
                    // 检查业务状态码（Python可能返回HTTP 200 + 业务500）
                    if (response.containsKey("code")) {
                        Object code = response.get("code");
                        // 如果业务状态码不是200，说明生成失败，抛出异常
                        if (code != null && !Integer.valueOf(200).equals(code)) {
                            String errorMessage = response.getOrDefault("message", "SQL生成失败").toString();
                            throw new RuntimeException(errorMessage);
                        }
                    }
                    
                    // 提取SQL数据
                    if (response.containsKey("data")) {
                        Object data = response.get("data");
                        if (data instanceof Map) {
                            // data是Map，提取sql字段
                            Map<?, ?> dataMap = (Map<?, ?>) data;
                            String sql = (String) dataMap.get("sql");
                            
                            // 检查SQL内容是否包含错误信息（双重保险）
                            if (sql != null && (sql.contains("生成失败") || sql.contains("安全限制"))) {
                                throw new RuntimeException(sql);
                            }
                            
                            return sql != null ? sql : "";
                        }
                        // data直接是字符串
                        return data.toString();
                    }
                    return "";
                });
    }

    /**
     * 健康检查
     * @return 健康检查结果
     */
    public Mono<Map<String, Object>> healthCheck() {
        return webClient.get()
                .uri("/api/health")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<>() {
                });
    }
}
