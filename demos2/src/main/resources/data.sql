INSERT INTO users (username, password, enabled)
VALUES ('testuser', '{bcrypt}$2a$10$Dow1RzAoFBlqn4DrkJ4Sm....', true);

INSERT INTO authorities (username, authority) VALUES ('testuser','ROLE_USER');