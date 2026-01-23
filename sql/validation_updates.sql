-- Update Employees table to strictly enforce phone length if needed, 
-- though standard VARCHAR is usually fine.
-- Ensuring compatibility with 03XXXXXXXXX (11 digits)

ALTER TABLE employees MODIFY COLUMN phone VARCHAR(11);
ALTER TABLE users MODIFY COLUMN phone VARCHAR(11);

-- Ensure Username/Email uniqueness at DB level for safety
ALTER TABLE users ADD CONSTRAINT unique_username UNIQUE (username);
ALTER TABLE users ADD CONSTRAINT unique_email UNIQUE (email);

-- Ensure Employees Email uniqueness
ALTER TABLE employees ADD CONSTRAINT unique_emp_email UNIQUE (email);
