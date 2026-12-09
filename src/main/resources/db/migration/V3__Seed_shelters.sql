INSERT INTO food_category (category, storage) VALUES
    ('bakery', 'AMBIENT'),
    ('produce', 'AMBIENT'),
    ('canned', 'AMBIENT'),
    ('cooked', 'CHILLED'),
    ('dairy', 'CHILLED'),
    ('meat', 'CHILLED'),
    ('frozen', 'FROZEN');

INSERT INTO shelter (name, account, opens_at, closes_at, capacity, storage) VALUES
    ('Northside Pantry', 'northside', '00:00', '23:59', 50, 'FROZEN'),
    ('Downtown Kitchen', 'downtown', '06:00', '22:00', 30, 'CHILLED'),
    ('Campus Food Bank', 'campus', '09:00', '17:00', 15, 'AMBIENT'),
    ('Riverside Shelter', 'riverside', '00:00', '23:59', 10, 'CHILLED');

INSERT INTO shelter_restriction (shelter_id, category) VALUES
    (2, 'meat'),
    (4, 'dairy');
