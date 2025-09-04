package com.spring_problem.base.construct;

import com.spring_problem.base.model.ApiResponse;
import org.springframework.data.domain.Page;

public interface RestfulService<Q, C, U, R, K> {
    ApiResponse<Page<R>> getPaged(Q request);

    ApiResponse<R> get(K id);

    ApiResponse<R> create(C request);

    ApiResponse<R> update(K id, U request);

    ApiResponse<Void> delete(K id);
}
