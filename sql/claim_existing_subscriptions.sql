-- Subscriptions created BEFORE login existed have no owner (user_id IS NULL) and are
-- therefore invisible to every account. To give them to a specific user, run this once:
USE subtrack_final_db;
UPDATE subscriptions
SET user_id = (SELECT id FROM users WHERE email = 'you@example.com')
WHERE user_id IS NULL;
