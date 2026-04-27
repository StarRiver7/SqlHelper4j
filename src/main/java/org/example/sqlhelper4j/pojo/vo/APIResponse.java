package org.example.sqlhelper4j.pojo.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 统一API响应封装类（企业级标准）
 * 
 * @param <T> 响应数据类型
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class APIResponse<T> implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 业务状态码（200成功，其他为错误）
     */
    private Integer code;

    /**
     * 响应消息（成功/失败原因）
     */
    private String message;

    /**
     * 响应数据（成功时返回）
     */
    private T data;

    /**
     * 时间戳（请求处理完成时间）
     */
    private String timestamp;

    /**
     * 请求追踪ID（用于日志追踪和问题排查）
     */
    private String traceId;

    /**
     * 私有构造函数，强制使用静态工厂方法
     */
    private APIResponse() {
        this.timestamp = LocalDateTime.now().format(FORMATTER);
    }

    /**
     * 成功响应（无数据）
     */
    public static <T> APIResponse<T> success() {
        return success(null);
    }

    /**
     * 成功响应（带数据）
     */
    public static <T> APIResponse<T> success(T data) {
        APIResponse<T> response = new APIResponse<>();
        response.setCode(200);
        response.setMessage("success");
        response.setData(data);
        return response;
    }

    /**
     * 成功响应（带数据和自定义消息）
     */
    public static <T> APIResponse<T> success(T data, String message) {
        APIResponse<T> response = new APIResponse<>();
        response.setCode(200);
        response.setMessage(message);
        response.setData(data);
        return response;
    }

    /**
     * 失败响应（默认错误码和消息）
     */
    public static <T> APIResponse<T> fail() {
        return fail(500, "fail");
    }

    /**
     * 失败响应（自定义消息）
     */
    public static <T> APIResponse<T> fail(String message) {
        return fail(500, message);
    }

    /**
     * 失败响应（自定义状态码和消息）
     */
    public static <T> APIResponse<T> fail(Integer code, String message) {
        APIResponse<T> response = new APIResponse<>();
        response.setCode(code);
        response.setMessage(message);
        return response;
    }

    /**
     * 参数校验失败响应（400）
     */
    public static <T> APIResponse<T> badRequest(String message) {
        return fail(400, message);
    }

    /**
     * 未授权响应（401）
     */
    public static <T> APIResponse<T> unauthorized(String message) {
        return fail(401, message);
    }

    /**
     * 禁止访问响应（403）
     */
    public static <T> APIResponse<T> forbidden(String message) {
        return fail(403, message);
    }

    /**
     * 资源不存在响应（404）
     */
    public static <T> APIResponse<T> notFound(String message) {
        return fail(404, message);
    }

    /**
     * 业务异常响应（500）
     */
    public static <T> APIResponse<T> error(String message) {
        return fail(500, message);
    }

    /**
     * 设置追踪ID（用于全链路追踪）
     */
    public APIResponse<T> traceId(String traceId) {
        this.traceId = traceId;
        return this;
    }

    /**
     * 判断是否成功
     */
    public boolean isSuccess() {
        return this.code != null && this.code == 200;
    }

    /**
     * 判断是否失败
     */
    public boolean isFail() {
        return !isSuccess();
    }
}
