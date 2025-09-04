package com.spring_problem.submission.controller;

import com.spring_problem.base.model.ApiResponse;
import com.spring_problem.submission.dto.request.CreateSubmissionRequest;
import com.spring_problem.submission.dto.request.GetListSubmissionRequest;
import com.spring_problem.submission.dto.request.UpdateSubmissionRequest;
import com.spring_problem.submission.dto.request.UpdateSubmissionStatusRequest;
import com.spring_problem.submission.dto.response.SubmissionResponse;
import com.spring_problem.submission.service.SubmissionService;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.UUID;

import static com.spring_problem.util.ResponseHelper.httpResponse;

@RestController
@RequestMapping("/api/v1/submissions")
@RequiredArgsConstructor
@Slf4j
public class SubmissionController {
    private final SubmissionService submissionService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<SubmissionResponse>>> getList(
            @Valid @ModelAttribute GetListSubmissionRequest request) {
        ApiResponse<Page<SubmissionResponse>> response = submissionService.getPaged(request);
        return httpResponse(response);
    }

    @GetMapping("{id}")
    public ResponseEntity<ApiResponse<SubmissionResponse>> getById(
            @PathVariable UUID id) {

        ApiResponse<SubmissionResponse> response = submissionService.get(id);
        return httpResponse(response);
    }

    @GetMapping("{id}/files/{type}")
    public ResponseEntity<?> downloadSubmissionFile(
            @PathVariable UUID id, @PathVariable String type,
            HttpServletRequest request) {

        ApiResponse<Resource> response = submissionService.getFile(id, type);
        if (!response.isSuccess()) {
            return httpResponse(response);
        }
        HttpHeaders headers = getHeaders(request, response.getData());
        return ResponseEntity.ok().headers(headers).body(response.getData());
    }

    @GetMapping("files/**")
    public ResponseEntity<?> downloadSubmissionFile(
            HttpServletRequest request) {


        // Extract the full file path from the request URI
        String requestURI = request.getRequestURI();
        String filePath = requestURI.substring(requestURI.indexOf("/files/") + 7); // Remove "/files/" prefix

        ApiResponse<Resource> response = submissionService.getFile(filePath);
        if (!response.isSuccess()) {
            return httpResponse(response);
        }
        HttpHeaders headers = getHeaders(request, response.getData());
        return ResponseEntity.ok().headers(headers).body(response.getData());
    }

    @PostMapping
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(
                    mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                    schema = @Schema(implementation = CreateSubmissionRequest.class)
            )
    )
    public ResponseEntity<ApiResponse<SubmissionResponse>> create(
            @Valid @ModelAttribute CreateSubmissionRequest request) {

        ApiResponse<SubmissionResponse> response = submissionService.create(request);
        return httpResponse(response);
    }

    @PatchMapping("{id}")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(
                    mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                    schema = @Schema(implementation = UpdateSubmissionRequest.class)
            )
    )
    public ResponseEntity<ApiResponse<SubmissionResponse>> update(
            @PathVariable UUID id,
            @Valid @ModelAttribute UpdateSubmissionRequest request,
            Authentication authentication) {

        ApiResponse<SubmissionResponse> response = submissionService.update(id, request);
        return httpResponse(response);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID id) {

        ApiResponse<Void> response = submissionService.delete(id);
        return httpResponse(response);
    }

    @PatchMapping("{id}/status")
    public ResponseEntity<ApiResponse<SubmissionResponse>> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateSubmissionStatusRequest request) {
        ApiResponse<SubmissionResponse> response = submissionService.updateStatus(id, request);
        return httpResponse(response);
    }

    private String determineContentType(HttpServletRequest request, Resource resource) {
        String contentType = null;
        try {
            contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
        } catch (IOException ex) {
            log.info("Could not determine file type for {}", resource.getFilename());
        }

        // Fallback to default content type if type could not be determined
        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        return contentType;
    }

    private HttpHeaders getHeaders(HttpServletRequest request, Resource resource) {
        String contentType = determineContentType(request, resource);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(contentType));
        headers.setContentDispositionFormData("inline", resource.getFilename());
        headers.setCacheControl("no-cache, no-store, must-revalidate");
        headers.setPragma("no-cache");
        headers.setExpires(0);
        return headers;
    }
}
