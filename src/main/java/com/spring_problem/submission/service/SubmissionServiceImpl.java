package com.spring_problem.submission.service;

import com.spring_problem.base.model.ApiResponse;
import com.spring_problem.file_storage.service.FileStorageService;
import com.spring_problem.submission.constant.SubmissionPrefix;
import com.spring_problem.submission.dto.request.CreateSubmissionRequest;
import com.spring_problem.submission.dto.request.GetListSubmissionRequest;
import com.spring_problem.submission.dto.request.UpdateSubmissionRequest;
import com.spring_problem.submission.dto.request.UpdateSubmissionStatusRequest;
import com.spring_problem.submission.dto.response.SubmissionResponse;
import com.spring_problem.submission.mapper.SubmissionMapper;
import com.spring_problem.submission.model.Submission;
import com.spring_problem.submission.repo.SubmissionRepo;
import com.spring_problem.util.CoreHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.UUID;

@SuppressWarnings("DuplicatedCode")
@Service
@RequiredArgsConstructor
@Slf4j
public class SubmissionServiceImpl implements SubmissionService {
    private final SubmissionRepo submissionRepo;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<Page<SubmissionResponse>> getPaged(GetListSubmissionRequest request) {
        try {
            Pageable pageable = PageRequest.of(request.getPageNumber(), request.getPageSize(), Sort.by("createdAt").ascending());
            Page<Submission> page;

            page = submissionRepo.findAll(pageable);

            return ApiResponse.success(page.map(SubmissionMapper::toSubmissionResponse));
        } catch (Exception e) {
            log.error("Error querying submissions: {}", e.getMessage());
            return ApiResponse.internalError(e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<SubmissionResponse> get(UUID id) {
        try {
            Optional<Submission> optionalSubmission;
            optionalSubmission = submissionRepo.findById(id);
            if (optionalSubmission.isEmpty()) {
                return ApiResponse.badRequest("No submission found");
            }
            return ApiResponse.success(SubmissionMapper.toSubmissionResponse(optionalSubmission.get()));
        } catch (Exception e) {
            return ApiResponse.internalError(e.getMessage());
        }
    }

    @Override
    @Transactional
    public ApiResponse<SubmissionResponse> create(CreateSubmissionRequest request) {
        // Track uploaded files for rollback
        String uploadedIdCardBackPath = null;
        String uploadedIdCardFrontPath = null;
        String uploadedPortraitPhotoPath = null;

        try {
            Submission submission = SubmissionMapper.toSubmission(request);


            // Upload files
            // Path: {basePath}/{user_id}/{submission_id}_{normalized_full_name}/{prefix}{timestamp}.{file_extension}

            // ID card back
            String idCardBackFileExtension = CoreHelper.getFileExtension(request.getIdCardBack().getOriginalFilename());
            String idCardBackPath = generateFilePath("PLACE_HOLDER", submission.getPhoneNumber(), submission.getFullName(), SubmissionPrefix.ID_CARD_BACK, idCardBackFileExtension);
            uploadedIdCardBackPath = fileStorageService.storeFile(request.getIdCardBack(), idCardBackPath);
            submission.setIdCardBackPath(uploadedIdCardBackPath);

            // ID card front
            String idCardFrontFileExtension = CoreHelper.getFileExtension(request.getIdCardFront().getOriginalFilename());
            String idCardFrontPath = generateFilePath("PLACE_HOLDER", submission.getPhoneNumber(), submission.getFullName(), SubmissionPrefix.ID_CARD_FRONT, idCardFrontFileExtension);
            uploadedIdCardFrontPath = fileStorageService.storeFile(request.getIdCardFront(), idCardFrontPath);
            submission.setIdCardFrontPath(uploadedIdCardFrontPath);

            // Portrait photo
            String portraitPhotoFileExtension = CoreHelper.getFileExtension(request.getPortraitPhoto().getOriginalFilename());
            String portraitPhotoPath = generateFilePath("PLACE_HOLDER", submission.getPhoneNumber(), submission.getFullName(), SubmissionPrefix.PORTRAIT_PHOTO, portraitPhotoFileExtension);
            uploadedPortraitPhotoPath = fileStorageService.storeFile(request.getPortraitPhoto(), portraitPhotoPath);
            submission.setPortraitPhotoPath(uploadedPortraitPhotoPath);

            Submission savedSubmission = submissionRepo.save(submission);

            return ApiResponse.created(SubmissionMapper.toSubmissionResponse(savedSubmission));
        } catch (Exception e) {
            log.error("Error creating submission: ", e);

            // Rollback by removing the uploaded files
            if (uploadedIdCardBackPath != null) {
                try {
                    if (fileStorageService.fileExists(uploadedIdCardBackPath)) {
                        fileStorageService.deleteFile(uploadedIdCardBackPath);
                        log.info("Rolled back uploaded ID card back file: {}", uploadedIdCardBackPath);
                    }
                } catch (Exception deleteException) {
                    log.error("Failed to delete ID card back file during rollback: {}", uploadedIdCardBackPath, deleteException);
                }
            }

            if (uploadedIdCardFrontPath != null) {
                try {
                    if (fileStorageService.fileExists(uploadedIdCardFrontPath)) {
                        fileStorageService.deleteFile(uploadedIdCardFrontPath);
                        log.info("Rolled back uploaded ID card front file: {}", uploadedIdCardFrontPath);
                    }
                } catch (Exception deleteException) {
                    log.error("Failed to delete ID card front file during rollback: {}", uploadedIdCardFrontPath, deleteException);
                }
            }

            if (uploadedPortraitPhotoPath != null) {
                try {
                    if (fileStorageService.fileExists(uploadedPortraitPhotoPath)) {
                        fileStorageService.deleteFile(uploadedPortraitPhotoPath);
                        log.info("Rolled back uploaded portrait photo file: {}", uploadedPortraitPhotoPath);
                    }
                } catch (Exception deleteException) {
                    log.error("Failed to delete portrait photo file during rollback: {}", uploadedPortraitPhotoPath, deleteException);
                }
            }

            // The @Transactional annotation will automatically roll back the database transaction
            // so the submission entity will be removed from the database
            return ApiResponse.internalError(e.getMessage());
        }
    }

    @Override
    @Transactional
    public ApiResponse<SubmissionResponse> update(UUID id, UpdateSubmissionRequest request) {
        try {
            Optional<Submission> optionalSubmission;
            optionalSubmission = submissionRepo.findById(id);

            if (optionalSubmission.isEmpty()) {
                return ApiResponse.badRequest("No submission found");
            }
            Submission submission = optionalSubmission.get();

            // Update the text fields
            SubmissionMapper.applyUpdate(submission, request);

            // Upload files if provided
            // Use the same username as the one in the submission
            String username = "PLACE_HOLDER";
            // ID card back
            if (request.getIdCardBack() != null) {
                // Delete old file if exists
                if (fileStorageService.fileExists(submission.getIdCardBackPath())) {
                    fileStorageService.deleteFile(submission.getIdCardBackPath());
                }
                // Upload new file
                String idCardBackFileExtension = CoreHelper.getFileExtension(request.getIdCardBack().getOriginalFilename());
                String idCardBackPath = generateFilePath(username, submission.getPhoneNumber(), submission.getFullName(), SubmissionPrefix.ID_CARD_BACK, idCardBackFileExtension);
                submission.setIdCardBackPath(fileStorageService.storeFile(request.getIdCardBack(), idCardBackPath));
            }

            // ID card front
            if (request.getIdCardFront() != null) {
                // Delete old file if exists
                if (fileStorageService.fileExists(submission.getIdCardFrontPath())) {
                    fileStorageService.deleteFile(submission.getIdCardFrontPath());
                }
                // Upload new file
                String idCardFrontFileExtension = CoreHelper.getFileExtension(request.getIdCardFront().getOriginalFilename());
                String idCardFrontPath = generateFilePath(username, submission.getPhoneNumber(), submission.getFullName(), SubmissionPrefix.ID_CARD_FRONT, idCardFrontFileExtension);
                submission.setIdCardFrontPath(fileStorageService.storeFile(request.getIdCardFront(), idCardFrontPath));
            }

            // Portrait photo
            if (request.getPortraitPhoto() != null) {
                // Delete old file if exists
                if (fileStorageService.fileExists(submission.getPortraitPhotoPath())) {
                    fileStorageService.deleteFile(submission.getPortraitPhotoPath());
                }
                // Upload new file
                String portraitPhotoFileExtension = CoreHelper.getFileExtension(request.getPortraitPhoto().getOriginalFilename());
                String portraitPhotoPath = generateFilePath(username, submission.getPhoneNumber(), submission.getFullName(), SubmissionPrefix.PORTRAIT_PHOTO, portraitPhotoFileExtension);
                submission.setPortraitPhotoPath(fileStorageService.storeFile(request.getPortraitPhoto(), portraitPhotoPath));
            }

            Submission savedSubmission = submissionRepo.save(submission);
            return ApiResponse.success(SubmissionMapper.toSubmissionResponse(savedSubmission));
        } catch (Exception e) {
            log.error("Error updating submission: {}", e.getMessage());
            return ApiResponse.internalError(e.getMessage());
        }
    }

    @Override
    public ApiResponse<Void> delete(UUID id) {
        try {
            Optional<Submission> optionalSubmission;
            optionalSubmission = submissionRepo.findById(id);

            if (optionalSubmission.isEmpty()) {
                return ApiResponse.badRequest("No submission found");
            }
            Submission submission = optionalSubmission.get();

            // Delete files
            if (fileStorageService.fileExists(submission.getIdCardBackPath())) {
                fileStorageService.deleteFile(submission.getIdCardBackPath());
            }
            if (fileStorageService.fileExists(submission.getIdCardFrontPath())) {
                fileStorageService.deleteFile(submission.getIdCardFrontPath());
            }
            if (fileStorageService.fileExists(submission.getPortraitPhotoPath())) {
                fileStorageService.deleteFile(submission.getPortraitPhotoPath());
            }

            // Soft delete
            submission.setDeleted(true);
            submission.setDeletedAt(LocalDateTime.now());
            submissionRepo.save(submission);
            return ApiResponse.noContent();
        } catch (Exception e) {
            log.error("Error deleting submission: {}", e.getMessage());
            return ApiResponse.internalError(e.getMessage());
        }
    }

    @Override
    public ApiResponse<Resource> getFile(UUID id, String type) {
        try {
            Optional<Submission> optionalSubmission;
            optionalSubmission = submissionRepo.findById(id);

            if (optionalSubmission.isEmpty()) {
                return ApiResponse.badRequest("No file found");
            }

            String filePath = getFilePathByType(optionalSubmission.get(), type);
            if (filePath == null) {
                return ApiResponse.badRequest("Invalid file type");
            }
            Resource resource = fileStorageService.loadFileAsResource(filePath);
            return ApiResponse.success(resource);
        } catch (Exception e) {
            log.error("Error retrieving file: {}", e.getMessage());
            return ApiResponse.internalError(e.getMessage());
        }
    }

    @Override
    public ApiResponse<Resource> getFile(String filePath) {
        try {
            Resource resource = fileStorageService.loadFileAsResource(filePath);
            return ApiResponse.success(resource);
        } catch (Exception e) {
            log.error("Error retrieving file with explicit path: {}", e.getMessage());
            return ApiResponse.internalError(e.getMessage());
        }
    }

    @Override
    @Transactional
    public ApiResponse<SubmissionResponse> updateStatus(UUID id, UpdateSubmissionStatusRequest request) {
        try {
            Optional<Submission> optionalSubmission = submissionRepo.findById(id);
            if (optionalSubmission.isEmpty()) {
                return ApiResponse.badRequest("No submission found");
            }
            Submission submission = optionalSubmission.get();
            // Update status
            submission.setStatus(request.getStatus());
            Submission savedSubmission = submissionRepo.save(submission);
            return ApiResponse.success(SubmissionMapper.toSubmissionResponse(savedSubmission));
        } catch (Exception e) {
            return ApiResponse.internalError(e.getMessage());
        }
    }

    private String getFilePathByType(Submission submission, String fileType) {
        return switch (fileType.toLowerCase()) {
            case "id-card-front" -> submission.getIdCardFrontPath();
            case "id-card-back" -> submission.getIdCardBackPath();
            case "portrait-photo" -> submission.getPortraitPhotoPath();
            default -> null;
        };
    }

    // Normalize Vietnamese name
    private String normalizeName(String fullName) {
        // Remove diacritics
        String normalized = Normalizer.normalize(fullName.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");

        // Replace spaces with underscores and remove special characters
        return normalized
                .replaceAll("\\s+", "_")           // Replace spaces with underscores
                .replaceAll("[^a-zA-Z0-9_-]", "")  // Remove special characters
                .toLowerCase();                                     // Convert to lowercase
    }

    // [19-08-2025] As orderId nullable now, we take phoneNumber for consistent path
    private String generateFilePath(String username, String phoneNumber, String fullName, String prefix, String fileExtension) {
        String baseFolder = normalizeName(username) + "/" + phoneNumber + "_" + normalizeName(fullName) + "/";
        // Timestamp format: yyyyMMddHHmmss
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String fileName = prefix + timestamp; // the prefix already contains the underscore
        // File format: {username}/{normalized_full_name}_{phoneNumber}/{prefix}{timestamp}.{file_extension}
        return baseFolder + fileName + "." + fileExtension;

    }
}
