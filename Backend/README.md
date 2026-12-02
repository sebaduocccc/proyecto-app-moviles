# Backend · Microservicios Master Martini

Dos microservicios en **Spring Boot** que guardan los datos de la app en **MySQL**. Cada uno tiene su propia base de datos.

| Microservicio | Puerto | Base de datos | Qué maneja |
|---|---|---|---|
| `ms-usuarios` | 8081 | `mm_usuarios` | Usuarios, registro e inicio de sesión |
| `ms-catalogo` | 8082 | `mm_catalogo` | Recetas y productos |

Cada microservicio está organizado por capas: `controller` (recibe las llamadas), `service` (lógica), `repository` (acceso a la base de datos), `model` (tablas), `dto` (datos que entran y salen) y `exception` (errores en formato JSON).

## Cómo levantarlo

**Requisito:** Docker (o Podman) con Docker Compose.

Desde la raíz del repositorio:

```bash
cp .env.example .env          # opcional: sin .env se usan los valores por defecto
docker compose up -d --build
```

Toda la configuración (contraseñas, usuario y nombres de las bases de datos, puertos y las direcciones que usa la app Android) está en el archivo `.env`. La plantilla con explicaciones es `.env.example`. El `.env` no se sube a git, así cada integrante puede tener sus propios valores.

Esto levanta MySQL y los dos microservicios. La primera vez se cargan los usuarios, recetas y productos de prueba.

| Acción | Comando |
|---|---|
| Ver los logs de un servicio | `docker compose logs -f ms-usuarios` |
| Aplicar cambios de código | `docker compose up -d --build --force-recreate ms-usuarios` |
| Detener todo | `docker compose down` |
| Borrar todo, incluidos los datos | `docker compose down -v` |

Desde el emulador de Android se usan las direcciones `http://10.0.2.2:8081` y `http://10.0.2.2:8082`.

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
| `GET` | `/api/recetas` | Lista las recetas (o solo algunas con `?ids=1,2`) |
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
| `409` | El correo o nombre de usuario ya están en uso |

## Seguridad básica

- Las contraseñas se guardan cifradas con **BCrypt** y nunca se devuelven en las respuestas.
- Todos los datos que llegan se validan antes de guardarse.
- MySQL solo acepta conexiones desde el mismo computador.
