INSERT INTO users(first_name, last_name, admin, email, password) VALUES 
    ('Admin', 'Admin', true, 'yoga@studio.com', '$2a$10$.Hsa/ZjUVaHqi0tp9xieMeewrnZxrZ5pQRzddUXE/WjDu2ZThe6Iq'),
    ('User', 'One', false, 'user1@studio.com', '$2a$10$.Hsa/ZjUVaHqi0tp9xieMeewrnZxrZ5pQRzddUXE/WjDu2ZThe6Iq'),
    ('User', 'Two', false, 'user2@studio.com', '$2a$10$.Hsa/ZjUVaHqi0tp9xieMeewrnZxrZ5pQRzddUXE/WjDu2ZThe6Iq')
;

INSERT INTO teachers (first_name, last_name) VALUES 
    ('John', 'Doe'),
    ('Jane', 'Smith'),
    ('Emily', 'Johnson'),
    ('Michael', 'Brown'),
    ('Sarah', 'Davis'),
    ('NO_SESSION', 'GUY'),
;

INSERT INTO teachers (first_name, last_name) VALUES ("NO_SESSION", "GUY");

INSERT INTO sessions (name, date, teacher_id, description) VALUES 
    ('Morning Yoga', '2024-07-01', (SELECT id FROM teachers WHERE first_name = 'John' AND last_name = 'Doe'), 'Start your day with a refreshing yoga session.'),
    ('Evening Relaxation', '2024-07-01', (SELECT id FROM teachers WHERE first_name = 'Jane' AND last_name = 'Smith'), 'Unwind and relax with gentle yoga poses.'),
    ('Power Yoga', '2024-07-02', (SELECT id FROM teachers WHERE first_name = 'Emily' AND last_name = 'Johnson'), 'Boost your energy with a dynamic power yoga class.'),
    ('Yin Yoga', '2024-07-02', (SELECT id FROM teachers WHERE first_name = 'Michael' AND last_name = 'Brown'), 'Deep stretch and relaxation with yin yoga.'),
    ('Vinyasa Flow', '2024-07-03', (SELECT id FROM teachers WHERE first_name = 'Sarah' AND last_name = 'Davis'), 'Flow through a series of poses in this vinyasa class.')
;

INSERT INTO participate(user_id, session_id) 
SELECT user.id, session.id FROM users user, sessions session WHERE user.email = 'user2@studio.com'
;