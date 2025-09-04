package com.spring_problem.submission.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class CreateSubmissionRequest {
    @NotBlank
    private String fullName;

    private String orderId;

    @NotBlank
    private String phoneNumber;

    @NotBlank
    private String address;

    @NotBlank
    @Email
    private String registrationEmail;

    @NotNull
    private MultipartFile idCardBack;

    @NotNull
    private MultipartFile idCardFront;

    @NotNull
    private MultipartFile portraitPhoto;
}
