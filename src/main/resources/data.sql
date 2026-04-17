-- ============================================================
-- Sample data for Employee Service (H2 / Development)
-- ============================================================

INSERT INTO employees (first_name, second_name, paternal_surname, maternal_surname, age, gender, birth_date, position, created_at, active)
VALUES ('Juan', 'Carlos', 'García', 'López', 30, 'M', '1993-06-15', 'Software Engineer', CURRENT_TIMESTAMP, true);

INSERT INTO employees (first_name, second_name, paternal_surname, maternal_surname, age, gender, birth_date, position, created_at, active)
VALUES ('María', NULL, 'Hernández', 'Pérez', 27, 'F', '1997-03-20', 'QA Engineer', CURRENT_TIMESTAMP, true);

INSERT INTO employees (first_name, second_name, paternal_surname, maternal_surname, age, gender, birth_date, position, created_at, active)
VALUES ('Pedro', 'Antonio', 'Martínez', 'Sánchez', 35, 'M', '1989-11-10', 'Tech Lead', CURRENT_TIMESTAMP, true);

INSERT INTO employees (first_name, second_name, paternal_surname, maternal_surname, age, gender, birth_date, position, created_at, active)
VALUES ('Ana', 'Lucía', 'Rodríguez', 'Flores', 28, 'F', '1996-08-25', 'DevOps Engineer', CURRENT_TIMESTAMP, true);

INSERT INTO employees (first_name, second_name, paternal_surname, maternal_surname, age, gender, birth_date, position, created_at, active)
VALUES ('Roberto', NULL, 'Díaz', 'Morales', 40, 'M', '1984-01-05', 'Project Manager', CURRENT_TIMESTAMP, false);
