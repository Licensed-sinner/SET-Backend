-- V3__insert_default_categories.sql
-- Insert default expense categories

INSERT INTO categories (name, description, is_default, created_at, updated_at) VALUES
('Food & Dining', 'Meals, snacks, restaurants, groceries', TRUE, NOW(), NOW()),
('Transportation', 'Bus, taxi, fuel, parking, maintenance', TRUE, NOW(), NOW()),
('Entertainment', 'Movies, music, games, hobbies', TRUE, NOW(), NOW()),
('Education', 'Tuition, books, courses, supplies', TRUE, NOW(), NOW()),
('Health & Fitness', 'Medical, gym, medication, wellness', TRUE, NOW(), NOW()),
('Shopping', 'Clothing, gifts, household items', TRUE, NOW(), NOW()),
('Utilities', 'Electricity, water, internet, phone', TRUE, NOW(), NOW()),
('Travel', 'Airfare, accommodation, tours', TRUE, NOW(), NOW()),
('Subscriptions', 'Streaming, software, memberships', TRUE, NOW(), NOW()),
('Other', 'Miscellaneous expenses', TRUE, NOW(), NOW());
