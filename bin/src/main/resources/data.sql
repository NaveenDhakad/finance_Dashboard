INSERT INTO users (username, email, password, role, status, created_at, updated_at)
VALUES (
    'admin',
    'admin@finance.com',
    '$2a$12$K8JNKXNFBqxo3aqn3RnSGelzqDZhHQm0FPjFk4ZY3H4FLPB7l0MFC',
    'ADMIN',
    'ACTIVE',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (username) DO NOTHING;
