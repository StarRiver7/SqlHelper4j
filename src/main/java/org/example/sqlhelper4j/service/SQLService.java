package org.example.sqlhelper4j.service;

import org.example.sqlhelper4j.mapper.SQLMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;

@Service
public class SQLService {

    private final SQLMapper sqlDao;
    private final ExecutorService jdbcExecutor;

    public SQLService(SQLMapper sqlDao, @Qualifier("jdbcExecutor") ExecutorService jdbcExecutor) {
        this.sqlDao = sqlDao;
        this.jdbcExecutor = jdbcExecutor;
    }

    /**
     * 执行SQL查询（响应式包装）
     * 将阻塞型JDBC操作隔离到专用线程池，避免污染event-loop
     * 
     * @param sql SQL语句
     * @return Mono<List < Map < String, Object>>> 响应式查询结果
     */
    public Mono<List<Map<String, Object>>> executeSQLReactive(String sql) {
        return Mono.fromCallable(() -> sqlDao.executeQuery(sql))  // 包装为Mono
                .subscribeOn(Schedulers.fromExecutor(jdbcExecutor));  // 切换到JDBC专用线程池
    }

    /**
     * 直接执行SQL查询语句（保留原有阻塞方法，向下兼容）
     * @param sql SQL语句
     * @return 查询结果列表
     */
    public List<Map<String, Object>> executeSQL(String sql) {
        return sqlDao.executeQuery(sql);
    }

}
