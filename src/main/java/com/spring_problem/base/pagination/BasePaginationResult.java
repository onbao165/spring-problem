package com.spring_problem.base.pagination;

import lombok.Getter;

import java.util.List;

@Getter
public abstract class BasePaginationResult<T> {
    public List<T> items;
    public boolean hasNext;
    public boolean hasPrevious;
}
