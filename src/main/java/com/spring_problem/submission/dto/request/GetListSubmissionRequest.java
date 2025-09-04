package com.spring_problem.submission.dto.request;

import com.spring_problem.base.pagination.OffsetBasedPaginationParams;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class GetListSubmissionRequest extends OffsetBasedPaginationParams {
}
