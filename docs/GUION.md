# Guion de presentación · Master Martini App

**Equipo 4** · Ignacio Ponce · Sebastián Saavedra · Cristóbal Spínola
**Duración estimada:** 10 a 12 minutos

---

## Antes de empezar (checklist)

- [ ] Emulador abierto y la app instalada con la última versión de `main`.
- [ ] Datos de la app borrados (*Ajustes → Apps → Master Martini → Almacenamiento → Borrar datos*) para partir con los usuarios de prueba.
- [ ] Una imagen cargada en la galería del emulador (arrastrarla a la ventana) para la foto de perfil.
- [ ] README y tablero Kanban abiertos en el navegador.
- [ ] Usuarios a mano: `admin@mastermartini.cl` / `admin` y `vicentito@gmail.com` / `vicenteDios`.

---

## 1. Contexto: el cliente y su problema (≈ 1,5 min)

**Habla: Sebastián**

> "Nuestro cliente es **Master Martini Chile**, una empresa que vende insumos para panaderías, pastelerías, chocolaterías, heladerías y otros negocios gastronómicos."

> "Hoy, para enseñar a usar sus productos, el equipo de marketing graba videos y los manda por **WhatsApp** o los sube a **YouTube**. Pero no tienen un canal propio, el contenido se pierde y no saben bien quiénes son sus clientes ni qué les interesa."

> "Además, muchos de sus clientes son **emprendedores mayores de 50 años**, que no necesariamente se manejan bien con la tecnología."

**Idea clave para cerrar:** Master Martini necesita un lugar propio para entregar contenido de valor a sus clientes y, a la vez, conocerlos mejor.

---

## 2. Nuestra solución y por qué (≈ 2 min)

**Habla: Sebastián**

> "Nuestra propuesta es una **app móvil** que junta en un solo lugar las recetas, los videos técnicos y el catálogo de productos de Master Martini."

Explicar cada decisión respondiendo **qué hicimos → por qué**:

| Qué hicimos | Por qué |
|---|---|
| **Recetas con video y pasos** | Es el contenido que hoy se pierde en WhatsApp. Ahora queda ordenado y siempre disponible. |
| **Catálogo conectado con recetas** | Cada producto muestra en qué recetas se usa. Así el cliente aprende y, al mismo tiempo, conoce los insumos de la marca. |
| **Registro de usuarios** | Para que Master Martini sepa quiénes son sus clientes y pueda contactarlos después. |
| **Panel de administración** | Pensado para el equipo de marketing: pueden ver y gestionar a los usuarios registrados. |
| **Diseño simple** | Botones grandes, textos claros y mensajes de error que explican qué corregir, pensando en usuarios con poca experiencia digital. |

> "Esto es un **primer prototipo**: nos enfocamos en la base de la app. Funciones como cursos o una encuesta de intereses quedan para la siguiente etapa."

---

## 3. Demo en vivo (≈ 5 min)

Cada integrante muestra la parte que desarrolló.

### 3.1 Inicio de sesión y registro (Sebastián)

1. Intentar entrar con un correo mal escrito → **mostrar el mensaje en rojo bajo el campo**.
2. Intentar entrar con una contraseña incorrecta → **el formulario se sacude** y aparece el aviso "Correo o contraseña incorrectos".
3. Ir a **Regístrate** y tocar "Registrarse" con el formulario vacío → **todos los campos muestran su error**.
4. Mostrar el calendario de **fecha de nacimiento**.
5. Volver e iniciar sesión con `vicentito@gmail.com`.

> "Las validaciones no están en las pantallas, sino en una clase aparte (`FormValidator`). Así las reutilizamos en todos los formularios."

### 3.2 Inicio y catálogo (Ignacio)

1. Mostrar el **inicio**: listado de recetas, buscador y categorías.
2. Abrir una receta → ingredientes, tiempo, pasos y **video**.
3. Ir al **Catálogo** con la barra inferior y buscar un producto.
4. Abrir un producto → mostrar las **recetas relacionadas** y entrar a una.

> "Esto conecta directo con lo que pide el cliente: que el contenido sirva para difundir sus productos."

### 3.3 Perfil y roles (Cristóbal)

1. Ir a **Perfil** → mostrar los datos del usuario.
2. **Editar perfil** → cambiar la foto **desde la galería** (recurso nativo) y guardar.
3. **Cerrar sesión**.
4. Entrar como `admin@mastermartini.cl` → mostrar que **solo el administrador** ve el botón "Panel de administración".

### 3.4 Panel de administración (Sebastián)

1. Abrir el panel → listado de usuarios con su rol.
2. **Buscar** un usuario.
3. **Crear** un usuario nuevo (mostrar las validaciones de nuevo).
4. **Editar** ese usuario y cambiarle el rol.
5. **Eliminarlo** → confirmar en el diálogo y ver cómo desaparece la tarjeta con animación.
6. Mostrar que el admin **no puede eliminarse a sí mismo** ni cambiarse el rol.

> "Este panel representa al equipo de marketing gestionando a sus clientes."

---

## 4. Cómo está construida (≈ 1,5 min)

**Habla: Ignacio**

- **Arquitectura MVVM:** cada pantalla está separada en lo que se ve (pantalla), la lógica (ViewModel) y los datos (repositorio). Mostrar el árbol de carpetas en el README.
- **Persistencia local con Room:** los usuarios se guardan en el teléfono y no se pierden al cerrar la app. La primera vez se cargan usuarios de prueba desde un archivo JSON. La app recuerda la sesión.
- **Animaciones:** errores que aparecen suavemente, botón con indicador de carga, sacudón del login y tarjetas animadas en el panel.
- **Recursos nativos:** galería de fotos para el perfil. _[Completar con el segundo recurso si se agrega antes de la entrega]_

---

## 5. Trabajo en equipo (≈ 1 min)

**Habla: Cristóbal**

- Organizamos las tareas en un **tablero Kanban en GitHub Projects**. _(Mostrar el tablero.)_
- Cada funcionalidad se desarrolló en **su propia rama** (por ejemplo `feat/12-home-screen`, `feat/06-videos`) y se unió a `main` con **pull requests**.
- Repartimos el trabajo así:
  - **Ignacio:** inicio y catálogo.
  - **Sebastián:** usuarios, inicio de sesión, registro y administración.
  - **Cristóbal:** perfiles de usuario y roles.

---

## 6. Próximos pasos y cierre (≈ 1 min)

**Habla: Sebastián**

> "Como es un primer prototipo, dejamos para la siguiente etapa:"

- Sección de **cursos** de especialidad.
- Pedir **datos del negocio** en el registro (tipo y tamaño de negocio, intereses) para que marketing pueda segmentar a sus clientes.
- Mejoras de **accesibilidad**: textos más grandes y mayor contraste.
- A futuro, conectar la app con la **plataforma web** de Master Martini.

> "En resumen, nuestra app le da a Master Martini un canal propio para entregar contenido de valor, mostrar sus productos y conocer mejor a sus clientes. Muchas gracias, ¿tienen alguna pregunta?"

---

## Posibles preguntas del profesor

| Pregunta | Respuesta corta |
|---|---|
| ¿Dónde están las validaciones? | En `validation/FormValidator.kt`. Los ViewModels las usan y las pantallas solo muestran el resultado. |
| ¿Cómo guardan los datos? | Con Room, una base de datos local. Se puede ver en Android Studio con *App Inspection → Database Inspector*. |
| ¿Por qué MVVM? | Separa la pantalla de la lógica: es más ordenado, más fácil de mantener y permite trabajar en paralelo. |
| ¿Las contraseñas están seguras? | En este prototipo se guardan sin cifrar porque son datos ficticios. En una versión real se cifrarían. |
| ¿Por qué no hay cursos todavía? | Es un primer prototipo; priorizamos la base (usuarios, contenido y catálogo) y los cursos quedan para la siguiente entrega. |
