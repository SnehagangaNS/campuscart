-- Campus Cart Seed Categories (V2)
-- Demo student accounts, sample products, purchase requests, and chats are seeded
-- idempotently by DataSeeder (using configured BCrypt PasswordEncoder) when running locally.

INSERT INTO categories (name, slug, description, icon_name, display_order) VALUES
('Books', 'books', 'Textbooks, reference guides, competitive exam prep, and notes', 'BookOpen', 1),
('Electronics', 'electronics', 'Calculators, keyboards, headphones, lamps, and cables', 'Laptop', 2),
('Cycles', 'cycles', 'Campus bicycles, locks, helmets, and accessories', 'Bike', 3),
('Furniture', 'furniture', 'Hostel chairs, study tables, shelves, and mattresses', 'Armchair', 4),
('Kitchen Essentials', 'kitchen-essentials', 'Electric kettles, induction cookware, lunchboxes, and flasks', 'Utensils', 5),
('Sports', 'sports', 'Badminton rackets, cricket gear, footballs, and gym accessories', 'Trophy', 6),
('Clothing', 'clothing', 'College hoodies, formal wear, lab aprons, and winter jackets', 'Shirt', 7),
('Stationery', 'stationery', 'Drawing kits, drafters, notebooks, and art supplies', 'PencilRuler', 8),
('Lab Equipment', 'lab-equipment', 'Lab coats, breadboards, multimeters, and dissection kits', 'FlaskConical', 9),
('Other', 'other', 'Miscellaneous hostel and everyday campus essentials', 'Package', 10)
ON CONFLICT (slug) DO NOTHING;
