#!/bin/bash
# Crea una base de datos por microservicio usando los valores del .env.
# MySQL ejecuta este script solo la primera vez (cuando el volumen esta vacio).
mysql -uroot -p"$MYSQL_ROOT_PASSWORD" <<-EOSQL
    CREATE DATABASE IF NOT EXISTS \`$USUARIOS_DB\` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
    CREATE DATABASE IF NOT EXISTS \`$CATALOGO_DB\` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
    CREATE DATABASE IF NOT EXISTS \`$SUSCRIPCIONES_DB\` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

    GRANT ALL PRIVILEGES ON \`$USUARIOS_DB\`.* TO '$MYSQL_USER'@'%';
    GRANT ALL PRIVILEGES ON \`$CATALOGO_DB\`.* TO '$MYSQL_USER'@'%';
    GRANT ALL PRIVILEGES ON \`$SUSCRIPCIONES_DB\`.* TO '$MYSQL_USER'@'%';
    FLUSH PRIVILEGES;
EOSQL
