CREATE TABLE `spring-problem`.submissions
(
    id                  BINARY(16)   NOT NULL,
    created_at          datetime     NOT NULL,
    updated_at          datetime     NULL,
    is_deleted          BIT(1)       NULL,
    deleted_at          datetime     NULL,
    full_name           VARCHAR(255) NOT NULL,
    order_id            VARCHAR(255) NULL,
    phone_number        VARCHAR(255) NOT NULL,
    address             TEXT         NOT NULL,
    registration_email  VARCHAR(255) NOT NULL,
    id_card_back_path   VARCHAR(255) NOT NULL,
    id_card_front_path  VARCHAR(255) NOT NULL,
    portrait_photo_path VARCHAR(255) NOT NULL,
    status              VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_submissions PRIMARY KEY (id)
);