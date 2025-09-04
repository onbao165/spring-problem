package com.spring_problem.submission.dto.response;

import com.spring_problem.submission.constant.SubmissionStatus;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class SubmissionResponse {
    private UUID id;
    private String fullName;
    private String orderId;
    private String registrationEmail;
    private String phoneNumber;
    private String address;
    private String idCardBackPath;
    private String idCardFrontPath;
    private String portraitPhotoPath;
    private SubmissionStatus status;
}
