package org.example.sqlhelper4j.controller;

import org.example.sqlhelper4j.pojo.vo.APIResponse;
import org.example.sqlhelper4j.pojo.dto.SQLGenerateRequest;
import org.example.sqlhelper4j.service.PythonAIService;
import org.example.sqlhelper4j.service.SQLService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class SQLController {

    private final PythonAIService pythonAIService;
    private final SQLService sqlService;

    public SQLController(PythonAIService pythonAIService, SQLService sqlService) {
        this.pythonAIService = pythonAIService;
        this.sqlService = sqlService;
    }

    /**
     * 生成SQL（仅生成，不执行）
     */
    @PostMapping("/generate-sql")
    public Mono<APIResponse<String>> generateSQL(@RequestBody SQLGenerateRequest request) {
        return pythonAIService.generateSQL(request.getQuery(), request.getTableSchema())
                .map(sql -> APIResponse.success(sql, "SQL生成成功"))
                .onErrorResume(error -> Mono.just(APIResponse.fail("SQL生成失败: " + error.getMessage())));
    }

    /**
     * 生成SQL并立即执行（完整流程）
     */
    @PostMapping("/generate-and-execute")
    public Mono<APIResponse<List<Map<String, Object>>>> generateAndExecuteSQL(@RequestBody SQLGenerateRequest request) {
        return pythonAIService.generateSQL(request.getQuery(), request.getTableSchema())
                // 回调触发
                .flatMap(sql -> {
                    // 检查SQL是否为空或包含错误信息
                    if (sql != null && !sql.isEmpty() && !sql.contains("生成失败") && !sql.contains("安全限制")) {
                        // 使用响应式方法执行SQL（在专用线程池中运行，不阻塞event-loop）
                        return sqlService.executeSQLReactive(sql)
                                .map(result -> APIResponse.success(result, "SQL执行成功"))
                                .onErrorResume(error -> Mono.just(APIResponse.fail("执行失败: " + error.getMessage())));
                    } else {
                        // 返回sql生成失败的响应
                        return Mono.just(APIResponse.<List<Map<String, Object>>>fail("SQL生成失败: " + sql));
                    }
                })
                // 返回sql生成失败的响应（外层异常处理）
                .onErrorResume(error -> Mono.just(APIResponse.fail("执行失败: " + error.getMessage())));
    }

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public Mono<APIResponse<Map<String, Object>>> healthCheck() {
        return pythonAIService.healthCheck()
                .map(healthResponse -> APIResponse.success(healthResponse, "健康检查成功"))
                .onErrorResume(error -> Mono.just(APIResponse.fail("健康检查失败: " + error.getMessage())));
    }

}
