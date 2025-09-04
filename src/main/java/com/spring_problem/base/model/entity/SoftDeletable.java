package com.spring_problem.base.model.entity;

import java.time.LocalDateTime;

public interface SoftDeletable {
    boolean isDeleted();

    void setDeleted(boolean deleted);

    LocalDateTime getDeletedAt();

    void setDeletedAt(LocalDateTime deletedAt);
}
