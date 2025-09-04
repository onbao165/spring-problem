package com.spring_problem.submission.dto.request;

import com.spring_problem.submission.constant.SubmissionStatus;
import lombok.Data;

@Data
public class UpdateSubmissionStatusRequest {
    private SubmissionStatus status;
}
