package org.example.sqlhelper4j.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 线程池配置
 * 用于隔离阻塞型操作（如JDBC），避免污染WebFlux的event-loop线程
 */
@Configuration
public class ThreadPoolConfig {

    /**
     * JDBC专用线程池
     * 
     * 配置说明：
     * - 核心线程数：10（根据CPU核数和数据库连接池调整）
     * - 最大线程数：50（防止无限创建线程）
     * - 队列容量：100（缓冲排队任务）
     * - 线程空闲时间：60秒
     * 
     * 比喻：就像银行的VIP窗口，专门处理数据库业务，
     * 不让这些耗时的操作堵住高速公路（event-loop）的通行
     */
    @Bean("jdbcExecutor")
    public ExecutorService jdbcExecutor() {
        return new ThreadPoolExecutor(
                10,                // 核心线程数
                50,                          // 最大线程数
                60L,                         // 空闲线程存活时间
                TimeUnit.SECONDS,            // 时间单位
                new LinkedBlockingQueue<>(100),  // 任务队列
                new CustomizableThreadFactory("jdbc-pool-"),  // 线程名前缀
                new ThreadPoolExecutor.CallerRunsPolicy()  // 拒绝策略：调用者运行
        );
    }
}
