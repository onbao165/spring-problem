package com.spring_problem.submission.mapper;

import com.spring_problem.submission.constant.SubmissionStatus;
import com.spring_problem.submission.dto.request.CreateSubmissionRequest;
import com.spring_problem.submission.dto.request.UpdateSubmissionRequest;
import com.spring_problem.submission.dto.response.SubmissionResponse;
import com.spring_problem.submission.model.Submission;
import com.spring_problem.util.CoreHelper;

public class SubmissionMapper {
    public static SubmissionResponse toSubmissionResponse(Submission submission) {
        return SubmissionResponse.builder()
                .id(submission.getId())
                .fullName(submission.getFullName())
                .orderId(submission.getOrderId())
                .registrationEmail(submission.getRegistrationEmail())
                .phoneNumber(submission.getPhoneNumber())
                .address(submission.getAddress())
                .idCardBackPath(submission.getIdCardBackPath())
                .idCardFrontPath(submission.getIdCardFrontPath())
                .portraitPhotoPath(submission.getPortraitPhotoPath())
                .status(submission.getStatus())
                .build();
    }

    public static Submission toSubmission(CreateSubmissionRequest request) {
        return Submission.builder()
                .fullName(request.getFullName())
                .orderId(request.getOrderId())
                .registrationEmail(request.getRegistrationEmail())
                .phoneNumber(request.getPhoneNumber())
                .address(request.getAddress())
                // By default, new submissions are pending
                .status(SubmissionStatus.PENDING)
                .build();
        // File uploads must be handled in the service method
    }

    public static void applyUpdate(Submission submission, UpdateSubmissionRequest request) {
        String fullName = request.getFullName();
        String orderId = request.getOrderId();
        String registrationEmail = request.getRegistrationEmail();
        String phoneNumber = request.getPhoneNumber();
        String address = request.getAddress();

        if (!CoreHelper.isNullOrEmpty(fullName)) {
            submission.setFullName(fullName.trim());
        }
        if (!CoreHelper.isNullOrEmpty(orderId)) {
            submission.setOrderId(orderId.trim());
        }
        if (!CoreHelper.isNullOrEmpty(registrationEmail)) {
            submission.setRegistrationEmail(registrationEmail.trim());
        }
        if (!CoreHelper.isNullOrEmpty(phoneNumber)) {
            submission.setPhoneNumber(phoneNumber.trim());
        }
        if (!CoreHelper.isNullOrEmpty(address)) {
            submission.setAddress(address.trim());
        }
        // File uploads must be handled in the service method
    }
}
