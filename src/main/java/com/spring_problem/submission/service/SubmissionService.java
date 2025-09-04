package com.spring_problem.submission.service;

import com.spring_problem.base.model.ApiResponse;
import com.spring_problem.submission.dto.request.CreateSubmissionRequest;
import com.spring_problem.submission.dto.request.GetListSubmissionRequest;
import com.spring_problem.submission.dto.request.UpdateSubmissionRequest;
import com.spring_problem.submission.dto.request.UpdateSubmissionStatusRequest;
import com.spring_problem.submission.dto.response.SubmissionResponse;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface SubmissionService {
    ApiResponse<Page<SubmissionResponse>> getPaged(GetListSubmissionRequest request);

    ApiResponse<SubmissionResponse> get(UUID id);

    ApiResponse<SubmissionResponse> create(CreateSubmissionRequest request);

    ApiResponse<SubmissionResponse> update(UUID id, UpdateSubmissionRequest request);

    ApiResponse<Void> delete(UUID id);

    ApiResponse<Resource> getFile(UUID id, String type);

    ApiResponse<Resource> getFile(String filePath);

    ApiResponse<SubmissionResponse> updateStatus(UUID id, UpdateSubmissionStatusRequest request);
}
