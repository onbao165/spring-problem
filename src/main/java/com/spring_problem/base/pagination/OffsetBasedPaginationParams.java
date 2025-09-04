package com.spring_problem.base.pagination;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

// @Data combines @Getter, @Setter, @ToString, @EqualsAndHashCode and @RequiredArgsConstructor
@Data
public class OffsetBasedPaginationParams {

    // We are using JPA Pagination which is 0-based
    @Min(0)
    @Max(10000) // Set a reasonable boundary
    private int pageNumber = 0;

    @Min(5)
    @Max(50)
    private int pageSize = 5;
}
