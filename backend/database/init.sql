-- Secret Santa Database Setup Script for PostgreSQL

-- Drop existing database if exists (be careful in production!)
-- DROP DATABASE IF EXISTS secretsanta;

-- Create database
CREATE DATABASE secretsanta;

-- Connect to the database
\c secretsanta;

-- Create tables (Note: Spring Boot JPA will auto-create these, but this is for reference)

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255),
    phone_number VARCHAR(50),
    address TEXT,
    profile_picture VARCHAR(500),
    bio VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Groups table
CREATE TABLE IF NOT EXISTS groups (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    admin_id BIGINT NOT NULL REFERENCES users(id),
    invite_code VARCHAR(50) UNIQUE,
    event_date TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    assignment_done BOOLEAN DEFAULT FALSE,
    max_gift_value DECIMAL(10, 2),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Group members (many-to-many relationship)
CREATE TABLE IF NOT EXISTS group_members (
    group_id BIGINT NOT NULL REFERENCES groups(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    PRIMARY KEY (group_id, user_id)
);

-- Secret Santa assignments
CREATE TABLE IF NOT EXISTS secret_santa_assignments (
    id BIGSERIAL PRIMARY KEY,
    group_id BIGINT NOT NULL REFERENCES groups(id) ON DELETE CASCADE,
    giver_id BIGINT NOT NULL REFERENCES users(id),
    receiver_id BIGINT NOT NULL REFERENCES users(id),
    is_revealed BOOLEAN DEFAULT FALSE,
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT unique_assignment UNIQUE (group_id, giver_id)
);

-- Wishlist items
CREATE TABLE IF NOT EXISTS wishlist_items (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    group_id BIGINT REFERENCES groups(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    image_url VARCHAR(500),
    category VARCHAR(100),
    estimated_price DECIMAL(10, 2),
    priority INTEGER CHECK (priority >= 1 AND priority <= 5),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Gifts
CREATE TABLE IF NOT EXISTS gifts (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    group_id BIGINT REFERENCES groups(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    image_url VARCHAR(500),
    category VARCHAR(100),
    estimated_value DECIMAL(10, 2),
    is_available BOOLEAN DEFAULT TRUE,
    condition VARCHAR(50),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Gift exchanges
CREATE TABLE IF NOT EXISTS gift_exchanges (
    id BIGSERIAL PRIMARY KEY,
    group_id BIGINT NOT NULL REFERENCES groups(id) ON DELETE CASCADE,
    proposer_id BIGINT NOT NULL REFERENCES users(id),
    receiver_id BIGINT NOT NULL REFERENCES users(id),
    proposed_gift_id BIGINT REFERENCES gifts(id) ON DELETE SET NULL,
    desired_wishlist_item_id BIGINT REFERENCES wishlist_items(id) ON DELETE SET NULL,
    status VARCHAR(20) DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED', 'COMPLETED')),
    message TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for better performance
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_groups_invite_code ON groups(invite_code);
CREATE INDEX idx_groups_admin ON groups(admin_id);
CREATE INDEX idx_group_members_user ON group_members(user_id);
CREATE INDEX idx_group_members_group ON group_members(group_id);
CREATE INDEX idx_assignments_giver ON secret_santa_assignments(giver_id);
CREATE INDEX idx_assignments_receiver ON secret_santa_assignments(receiver_id);
CREATE INDEX idx_wishlist_user ON wishlist_items(user_id);
CREATE INDEX idx_gifts_user ON gifts(user_id);
CREATE INDEX idx_exchanges_proposer ON gift_exchanges(proposer_id);
CREATE INDEX idx_exchanges_receiver ON gift_exchanges(receiver_id);

-- Grant privileges (adjust username as needed)
GRANT ALL PRIVILEGES ON DATABASE secretsanta TO postgres;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO postgres;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO postgres;

-- Insert sample data (optional for testing)
-- Sample users
INSERT INTO users (username, email, password, full_name, phone_number) VALUES
('john_doe', 'john@example.com', '$2a$10$xqRqXKJ3Xm5Xm5Xm5Xm5Xu.JZPtX5T8eJ6aH9GqH9GqH9GqH9GqH9', 'John Doe', '1234567890'),
('jane_smith', 'jane@example.com', '$2a$10$xqRqXKJ3Xm5Xm5Xm5Xm5Xu.JZPtX5T8eJ6aH9GqH9GqH9GqH9GqH9', 'Jane Smith', '0987654321'),
('bob_johnson', 'bob@example.com', '$2a$10$xqRqXKJ3Xm5Xm5Xm5Xm5Xu.JZPtX5T8eJ6aH9GqH9GqH9GqH9GqH9', 'Bob Johnson', '5551234567')
ON CONFLICT (username) DO NOTHING;

COMMIT;
