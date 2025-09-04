package com.spring_problem.base.model;

import com.spring_problem.base.constant.StatusCode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ApiResponse<T> {
    private int statusCode;
    // The "is" prefix is removed during JSON serialization because Jackson follows JavaBean naming conventions,
    // which treat isSuccess() as the getter for a property named success.
    private boolean isSuccess;
    private String message;
    private T data;

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(StatusCode.OK, true, "Success", data);
    }

    public static <T> ApiResponse<T> created(T data) {
        return new ApiResponse<>(StatusCode.CREATED, true, "Created", data);
    }

    public static <Void> ApiResponse<Void> noContent() {
        return new ApiResponse<>(StatusCode.NO_CONTENT, true, "No content", null);
    }

    public static <T> ApiResponse<T> badRequest(String message) {
        return new ApiResponse<>(StatusCode.BAD_REQUEST, false, message, null);
    }

    public static <T> ApiResponse<T> internalError(String message) {
        return new ApiResponse<>(StatusCode.INTERNAL_SERVER_ERROR, false, message, null);
    }

    public static <T> ApiResponse<T> forbidden(String message) {
        return new ApiResponse<>(StatusCode.FORBIDDEN, false, message, null);
    }

    public static <T> ApiResponse<T> unauthorized(String message) {
        return new ApiResponse<>(StatusCode.UNAUTHORIZED, false, message, null);
    }
}
