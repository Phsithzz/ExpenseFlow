package com.expenseflow.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

/** Every endpoint answers in this shape; "errors" lists invalid fields and only appears on a 400. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(boolean success, String message, T data, Map<String, String> errors) {

    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, message, data, null);
    }

    public static <T> ApiResponse<T> fail(String message) {
        return new ApiResponse<>(false, message, null, null);
    }

    public static <T> ApiResponse<T> invalid(Map<String, String> errors) {
        return new ApiResponse<>(false, "Some fields are invalid", null, errors);
    }
}
