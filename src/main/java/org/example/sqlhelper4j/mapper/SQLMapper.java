package org.example.sqlhelper4j.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 动态SQL执行Mapper
 */
@Mapper
public interface SQLMapper {

    /**
     * 执行动态SQL查询（SELECT语句）
     * @param sql SQL语句
     * @return 查询结果列表
     */
    @SuppressWarnings("MybatisXInspection")
    @Select("${sql}")
    List<Map<String, Object>> executeQuery(@Param("sql") String sql);

}
