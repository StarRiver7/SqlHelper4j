package org.example.sqlhelper4j.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SQLGenerateRequest {
    // 查询语句
    private String query;

    // 表结构
    private String tableSchema;
}
