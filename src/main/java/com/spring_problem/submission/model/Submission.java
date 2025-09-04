package com.spring_problem.submission.model;

import com.spring_problem.base.model.entity.BaseAuditableEntity;
import com.spring_problem.submission.constant.SubmissionStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLRestriction;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "submissions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@SQLRestriction("is_deleted = false")
public class Submission extends BaseAuditableEntity<UUID> {
    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "order_id")
    private String orderId;

    @Column(name = "phone_number", nullable = false)
    private String phoneNumber;

    @Column(name = "address", nullable = false, columnDefinition = "TEXT")
    private String address;

    @Column(name = "registration_email", nullable = false)
    private String registrationEmail;

    @Column(name = "id_card_back_path", nullable = false)
    private String idCardBackPath;

    @Column(name = "id_card_front_path", nullable = false)
    private String idCardFrontPath;

    @Column(name = "portrait_photo_path", nullable = false)
    private String portraitPhotoPath;

    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private SubmissionStatus status;
}
