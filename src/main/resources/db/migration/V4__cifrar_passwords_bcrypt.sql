-- Cifra con BCrypt las contraseñas que estaban guardadas en texto plano.
-- crypt(..., gen_salt('bf')) genera hashes $2a$ compatibles con BCryptPasswordEncoder.
CREATE EXTENSION IF NOT EXISTS pgcrypto;

UPDATE usuario
SET password = crypt(password, gen_salt('bf', 10))
WHERE password NOT LIKE '$2_$%';
