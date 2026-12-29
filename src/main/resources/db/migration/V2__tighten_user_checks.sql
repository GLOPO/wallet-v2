ALTER TABLE users
    DROP CONSTRAINT chk_user_phone;

ALTER TABLE users
    ADD CONSTRAINT chk_user_phone
        CHECK (phone ~ '^\+234[789][01][0-9]{8}$');

ALTER TABLE users
    ADD CONSTRAINT chk_user_role
        CHECK (role IN ('USER', 'ADMIN', 'SUPER_ADMIN'));