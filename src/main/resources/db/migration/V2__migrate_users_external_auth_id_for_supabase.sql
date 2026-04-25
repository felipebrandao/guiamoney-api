ALTER TABLE users RENAME COLUMN auth0_user_id TO external_auth_user_id;

ALTER TABLE users DROP CONSTRAINT uk_users_auth0_user_id;
ALTER TABLE users ADD CONSTRAINT uk_users_external_auth_user_id UNIQUE (external_auth_user_id);

ALTER TABLE users ALTER COLUMN email DROP NOT NULL;

