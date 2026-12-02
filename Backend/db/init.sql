-- Una base de datos por microservicio.
-- MySQL ejecuta este script solo la primera vez (cuando el volumen esta vacio).
CREATE DATABASE IF NOT EXISTS mm_usuarios CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS mm_catalogo CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

GRANT ALL PRIVILEGES ON mm_usuarios.* TO 'mastermartini'@'%';
GRANT ALL PRIVILEGES ON mm_catalogo.* TO 'mastermartini'@'%';
FLUSH PRIVILEGES;
