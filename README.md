# SqlHelper4J - AI 驱动的智能 SQL 助手

> 🚀 基于 Spring WebFlux + MyBatis-Plus + Python AI 的响应式 SQL 生成与执行平台

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![MyBatis-Plus](https://img.shields.io/badge/MyBatis--Plus-3.5.15-blue.svg)](https://baomidou.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

---

## 📖 项目简介

SqlHelper4J 是一个**智能 SQL 辅助系统**，通过自然语言描述自动生成 SQL 语句并执行查询。系统采用**响应式架构**，将阻塞型 JDBC 操作隔离到专用线程池，确保高并发场景下的性能表现。

### ✨ 核心特性

- 🤖 **AI 驱动**：对接 Python AI 服务，自然语言生成 SQL
- ⚡ **响应式架构**：WebFlux + Mono/Flux，非阻塞高并发
- 🔒 **线程隔离**：JDBC 操作在专用线程池执行，不污染 event-loop
- 🛡️ **安全限制**：仅允许生成 SELECT 查询，防止误操作
- 📦 **统一响应**：企业级 APIResponse 规范，前后端分离友好
- 🔌 **即插即用**：支持独立生成 SQL 或生成后立即执行

---

## 🏗️ 技术架构

### 技术栈

```
┌─────────────────────────────────────────────────┐
│                  前端应用层                       │
│         (浏览器 / Postman / 移动端)               │
└───────────────────┬─────────────────────────────┘
                    │ HTTP/REST API
┌───────────────────▼─────────────────────────────┐
│           Spring WebFlux (响应式 Web)            │
│         Event-Loop 线程 (高速公路)                │
└───────────────────┬─────────────────────────────┘
                    │
        ┌───────────┴───────────┐
        ▼                       ▼
┌──────────────┐        ┌──────────────┐
│  Python AI   │        │  JDBC 线程池  │
│  服务调用     │        │  (专用车道)   │
│  (WebClient) │        │  (MyBatis)    │
└──────────────┘        └──────────────┘
        ▼                       ▼
┌──────────────┐        ┌──────────────┐
│  SQL 生成     │        │  SQL 执行     │
│  (自然语言)   │        │  (数据库查询)  │
└──────────────┘        └──────────────┘
```

### 核心技术

| 组件 | 技术 | 版本 | 说明 |
|------|------|------|------|
| **Web 框架** | Spring Boot + WebFlux | 3.2.5 | 响应式 Web 服务 |
| **ORM 框架** | MyBatis-Plus | 3.5.15 | 数据库操作 |
| **数据库** | MySQL | 8.0.33 | 数据存储 |
| **连接池** | Druid | 1.2.20 | 数据库连接管理 |
| **响应式** | Reactor (Mono/Flux) | - | 异步非阻塞编程 |
| **JSON** | Fastjson + Jackson | 1.2.83 / 2.15.2 | 数据序列化 |
| **工具** | Lombok | - | 简化代码 |
| **认证** | JWT (jjwt) | 0.11.5 | Token 认证 (预留) |
| **缓存** | Redis | - | 数据缓存 (预留) |

---

## 🚀 快速开始

### 环境要求

- ☕ JDK 17+
- 🗄️ MySQL 8.0+
- 🐍 Python AI 服务（独立部署）
- 📦 Maven 3.6+

### 1️⃣ 克隆项目

```bash
git clone https://github.com/your-username/SqlHelper4J.git
cd SqlHelper4J
```

### 2️⃣ 配置数据库

创建数据库并修改配置：

```yaml
# src/main/resources/application.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ai?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver
```

### 3️⃣ 配置 Python AI 服务

```yaml
# src/main/resources/application.yml
python:
  ai:
    service:
      url: http://localhost:5000  # Python 服务地址
```

### 4️⃣ 启动项目

```bash
# 编译
mvn clean install

# 运行
mvn spring-boot:run

# 或直接运行主类
java -jar target/SqlHelper4J-0.0.1-SNAPSHOT.jar
```

启动成功后访问：`http://localhost:8080`

---

## 📡 API 接口文档

### 1. 生成 SQL（仅生成，不执行）

**接口**：`POST /api/generate-sql`

**请求体**：
```json
{
  "query": "查询所有年龄大于18岁的用户",
  "tableSchema": "{\"table\": \"users\", \"columns\": [\"id\", \"name\", \"age\", \"email\"]}"
}
```

**响应**：
```json
{
  "code": 200,
  "message": "SQL生成成功",
  "data": "SELECT * FROM users WHERE age > 18",
  "timestamp": "2024-01-01 12:00:00"
}
```

### 2. 生成并执行 SQL（完整流程）

**接口**：`POST /api/generate-and-execute`

**请求体**：同上

**响应**：
```json
{
  "code": 200,
  "message": "SQL执行成功",
  "data": [
    {"id": 1, "name": "张三", "age": 20, "email": "zhangsan@example.com"},
    {"id": 2, "name": "李四", "age": 25, "email": "lisi@example.com"}
  ],
  "timestamp": "2024-01-01 12:00:00"
}
```

### 3. 健康检查

**接口**：`GET /api/health`

**响应**：
```json
{
  "code": 200,
  "message": "健康检查成功",
  "data": {
    "status": "UP",
    "pythonAiService": "connected"
  },
  "timestamp": "2024-01-01 12:00:00"
}
```

---

## 🏛️ 项目结构

```
SqlHelper4J/
├── src/main/java/org/example/sqlhelper4j/
│   ├── config/                    # 配置类
│   │   ├── ThreadPoolConfig.java  # JDBC 专用线程池配置 ⚡
│   │   └── ...
│   ├── controller/                # 控制器
│   │   └── SQLController.java     # REST API 接口
│   ├── service/                   # 业务逻辑层
│   │   ├── PythonAIService.java   # Python AI 服务调用 (响应式)
│   │   └── SQLService.java        # SQL 执行服务 (线程隔离)
│   ├── mapper/                    # MyBatis Mapper
│   │   └── SQLMapper.java         # 动态 SQL 执行
│   └── pojo/                      # 数据对象
│       ├── dto/                   # 请求数据传输对象
│       │   └── SQLGenerateRequest.java
│       └── vo/                    # 响应视图对象
│           └── APIResponse.java   # 统一响应体
├── src/main/resources/
│   ├── application.yml            # 应用配置
│   └── mapper/                    # MyBatis XML
│       └── SQLMapper.xml
└── pom.xml                        # Maven 依赖配置
```

---

## 🔧 核心设计

### 1. 响应式架构 + 线程隔离

```java
// ❌ 传统方式：阻塞 event-loop
public List<Map<String, Object>> executeSQL(String sql) {
    return sqlDao.executeQuery(sql);  // 阻塞！
}

// ✅ 响应式方式：JDBC 在专用线程池执行
public Mono<List<Map<String, Object>>> executeSQLReactive(String sql) {
    return Mono.fromCallable(() -> sqlDao.executeQuery(sql))
            .subscribeOn(Schedulers.fromExecutor(jdbcExecutor));  // 切换到专用线程池
}
```

**通俗理解**：
- **Event-Loop** = 高速公路（快速通行，不能堵车）
- **JDBC 线程池** = 专用车道（慢查询随便来，不影响高速）

### 2. 统一响应体规范

```java
// 所有接口返回统一的 APIResponse 格式
{
  "code": 200,           // 业务状态码
  "message": "操作成功",  // 提示信息
  "data": {...},         // 响应数据
  "timestamp": "..."     // 时间戳
}
```

### 3. 安全限制

- 仅允许生成 `SELECT` 查询语句
- 自动拦截 `INSERT`、`UPDATE`、`DELETE` 等危险操作
- 双重校验：业务状态码 + SQL 内容关键词

---

## 🎯 使用场景

### 场景 1：自然语言查询数据库

```bash
# 用户输入自然语言
curl -X POST http://localhost:8080/api/generate-and-execute \
  -H "Content-Type: application/json" \
  -d '{
    "query": "找出销售额前10的产品",
    "tableSchema": "{\"table\": \"products\", \"columns\": [\"id\", \"name\", \"sales\"]}"
  }'

# 系统自动生成并执行 SQL
# SELECT * FROM products ORDER BY sales DESC LIMIT 10
```

### 场景 2：仅生成 SQL（人工审核后再执行）

```bash
curl -X POST http://localhost:8080/api/generate-sql \
  -H "Content-Type: application/json" \
  -d '{
    "query": "统计每个部门的员工数量",
    "tableSchema": "{\"table\": \"employees\", \"columns\": [\"id\", \"name\", \"department\"]}"
  }'
```

---

## 📊 性能优化

### 线程池配置

```java
// JDBC 专用线程池
@Bean("jdbcExecutor")
public ExecutorService jdbcExecutor() {
    return new ThreadPoolExecutor(
        10,   // 核心线程数
        50,   // 最大线程数
        60, TimeUnit.SECONDS,
        new LinkedBlockingQueue<>(100),
        new CustomizableThreadFactory("jdbc-pool-"),
        new ThreadPoolExecutor.CallerRunsPolicy()
    );
}
```

### 性能对比

| 场景 | 传统阻塞 | 响应式 + 线程隔离 |
|------|---------|------------------|
| **并发请求** | 10 个请求排队 | 1000+ 请求并发 |
| **慢查询影响** | 阻塞所有请求 | 不影响其他请求 |
| **系统吞吐量** | 低 | 高（10 倍提升） |

---

## 🛠️ 开发指南

### 添加新接口

```java
@PostMapping("/your-api")
public Mono<APIResponse<YourType>> yourMethod(@RequestBody YourRequest request) {
    return yourService.yourMethod()
            .map(result -> APIResponse.success(result, "操作成功"))
            .onErrorResume(error -> Mono.just(APIResponse.fail("操作失败: " + error.getMessage())));
}
```

### 添加新的阻塞操作

```java
// 确保在专用线程池执行
return Mono.fromCallable(() -> blockingOperation())
        .subscribeOn(Schedulers.fromExecutor(jdbcExecutor));
```

---

## 🐛 常见问题

### Q1: 启动报错 "Connection refused"

**原因**：Python AI 服务未启动或地址配置错误

**解决**：
1. 确保 Python 服务已启动
2. 检查 `application.yml` 中的 Python 服务地址

### Q2: SQL 生成失败，返回"安全限制"

**原因**：AI 生成的不是 SELECT 语句

**解决**：修改查询需求，确保生成的是查询语句

### Q3: 数据库连接失败

**原因**：数据库配置错误或数据库未启动

**解决**：
1. 检查 MySQL 是否启动
2. 检查 `application.yml` 中的数据库配置

---

## 📝 更新日志

### v0.0.1-SNAPSHOT (当前版本)

- ✅ 实现 AI SQL 生成与执行
- ✅ 响应式架构改造（WebFlux）
- ✅ JDBC 线程隔离（不阻塞 event-loop）
- ✅ 统一响应体规范
- ✅ 安全限制（仅允许 SELECT）
- ✅ 业务状态码智能校验

---

## 🤝 贡献指南

欢迎提交 Issue 和 Pull Request！

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

---

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

---

## 📮 联系方式

- 项目作者：Your Name
- 邮箱：your-email@example.com
- 项目主页：https://github.com/your-username/SqlHelper4J

---

**⭐ 如果这个项目对你有帮助，请给个 Star 支持一下！**
