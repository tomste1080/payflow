INSERT INTO user (first_name, last_name, email, password, phone_number, created_at, role, status)
VALUES ("admin", "admin", "system@payflow.com", "!", "123456789", NOW(), "ADMIN", "BLOCKED");

INSERT INTO account (currency, cash_balance, status, account_number, type, created_at, user_id)
VALUES ("PLN", 0, "ACTIVE", "00000000000000000000000000", "INTERNAL", NOW(), (SELECT id FROM user WHERE email = "system@payflow.com"));
