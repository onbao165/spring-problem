package com.spring_problem.submission.dto.request;

import jakarta.validation.constraints.Email;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class UpdateSubmissionRequest {
    private String fullName;

    private String orderId;

    private String phoneNumber;

    private String address;

    @Email
    private String registrationEmail;

    private MultipartFile idCardBack;

    private MultipartFile idCardFront;

    private MultipartFile portraitPhoto;
}
