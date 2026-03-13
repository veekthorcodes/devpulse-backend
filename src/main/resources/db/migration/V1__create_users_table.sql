CREATE TABLE users(
  id UUID PRIMARY KEY,
  email VARCHAR(100) NOT NULL UNIQUE,
  username VARCHAR(50) NOT NULL,
  password VARCHAR(255) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- index email for faster lookup
CREATE INDEX idx_users_email
ON users(email);
-- index username for faster lookup
CREATE INDEX idx_users_username
ON users(username);
