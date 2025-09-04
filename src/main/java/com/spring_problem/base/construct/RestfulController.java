package com.spring_problem.base.construct;

import com.spring_problem.base.model.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

public abstract class RestfulController<Q, K, C, U> {
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public abstract ApiResponse<?> getList(@RequestParam Q q);

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public abstract ApiResponse<?> getById(@PathVariable K id);

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public abstract ApiResponse<?> create(@Validated @RequestBody C createRequest);

    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public abstract ApiResponse<?> update(@PathVariable K id, @Validated @RequestBody U updateRequest);

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public abstract ApiResponse<?> delete(@PathVariable K id);
}
