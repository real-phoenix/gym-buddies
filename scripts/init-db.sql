-- scripts/init-db.sql
-- Create schema and sample data for Gym Buddies

-- USERS
CREATE TABLE IF NOT EXISTS users (
  id SERIAL PRIMARY KEY,
  name VARCHAR(150) NOT NULL,
  email VARCHAR(200) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL DEFAULT 'USER',
  member_id VARCHAR(40) UNIQUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- MEMBERSHIPS
CREATE TABLE IF NOT EXISTS membership (
  id SERIAL PRIMARY KEY,
  user_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  membership_id VARCHAR(40) UNIQUE NOT NULL,
  plan_months INT NOT NULL,
  start_date DATE NOT NULL,
  end_date DATE NOT NULL
);

-- MACHINES
CREATE TABLE IF NOT EXISTS machine (
  id SERIAL PRIMARY KEY,
  name VARCHAR(150) UNIQUE NOT NULL,
  location VARCHAR(200),
  status VARCHAR(20) DEFAULT 'FREE'
);

-- BOOKINGS (one-hour daily slots for gym; user books slot (not per machine))
CREATE TABLE IF NOT EXISTS booking (
  id SERIAL PRIMARY KEY,
  user_id INT REFERENCES users(id),
  slot_date DATE NOT NULL,
  slot_from TIME NOT NULL,
  slot_to TIME NOT NULL,
  status VARCHAR(20) DEFAULT 'CONFIRMED'
);

-- ACTIVITY
CREATE TABLE IF NOT EXISTS activity (
  id SERIAL PRIMARY KEY,
  user_id INT REFERENCES users(id),
  machine_id INT REFERENCES machine(id),
  performed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  sets_count INT,
  reps_count INT,
  weight DOUBLE PRECISION,
  notes TEXT
);

-- Sample machines
INSERT INTO machine (name, location) VALUES
('Treadmill', 'Cardio Zone'),
('Bench Press', 'Weights Zone'),
('Leg Press', 'Weights Zone'),
('Lat Pulldown', 'Strength Zone'),
('Stationary Bike', 'Cardio Zone')
ON CONFLICT (name) DO NOTHING;

-- Sample users - PROPER BCrypt hashes for password "admin123"
INSERT INTO users (name, email, password, role, member_id)
VALUES
('Alice', 'alice@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'USER', 'MBR-0001'),
('Bob', 'bob@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'USER', 'MBR-0002'),
('gymAdminShreya', 'gymAdminShreya@gmail.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ADMIN', 'ADM-0001')
ON CONFLICT (email) DO NOTHING;

-- Sample memberships
INSERT INTO membership (user_id, membership_id, plan_months, start_date, end_date)
SELECT u.id, concat('MEM-', LPAD((u.id::text),4,'0')), 1, CURRENT_DATE - INTERVAL '15 days', (CURRENT_DATE - INTERVAL '15 days') + INTERVAL '1 month'
FROM users u
WHERE u.email = 'alice@example.com'
ON CONFLICT (user_id) DO NOTHING;

INSERT INTO membership (user_id, membership_id, plan_months, start_date, end_date)
SELECT u.id, concat('MEM-', LPAD((u.id::text),4,'0')), 3, CURRENT_DATE - INTERVAL '40 days', (CURRENT_DATE - INTERVAL '40 days') + INTERVAL '3 month'
FROM users u
WHERE u.email = 'bob@example.com'
ON CONFLICT (user_id) DO NOTHING;

-- Sample bookings
INSERT INTO booking (user_id, slot_date, slot_from, slot_to)
SELECT id, CURRENT_DATE, '09:00:00', '10:00:00' FROM users WHERE email='alice@example.com'
ON CONFLICT DO NOTHING;

-- Sample activity
INSERT INTO activity (user_id, machine_id, sets_count, reps_count, weight, notes)
SELECT u.id, m.id, 3, 10, 50, 'warmup'
FROM users u JOIN machine m ON m.name='Bench Press'
WHERE u.email='alice@example.com'
ON CONFLICT DO NOTHING;

-- Indexes for faster queries
CREATE INDEX IF NOT EXISTS idx_booking_slot_date ON booking(slot_date);
