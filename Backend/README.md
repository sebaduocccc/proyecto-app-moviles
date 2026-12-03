# Backend · Microservicios Master Martini

Tres microservicios en **Spring Boot** que guardan los datos de la app en **MySQL**. Cada uno tiene su propia base de datos.

| Microservicio | Puerto | Base de datos | Qué maneja |
|---|---|---|---|
| `ms-usuarios` | 8081 | `mm_usuarios` | Usuarios, registro e inicio de sesión |
| `ms-catalogo` | 8082 | `mm_catalogo` | Recetas y productos |
| `ms-suscripciones` | 8083 | `mm_suscripciones` | Planes y suscripciones PRO |

Las imágenes y los videos no pasan por los microservicios: la app los sube directamente a un bucket de **S3** y en la base de datos solo se guarda su dirección (ver [Archivos](#archivos-imágenes-y-videos)).

Cada microservicio está organizado por capas: `controller` (recibe las llamadas), `service` (lógica), `repository` (acceso a la base de datos), `model` (tablas), `dto` (datos que entran y salen) y `exception` (errores en formato JSON).

## Cómo levantarlo

**Requisito:** Docker (o Podman) con Docker Compose.

Desde la raíz del repositorio:

```bash
cp .env.example .env          # opcional: sin .env se usan los valores por defecto
docker compose up -d --build
```

Toda la configuración (contraseñas, usuario y nombres de las bases de datos, puertos y las direcciones que usa la app Android) está en el archivo `.env`. La plantilla con explicaciones es `.env.example`. El `.env` no se sube a git, así cada integrante puede tener sus propios valores.

Esto levanta MySQL, el S3 local y los tres microservicios. La primera vez se cargan los datos de prueba: usuarios, recetas y productos, y una suscripción PRO para `vixo01`. La receta "Pastel Crema" es PRO.

| Acción | Comando |
|---|---|
| Ver los logs de un servicio | `docker compose logs -f ms-usuarios` |
| Aplicar cambios de código | `docker compose up -d --build --force-recreate ms-usuarios` |
| Detener todo | `docker compose down` |
| Borrar todo, incluidos los datos | `docker compose down -v` |

Desde el emulador de Android se usan las direcciones `http://10.0.2.2:8081`, `http://10.0.2.2:8082` y `http://10.0.2.2:8083`, y el bucket en `http://10.0.2.2:9090/mastermartini/`.

En `requests.http` hay una llamada de ejemplo para cada endpoint.

## Endpoints

### ms-usuarios (`http://localhost:8081`)

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/api/auth/login` | Inicia sesión con correo y contraseña |
| `GET` | `/api/usuarios` | Lista todos los usuarios |
| `GET` | `/api/usuarios/{id}` | Obtiene un usuario |
| `GET` | `/api/usuarios/disponibilidad?email=&username=&excluirId=` | Indica si un correo o nombre de usuario están libres |
| `POST` | `/api/usuarios` | Registra un usuario |
| `PUT` | `/api/usuarios/{id}` | Actualiza un usuario (la contraseña es opcional) |
| `DELETE` | `/api/usuarios/{id}` | Elimina un usuario |

### ms-catalogo (`http://localhost:8082`)

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/recetas` | Lista las recetas (o solo algunas con `?ids=1,2`). Las recetas PRO vienen con `"esPro": true` |
| `GET` | `/api/recetas/{id}` | Obtiene una receta |
| `POST` | `/api/recetas` | Crea una receta |
| `PUT` | `/api/recetas/{id}` | Actualiza una receta |
| `DELETE` | `/api/recetas/{id}` | Elimina una receta (y la quita de los productos) |
| `GET` | `/api/productos` | Lista los productos |
| `GET` | `/api/productos/{id}` | Obtiene un producto |
| `GET` | `/api/productos/{id}/recetas` | Recetas en las que se usa un producto |
| `POST` | `/api/productos` | Crea un producto |
| `PUT` | `/api/productos/{id}` | Actualiza un producto |
| `DELETE` | `/api/productos/{id}` | Elimina un producto |

### ms-suscripciones (`http://localhost:8083`)

Un usuario es PRO si tiene una suscripción con `"activa": true`, es decir, en estado `ACTIVA` y sin vencer. Cada usuario tiene una sola suscripción; si se cancela o vence, puede volver a suscribirse.

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/planes` | Lista los planes: `MENSUAL` ($3.990, 1 mes) y `ANUAL` ($39.990, 12 meses) |
| `GET` | `/api/suscripciones` | Lista todas las suscripciones |
| `GET` | `/api/suscripciones/{id}` | Obtiene una suscripción |
| `GET` | `/api/suscripciones/usuario/{usuarioId}` | Suscripción de un usuario (`404` si nunca se ha suscrito) |
| `POST` | `/api/suscripciones` | Suscribe a un usuario a un plan (`409` si ya es PRO) |
| `PUT` | `/api/suscripciones/{id}/cancelar` | Cancela la suscripción y quita el acceso PRO |
| `DELETE` | `/api/suscripciones/{id}` | Elimina una suscripción |

## Archivos (imágenes y videos)

La app sube cada archivo con un `PUT` directo al bucket y guarda la dirección resultante en el microservicio (`imageUri` o `videoUrl`). Cada archivo recibe un nombre aleatorio, por ejemplo `videos/3f9a…c1.mp4`. Los videos pueden pesar como máximo **1 GB** (lo controla la app).

El bucket es **público para leer y para subir**: es una simplificación del prototipo, no se usan credenciales. Como nadie tiene permiso para borrar, los archivos reemplazados quedan guardados.

| Entorno | Bucket | `APP_ARCHIVOS_URL` en el `.env` |
|---|---|---|
| Desarrollo | S3Mock, un S3 local que levanta Docker Compose (puerto 9090) | `http://10.0.2.2:9090/mastermartini/` |
| Producción | Bucket de AWS S3 | `https://<bucket>.s3.<region>.amazonaws.com/` |

### Crear el bucket en AWS

1. En la consola de S3, crea un bucket (por ejemplo `mastermartini-archivos` en `sa-east-1`).
2. En **Permisos → Bloquear acceso público**, desactiva el bloqueo.
3. En **Permisos → Política del bucket**, pega esta política (cambia el nombre del bucket):

   ```json
   {
     "Version": "2012-10-17",
     "Statement": [
       {
         "Sid": "LeerYSubirPublico",
         "Effect": "Allow",
         "Principal": "*",
         "Action": ["s3:GetObject", "s3:PutObject"],
         "Resource": "arn:aws:s3:::mastermartini-archivos/*"
       }
     ]
   }
   ```

4. En el `.env`, cambia `APP_ARCHIVOS_URL=https://mastermartini-archivos.s3.sa-east-1.amazonaws.com/`, haz Sync de Gradle y vuelve a compilar la app.

> **Advertencia:** con esta política cualquier persona puede subir archivos al bucket y el costo lo paga la cuenta. Sirve para el prototipo; en producción real la subida debería hacerse con enlaces firmados que entregue el backend.

## Respuestas de error

Todos los errores vuelven con el mismo formato:

```json
{
  "status": 400,
  "mensaje": "Hay datos inválidos",
  "errores": { "email": "El correo no es válido" }
}
```

| Código | Cuándo |
|---|---|
| `400` | Datos inválidos (se indica el error de cada campo) |
| `401` | Correo o contraseña incorrectos |
| `404` | El registro no existe |
| `409` | El correo o nombre de usuario ya están en uso, o el usuario ya es PRO |

## Seguridad básica

- Las contraseñas se guardan cifradas con **BCrypt** y nunca se devuelven en las respuestas.
- Todos los datos que llegan se validan antes de guardarse.
- MySQL solo acepta conexiones desde el mismo computador.
