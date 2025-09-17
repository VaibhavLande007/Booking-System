-- Create admin user (username: admin, password: admin123)
INSERT IGNORE INTO users (id, username, password, roles, enabled)
VALUES (1, 'admin', '$2a$10$lpurVmjZjzcxesf/Oy2LhuLANTWFYrFpOKvjt1ZkTWyOctrig1SIO', 'ADMIN', true);

-- Create regular user (username: user, password: user123)
INSERT IGNORE INTO users (id, username, password, roles, enabled)
VALUES (2, 'user', '$2a$10$qIKwSS7cXuXyDXk06xd1C.rYYGlJj5885DTf9mzaesn8JjnHXXM4i', 'USER', true);

-- Sample resources
INSERT IGNORE INTO resources (id, name, type, description, capacity, active)
VALUES
  (1, 'Conference Room A', 'ROOM', 'Large conference room with projector', 20, true),
  (2, 'Company Van', 'VEHICLE', 'Toyota Hiace for team transport', 8, true),
  (3, 'Laptop Dell XPS', 'EQUIPMENT', 'High-performance laptop for presentations', 1, true),
  (4, 'Meeting Room B', 'ROOM', 'Small meeting room', 6, true);
