# Despliegue de Master Martini en AWS

Guía paso a paso para subir el backend a la nube y compilar la app apuntando a él.

## Arquitectura

```
 App Android ──HTTP──► EC2 (Docker Compose)
     │                  ├─ ms-usuarios       :8081
     │                  ├─ ms-catalogo       :8082
     │                  ├─ ms-suscripciones  :8083
     │                  └─ MySQL 8.4         (solo interno, nunca expuesto)
     │
     └──HTTPS (PUT/GET)─► S3 bucket público (imágenes y videos)
```

- **EC2**: una sola máquina virtual que ejecuta el mismo `docker-compose.yml` que usamos en local. MySQL corre en un contenedor dentro de ella.
- **S3**: reemplaza a S3Mock. La app sube y lee directamente del bucket, sin pasar por los microservicios.
- **TheMealDB**: es una API pública externa, no se despliega nada.

> Se eligió EC2 + Docker Compose porque reutiliza exactamente la configuración local y es fácil de explicar. Una alternativa más "productiva" sería usar Amazon RDS para MySQL (ver [Variante con RDS](#variante-opcional-mysql-en-amazon-rds)).

## Requisitos

- Cuenta de AWS (sirve la capa gratuita o los créditos de AWS Academy / AWS Educate).
- El repositorio en GitHub (`sebaduocccc/proyecto-app-moviles`).
- Android Studio en tu computador para compilar el APK.

Usa **una sola región** para todo. Este proyecto está desplegado en **`us-east-1` (Norte de Virginia)**.

---

## Paso 1 – Crear el bucket S3

1. Entra a la consola de AWS → **S3** → **Create bucket**.
2. **Bucket name**: un nombre único en todo AWS. El nuestro es `master-martini-bucket`.
   **Region**: `us-east-1`.
3. **Object Ownership**: deja *ACLs disabled (recommended)*.
4. **Block Public Access settings**: desmarca *Block all public access* y confirma el aviso.
5. Deja el resto por defecto y pulsa **Create bucket**.
6. Abre el bucket → pestaña **Permissions** → **Bucket policy** → **Edit**, pega esto (cambia el nombre del bucket) y guarda:

   ```json
   {
     "Version": "2012-10-17",
     "Statement": [
       {
         "Sid": "LeerYSubirPublico",
         "Effect": "Allow",
         "Principal": "*",
         "Action": ["s3:GetObject", "s3:PutObject"],
         "Resource": "arn:aws:s3:::master-martini-bucket/*"
       }
     ]
   }
   ```

7. Prueba desde tu computador que el bucket acepta subir y leer sin credenciales:

   ```bash
   echo "hola" > prueba.txt
   curl -X PUT --upload-file prueba.txt \
     https://master-martini-bucket.s3.us-east-1.amazonaws.com/prueba.txt
   curl https://master-martini-bucket.s3.us-east-1.amazonaws.com/prueba.txt
   # debe imprimir: hola
   ```

La URL del bucket que usará la app es:

```
https://master-martini-bucket.s3.us-east-1.amazonaws.com/
```

> **Advertencia:** cualquiera que conozca la URL puede subir archivos y el costo lo paga la cuenta. Es una simplificación aceptada para el prototipo. Al terminar la evaluación, borra el bucket (ver [Paso 8](#paso-8--apagar-y-borrar-todo)).

---

## Paso 2 – Crear la instancia EC2

1. Consola → **EC2** → **Launch instance**.
2. **Name**: `mastermartini-backend`.
3. **AMI**: *Ubuntu Server 24.04 LTS* (x86_64).
4. **Instance type**: `t3.small` (2 GB de RAM).
   Los 3 microservicios + MySQL no caben bien en 1 GB. Si solo puedes usar `t3.micro`, sigue igual y crea la memoria swap del paso 3.4.
5. **Key pair**: *Create new key pair* → nombre `mastermartini`, tipo RSA, formato `.pem`. Se descarga `mastermartini.pem`. **Guárdalo fuera del repositorio.**
6. **Network settings** → *Edit* → *Create security group* llamado `mastermartini-sg` con estas reglas de entrada:

   | Tipo | Puerto | Origen | Para qué |
   |---|---|---|---|
   | SSH | 22 | My IP | Entrar a la máquina |
   | Custom TCP | 8081 | Anywhere (0.0.0.0/0) | ms-usuarios |
   | Custom TCP | 8082 | Anywhere (0.0.0.0/0) | ms-catalogo |
   | Custom TCP | 8083 | Anywhere (0.0.0.0/0) | ms-suscripciones |

   **No abras el 3306 (MySQL).** El `docker-compose.yml` ya lo publica solo en `127.0.0.1`.
7. **Storage**: 20 GB gp3.
8. **Launch instance**.

### Dirección IP fija (Elastic IP)

Sin esto la IP pública cambia cada vez que se detiene la instancia, y habría que recompilar la app.

1. EC2 → **Elastic IPs** → **Allocate Elastic IP address** → *Allocate*.
2. Selecciónala → **Actions → Associate Elastic IP address** → elige la instancia `mastermartini-backend` → *Associate*.
3. Anota la IP. La de nuestra instancia es **`35.169.132.202`** y es la que aparece en el resto de la guía.

---

## Paso 3 – Preparar el servidor

### 3.1 Conectarse por SSH

```bash
chmod 400 mastermartini.pem
ssh -i mastermartini.pem ubuntu@35.169.132.202
```

(También sirve **EC2 → Connect → EC2 Instance Connect** desde el navegador.)

### 3.2 Instalar Docker y Git

```bash
sudo apt update
sudo apt install -y docker.io docker-compose-v2 git
sudo systemctl enable --now docker
sudo usermod -aG docker ubuntu
exit
```

Vuelve a entrar con `ssh` para que el grupo `docker` tenga efecto y comprueba:

```bash
docker compose version
```

### 3.3 Zona horaria (opcional)

```bash
sudo timedatectl set-timezone America/Santiago
```

### 3.4 Memoria swap (recomendado, obligatorio en `t3.micro`)

```bash
sudo fallocate -l 2G /swapfile
sudo chmod 600 /swapfile
sudo mkswap /swapfile
sudo swapon /swapfile
echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab
free -h
```

---

## Paso 4 – Descargar el proyecto y configurarlo

### 4.1 Clonar el repositorio

Si el repositorio es público:

```bash
git clone https://github.com/sebaduocccc/proyecto-app-moviles.git
cd proyecto-app-moviles
```

Si es privado, usa un *Personal Access Token* de GitHub como contraseña al clonar por HTTPS (GitHub → Settings → Developer settings → Personal access tokens, con permiso de solo lectura al repositorio).

### 4.2 Crear el `.env` del servidor

```bash
cp .env.example .env
nano .env
```

Cambia **al menos** las contraseñas (no dejes `root` / `mastermartini` en un servidor público):

```dotenv
DB_ROOT_PASSWORD=una-clave-larga-y-distinta
DB_USER=mastermartini
DB_PASSWORD=otra-clave-larga-y-distinta
```

Las variables `S3_*` y `APP_*` no se usan en el servidor; puedes dejarlas como están.

---

## Paso 5 – Levantar el backend

Se levantan todos los servicios **excepto `s3`** (en la nube se usa el bucket real):

```bash
docker compose up -d --build db ms-usuarios ms-catalogo ms-suscripciones
```

La primera vez tarda varios minutos porque Maven descarga dependencias y compila los tres microservicios.

Comprueba que todo está arriba:

```bash
docker compose ps
docker compose logs -f ms-catalogo     # Ctrl+C para salir
```

Los contenedores tienen `restart: unless-stopped`, así que vuelven a arrancar solos si se reinicia la instancia.

### Probar desde tu computador

```bash
curl http://35.169.132.202:8081/api/usuarios
curl http://35.169.132.202:8082/api/recetas
curl http://35.169.132.202:8083/api/planes
```

Deben responder JSON con los datos iniciales (los carga el `DataSeeder` de cada microservicio). También puedes usar `Backend/requests.http` cambiando `localhost` por `35.169.132.202`.

Si no responde:

| Síntoma | Causa probable |
|---|---|
| `Connection timed out` | Falta abrir el puerto en el security group |
| `Connection refused` | El microservicio aún está arrancando o se cayó: revisa `docker compose logs ms-...` |
| El contenedor se reinicia una y otra vez | Falta memoria: crea la swap (paso 3.4) o usa `t3.small` |

---

## Paso 6 – Compilar la app apuntando a AWS

En **tu computador**, edita el `.env` de la raíz del proyecto (el mismo que usa Gradle):

```dotenv
APP_USUARIOS_URL=http://35.169.132.202:8081/
APP_CATALOGO_URL=http://35.169.132.202:8082/
APP_SUSCRIPCIONES_URL=http://35.169.132.202:8083/
APP_ARCHIVOS_URL=https://master-martini-bucket.s3.us-east-1.amazonaws.com/
```

Todas deben terminar en `/`.

Luego en Android Studio:

1. **File → Sync Project with Gradle Files** (las URLs se leen al sincronizar y quedan en `BuildConfig`).
2. **Build → Generate Signed App Bundle / APK → APK**, con el `.jks` del proyecto, variante `release`.
3. Instala el APK en el teléfono o emulador.

> La app permite HTTP sin cifrar (`network_security_config.xml` con `cleartextTrafficPermitted="true"`), por eso funciona con `http://35.169.132.202` sin dominio ni certificado.

> El `.env` está en `.gitignore`: cada integrante debe poner estas URLs en su propio `.env` antes de compilar.

---

## Paso 7 – Verificar de punta a punta

En la app instalada:

1. Iniciar sesión con un usuario del seeder (o registrarse) → prueba **ms-usuarios**.
2. Ver recetas y productos en Inicio y Catálogo → prueba **ms-catalogo**.
3. Ir a la pestaña **Mundo** → prueba la **API externa (TheMealDB)**.
4. Perfil → **Hazte PRO** → suscribirse → abrir una receta PRO → prueba **ms-suscripciones**.
5. Como admin: crear una receta con imagen y video → prueba la **subida a S3**.
   En la consola de S3 deben aparecer los archivos en las carpetas `imagenes/` y `videos/`.
6. Abrir esa receta y reproducir el video → prueba la **lectura desde S3**.

---

## Actualizar el backend después de un cambio

```bash
ssh -i mastermartini.pem ubuntu@35.169.132.202
cd proyecto-app-moviles
git pull
docker compose up -d --build db ms-usuarios ms-catalogo ms-suscripciones
```

Para ver los datos de la base de datos:

```bash
docker exec -it mastermartini-db mysql -u mastermartini -p
```

---

## Paso 8 – Apagar y borrar todo

Para **no gastar** mientras no se usa: EC2 → instancia → **Instance state → Stop**. La Elastic IP se mantiene (pero cobra un pequeño monto por hora mientras la instancia está detenida).

Para **borrar todo** al terminar la evaluación:

1. EC2 → instancia → **Terminate**.
2. EC2 → Elastic IPs → **Release Elastic IP address**.
3. EC2 → Security Groups → borrar `mastermartini-sg`.
4. S3 → bucket → **Empty** → luego **Delete**.
5. Revisar **Billing → Bills** que no queden cargos.

### Costo aproximado

| Recurso | Costo aproximado |
|---|---|
| EC2 `t3.small` encendida 24/7 | ~USD 15 al mes (us-east-1) |
| IP pública / Elastic IP | ~USD 3,6 al mes |
| Disco 20 GB gp3 | ~USD 2–3 al mes |
| S3 | centavos para unos pocos GB; la transferencia de video hacia internet se cobra por GB |

Con los créditos de la capa gratuita o de AWS Academy alcanza de sobra para la evaluación. Configura una alerta en **Billing → Budgets** (por ejemplo USD 10) para evitar sorpresas.

---

## Variante opcional: MySQL en Amazon RDS

Si se quiere separar la base de datos de la instancia (respaldo automático, no se pierde al terminar la EC2):

1. **RDS → Create database** → *Standard create* → MySQL 8.4 → plantilla *Free tier* → `db.t4g.micro`.
2. Usuario maestro y contraseña; **Public access: No**; mismo VPC que la EC2.
3. En **Connectivity → VPC security group**, permite el puerto **3306 solo desde el security group `mastermartini-sg`**.
4. Una vez creada, conéctate desde la EC2 y crea las tres bases (lo que hace `Backend/db/init.sh` en local):

   ```bash
   sudo apt install -y mysql-client
   mysql -h <endpoint-rds> -u admin -p
   ```
   ```sql
   CREATE DATABASE mm_usuarios CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   CREATE DATABASE mm_catalogo CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   CREATE DATABASE mm_suscripciones CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

5. En `docker-compose.yml` del servidor, cambia el `DB_URL` de cada microservicio a
   `jdbc:mysql://<endpoint-rds>:3306/mm_usuarios?serverTimezone=America/Santiago` (y su base correspondiente), pon las credenciales de RDS en `DB_USER` / `DB_PASSWORD`, y quita `depends_on: db`.
6. Levanta solo los microservicios:

   ```bash
   docker compose up -d --build ms-usuarios ms-catalogo ms-suscripciones
   ```

---

## Resumen de URLs en producción

| Componente | URL |
|---|---|
| ms-usuarios | `http://35.169.132.202:8081/api/usuarios`, `http://35.169.132.202:8081/api/auth` |
| ms-catalogo | `http://35.169.132.202:8082/api/recetas`, `http://35.169.132.202:8082/api/productos` |
| ms-suscripciones | `http://35.169.132.202:8083/api/planes`, `http://35.169.132.202:8083/api/suscripciones` |
| Archivos (S3) | `https://master-martini-bucket.s3.us-east-1.amazonaws.com/imagenes/...` y `/videos/...` |
| API externa | `https://www.themealdb.com/api/json/v1/1/` |
