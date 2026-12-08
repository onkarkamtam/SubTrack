-- Run this only AFTER starting the application once AND registering your first account.
-- Hibernate creates the tables from the JPA entities.
USE subtrack_final_db;



-- Demo data is attached to the FIRST registered user (register an account in the app first).
SET @uid = (SELECT id FROM users ORDER BY id LIMIT 1);

INSERT INTO subscriptions
(name, provider, category, amount, billing_cycle, next_billing_date, status, notes, user_id)
VALUES
('Netflix', 'Netflix Inc.', 'Entertainment', 649, 'Monthly', DATE_ADD(CURDATE(), INTERVAL 3 DAY), 'Active', 'Premium plan', @uid),
('Spotify', 'Spotify AB', 'Entertainment', 119, 'Monthly', DATE_ADD(CURDATE(), INTERVAL 5 DAY), 'Active', 'Music subscription', @uid),
('Amazon Prime', 'Amazon', 'Shopping', 1499, 'Yearly', DATE_ADD(CURDATE(), INTERVAL 20 DAY), 'Active', 'Prime membership', @uid),
('Canva Pro', 'Canva', 'Software', 499, 'Monthly', DATE_ADD(CURDATE(), INTERVAL 12 DAY), 'Active', 'Design subscription', @uid),
('Coursera Plus', 'Coursera', 'Education', 3999, 'Yearly', DATE_ADD(CURDATE(), INTERVAL 40 DAY), 'Active', 'Learning subscription', @uid);
