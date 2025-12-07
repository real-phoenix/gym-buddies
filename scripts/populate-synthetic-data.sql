-- populate-data.sql
-- Realistic seed data for Gym Buddies
-- 1 Admin, 1 explicit active member, 50 synthetic users, activities, memberships

-- 1) CLEAR PREVIOUS DATA
TRUNCATE activity, booking, membership, users, machine RESTART IDENTITY CASCADE;

-- 2) MACHINES
INSERT INTO machine (name, location, status) VALUES
('Treadmill', 'Cardio Zone', 'FREE'),
('Bench Press', 'Weights Zone', 'FREE'),
('Leg Press', 'Weights Zone', 'FREE'),
('Lat Pulldown', 'Strength Zone', 'FREE'),
('Stationary Bike', 'Cardio Zone', 'FREE');

-- 3) ADMIN + EXPLICIT ACTIVE MEMBER + 50 SYNTHETIC USERS
INSERT INTO users (name, email, password, role, member_id, created_at)
VALUES (
  'Shreya Admin',
  'gymAdminShreya@gmail.com',
  '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
  'ADMIN',
  'ADM-001',
  NOW()
);

-- Mayoos - explicit member
INSERT INTO users (name, email, password, role, member_id, created_at)
VALUES (
  'Mayoos',
  'Mayoos@gmail.com',
  '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
  'USER',
  NULL,
  NOW()
);

-- 50 synthetic users
DO $$
DECLARE
  i INT;
BEGIN
  FOR i IN 1..50 LOOP
    INSERT INTO users (name, email, password, role, member_id, created_at)
    VALUES (
      'FitUser' || LPAD(i::text, 3, '0'),
      'fituser' || i || '@example.com',
      '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
      'USER',
      NULL,
      NOW() - ((1 + floor(random()*90)) || ' days')::INTERVAL
    );
  END LOOP;
END
$$;

-- 4) CREATE MEMBERSHIPS FOR ALL USERS
DO $$
DECLARE
  u RECORD;
  plan_months INT;
  startd DATE;
  endd DATE;
  memid TEXT;
BEGIN
  FOR u IN SELECT id, name FROM users WHERE role='USER' LOOP
    -- Random plan: 1,3,6,12 months
    plan_months := (ARRAY[1,3,6,12])[floor(random()*4 + 1)];
    startd := CURRENT_DATE - (floor(random()*30))::INT; -- start within last 30 days
    endd := (startd + (plan_months || ' months')::INTERVAL)::DATE;
    memid := 'MB-' || upper(substr(u.name,1,3)) || floor(random()*10000)::INT;

    INSERT INTO membership (user_id, membership_id, plan_months, start_date, end_date)
    VALUES (u.id, memid, plan_months, startd, endd);

    -- Update user record for convenience
    UPDATE users SET member_id = memid WHERE id = u.id;
  END LOOP;
END
$$;

-- 5) ACTIVITIES: 3-6 per user
DO $$
DECLARE
  u RECORD;
  m RECORD;
  num_acts INT;
  sets_ct INT;
  reps_ct INT;
  weight_val NUMERIC;
  note_text TEXT;
  days_ago INT;
BEGIN
  FOR u IN SELECT id FROM users LOOP
    num_acts := 3 + floor(random()*4)::int; -- 3..6 activities
    FOR i IN 1..num_acts LOOP
      SELECT * INTO m FROM machine ORDER BY RANDOM() LIMIT 1;

      IF m.name ILIKE '%Treadmill%' OR m.name ILIKE '%Bike%' THEN
        sets_ct := 0;
        reps_ct := 0;
        weight_val := 0;
        note_text := 'Cardio: steady state or intervals';
      ELSE
        sets_ct := 3 + floor(random()*5)::int;     -- 3..7
        reps_ct := 6 + floor(random()*10)::int;   -- 6..15
        weight_val := 10 + floor(random()*110);   -- 10..119 kg
        note_text := 'Strength: compound movement';
      END IF;

      days_ago := floor(random()*60)::int;

      INSERT INTO activity (user_id, machine_id, sets_count, reps_count, weight, notes, performed_at)
      VALUES (u.id, m.id, sets_ct, reps_ct, weight_val, note_text, NOW() - (days_ago || ' days')::INTERVAL);
    END LOOP;
  END LOOP;
END
$$;

-- 6) 200 EXTRA RANDOM ACTIVITIES
DO $$
DECLARE
  i INT;
  uid INT;
  mid INT;
  sets_ct INT;
  reps_ct INT;
  weight_val NUMERIC;
  notes TEXT;
  days_ago INT;
BEGIN
  FOR i IN 1..200 LOOP
    SELECT id INTO uid FROM users ORDER BY RANDOM() LIMIT 1;
    SELECT id INTO mid FROM machine ORDER BY RANDOM() LIMIT 1;
    IF uid IS NULL OR mid IS NULL THEN
      CONTINUE;
    END IF;

    IF mid = 1 OR mid = 5 THEN
      sets_ct := 0;
      reps_ct := 0;
      weight_val := 0;
      notes := 'Cardio session: steady pace or sprints';
    ELSE
      sets_ct := 3 + floor(random()*4)::int;
      reps_ct := 8 + floor(random()*7)::int;
      weight_val := 20 + floor(random()*100);
      notes := 'Strength session: focused sets';
    END IF;

    days_ago := floor(random()*14)::int;

    INSERT INTO activity (user_id, machine_id, sets_count, reps_count, weight, notes, performed_at)
    VALUES (uid, mid, sets_ct, reps_ct, weight_val, notes, NOW() - (days_ago || ' days')::INTERVAL);
  END LOOP;
END
$$;

-- 7) VERIFICATION QUERIES
SELECT 'SUMMARY' AS label,
       (SELECT COUNT(*) FROM users) AS total_users,
       (SELECT COUNT(*) FROM activity) AS total_activities,
       (SELECT COUNT(*) FROM membership) AS total_memberships;

-- Active members
SELECT 
    u.name AS "Name",
    u.email AS "Email",
    m.membership_id AS "Member ID",
    m.plan_months || 'M' AS "Plan",
    m.end_date::DATE AS "End Date",
    CASE WHEN m.end_date >= CURRENT_DATE THEN 'Active' ELSE 'Expired' END AS "Status"
FROM users u
JOIN membership m ON u.id = m.user_id
WHERE u.role='USER'
ORDER BY u.id;

-- Top 20 users by activity count
SELECT u.name, u.email, COUNT(a.id) AS activities
FROM users u
LEFT JOIN activity a ON u.id = a.user_id
GROUP BY u.id, u.name, u.email
ORDER BY activities DESC
LIMIT 20;
