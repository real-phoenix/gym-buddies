CREATE TABLE machine (
    id SERIAL PRIMARY KEY,
    name TEXT NOT NULL,
    location TEXT NOT NULL,
    status TEXT NOT NULL
);

CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    name TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL,
    role TEXT NOT NULL,
    member_id TEXT,
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE TABLE membership (
    id SERIAL PRIMARY KEY,
    user_id INT REFERENCES users(id) ON DELETE CASCADE,
    membership_id TEXT NOT NULL,
    plan_months INT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL
);

CREATE TABLE activity (
    id SERIAL PRIMARY KEY,
    user_id INT REFERENCES users(id) ON DELETE CASCADE,
    machine_id INT REFERENCES machine(id) ON DELETE CASCADE,
    sets_count INT,
    reps_count INT,
    weight NUMERIC,
    notes TEXT,
    performed_at TIMESTAMP DEFAULT NOW()
);

CREATE TABLE booking (
    id SERIAL PRIMARY KEY,
    user_id INT REFERENCES users(id) ON DELETE CASCADE,
    machine_id INT REFERENCES machine(id) ON DELETE CASCADE,
    booking_time TIMESTAMP NOT NULL
);
