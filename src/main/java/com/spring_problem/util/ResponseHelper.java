package com.spring_problem.util;

import com.spring_problem.base.model.ApiResponse;
import org.springframework.http.ResponseEntity;

/**
 * This class is used to generate responses for the API
 */
public class ResponseHelper {
    public static <T> ResponseEntity<ApiResponse<T>> httpResponse(ApiResponse<T> response) {
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
