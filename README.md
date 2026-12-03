# Master Martini

App Android de recetas de repostería con productos Master Martini, suscripción PRO y videos de cada receta.
DSY1105 – Desarrollo de Aplicaciones Móviles · Duoc UC · Equipo 4 · Sección 004D

## 1. Integrantes

- Ignacio Ponce
- Sebastián Saavedra
- Cristóbal Spínola

## 2. Funcionalidades

- Inicio de sesión, registro y modo invitado.
- Recetas y catálogo de productos con buscador.
- Recetas **PRO**: solo se ven completas con suscripción (planes mensual y anual).
- Video de cada receta, reproducido con ExoPlayer desde un bucket S3.
- Perfil editable con foto.
- **Postres del mundo**: recetas de otros países desde la API externa TheMealDB.
- Panel de administración: CRUD de usuarios, recetas (con imagen, video y marca PRO) y productos.

## 3. Arquitectura

| Parte | Tecnología |
|---|---|
| App (`App/`) | Kotlin, Jetpack Compose, MVVM, Retrofit, ExoPlayer |
| Microservicios (`Backend/`) | Spring Boot 4, Java 17, MySQL 8.4 (una base por microservicio) |
| Archivos | AWS S3 (S3Mock en local) |
| Nube | EC2 con Docker Compose + bucket S3 |
| Pruebas | JUnit 4, MockK, Kover: 168 pruebas y 99 % de cobertura de la lógica |

## 4. Endpoints

**ms-usuarios** (`:8081`)

| Método | Ruta |
|---|---|
| POST | `/api/auth/login` |
| GET · POST | `/api/usuarios` |
| GET · PUT · DELETE | `/api/usuarios/{id}` |
| GET | `/api/usuarios/disponibilidad` |

**ms-catalogo** (`:8082`)

| Método | Ruta |
|---|---|
| GET · POST | `/api/recetas` |
| GET · PUT · DELETE | `/api/recetas/{id}` |
| GET · POST | `/api/productos` |
| GET · PUT · DELETE | `/api/productos/{id}` |
| GET | `/api/productos/{id}/recetas` |

**ms-suscripciones** (`:8083`)

| Método | Ruta |
|---|---|
| GET | `/api/planes` |
| GET · POST | `/api/suscripciones` |
| GET · DELETE | `/api/suscripciones/{id}` |
| GET | `/api/suscripciones/usuario/{usuarioId}` |
| PUT | `/api/suscripciones/{id}/cancelar` |

**API externa – [TheMealDB](https://www.themealdb.com/api.php)** (`https://www.themealdb.com/api/json/v1/1/`)

| Método | Ruta | Uso |
|---|---|---|
| GET | `filter.php?c=Dessert` | Lista de postres |
| GET | `lookup.php?i={id}` | Detalle del postre |

**Archivos – S3:** `PUT` y `GET` en `https://master-martini-bucket.s3.us-east-1.amazonaws.com/{imagenes|videos}/{archivo}`.

Más detalle y ejemplos en [`Backend/README.md`](Backend/README.md) y [`Backend/requests.http`](Backend/requests.http).

## 5. Pasos para ejecutar

**Opción A – contra AWS (ya desplegado)**

1. Instalar `App/app/release/app-release.apk` en un teléfono o emulador.
2. Ingresar con `admin@mastermartini.cl` / `admin` (administrador) o `vicentito@gmail.com` / `vicenteDios` (usuario PRO).

**Opción B – en local**

```bash
cp .env.example .env
docker compose up -d --build        # MySQL, 3 microservicios y S3Mock
```

1. Abrir `App/` en Android Studio, hacer *Sync Gradle* y ejecutar en el emulador. Las URLs se leen del `.env`.
2. Pruebas unitarias: `cd App && ./gradlew :app:testDebugUnitTest :app:koverVerifyDebug`.

**APK firmado:** *Build → Generate Signed App Bundle or APK → APK* con `App/keystore/mastermartini.jks` (alias `mastermartini`), variante `release`.

## 6. APK firmado y llave

- Llave: [`App/keystore/mastermartini.jks`](App/keystore/mastermartini.jks)
- APK: [`App/app/release/app-release.apk`](App/app/release/app-release.apk)

![APK firmado](screens/signedapk.png)

## Planificación

- GitHub Projects
- GitHub: commits de cada integrante en la app y los microservicios.
