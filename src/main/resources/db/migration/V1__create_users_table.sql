CREATE TABLE users (
    id UUID NOT NULL,
    auth0_user_id VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    full_name VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_auth0_user_id UNIQUE (auth0_user_id)
);

CREATE INDEX idx_users_email ON users (email);

