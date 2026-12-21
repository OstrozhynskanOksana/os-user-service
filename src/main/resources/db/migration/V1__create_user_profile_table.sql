CREATE TABLE user_profile
(
    user_id    BIGINT       NOT NULL,
    email      VARCHAR(255) NOT NULL,
    first_name VARCHAR(50),
    last_name  VARCHAR(50),
    phone      VARCHAR(20),
    provider   VARCHAR(20)  NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL,
    updated_at TIMESTAMPTZ  NOT NULL,
    CONSTRAINT pk_user_profile PRIMARY KEY (user_id),
    CONSTRAINT uk_user_profile_email UNIQUE (email)
);
