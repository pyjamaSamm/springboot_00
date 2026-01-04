INSERT INTO users (email, password, name, role)
VALUES ('admin@gmail.com', 'admin', 'Adminstrator', 'ROLE_ADMIN'),
       ('user1gmail.com', 'user1', 'User1', 'ROLE_USER');

INSERT INTO short_urls (short_key, original_url, created_by, created_at, expires_at, is_private, click_count)
VALUES ('abc123', 'https://www.google.com', 1, CURRENT_TIMESTAMP, NULL, FALSE, 12),
       ('xyz789', 'https://www.github.com', 2, CURRENT_TIMESTAMP, NULL, FALSE, 5),
       ('lmno45', 'https://spring.io/projects/spring-boot', 2, CURRENT_TIMESTAMP, NULL, FALSE, 0),
       ('pqr678', 'https://stackoverflow.com/questions', 2, CURRENT_TIMESTAMP, NULL, TRUE, 3),
       ('short01', 'https://docs.oracle.com/javase/8/docs/', 1, CURRENT_TIMESTAMP, NULL, FALSE, 20),
       ('tiny99', 'https://www.postgresql.org/docs/', 2, CURRENT_TIMESTAMP, NULL, TRUE, 7),
       ('link77', 'https://hibernate.org/orm/documentation/', 1, CURRENT_TIMESTAMP, NULL, FALSE, 1);