# Gestor de Torneos

![Tests](https://github.com/Maaxii00/gestor-torneos/actions/workflows/tests.yml/badge.svg)

Aplicación web para organizar ligas de videojuegos (pensada para League of Legends): registro de usuarios, creación de equipos, inscripción en torneos, generación automática del calendario, registro de resultados, clasificación en tiempo real con desempates y series de desempate cuando ningún criterio separa a los empatados.

**Back:** Java 21 · Spring Boot 4 · Spring Security + JWT en cookie HttpOnly · Spring Data JPA · MySQL 8 · Maven · JUnit + Mockito

**Front:** Angular 22 · TypeScript · SCSS · Vitest

**CI:** GitHub Actions (tests del back y del front en cada push)

**Estado:** en desarrollo activo (ver [Hoja de ruta](#hoja-de-ruta))

---

## Funcionalidades

### Implementado
- ✅ **Usuarios y sesión segura:** registro y login con **JWT** guardado en una cookie **HttpOnly** (JavaScript no puede leerla), protección **CSRF** y contraseñas cifradas con **BCrypt**. El servidor no guarda sesiones (*stateless*).
- ✅ **Equipos:** creación con nombre y *tag* (2–5 caracteres). Cada equipo tiene un **escudo generado a partir de su tag**.
- ✅ **Torneos:** creación con formato a elegir (`LIGA_RAPIDA` al mejor de 1, `LIGA_CLASICA` al mejor de 3).
- ✅ **Inscripciones** de equipos en torneos abiertos.
- ✅ **Generación automática del calendario:** liga "todos contra todos" repartida en jornadas.
- ✅ **Resultados por series:** cada enfrentamiento es una serie al mejor de N partidas. Solo el organizador del torneo puede registrar resultados.
- ✅ **Clasificación con desempates:** cadena de criterios inspirada en el reglamento de la LEC —enfrentamiento directo, diferencia de partidas en el directo, diferencia global y *Strength of Victory*— con **resolución recursiva de empates múltiples**: cuando un criterio separa a un equipo del grupo, el desempate se reinicia entre los que quedan.
- ✅ **Series de desempate:** si ningún criterio rompe el empate, el organizador puede organizar series extra (Bo1, Bo3 o Bo5) entre los empatados. El torneo no se puede cerrar mientras queden empates o series pendientes.
- ✅ **Clasificación enriquecida:** % de victorias y **forma** de cada equipo (resultado de sus últimas 5 series).
- ✅ **Interfaz web** en Angular adaptada a móvil: lista de torneos, detalle con clasificación y calendario, panel del organizador (iniciar, registrar resultados, desempatar y finalizar) y gestión de tus equipos.
- ✅ **Gestión de errores centralizada:** respuestas claras para recurso no encontrado, conflicto, operación no permitida o credenciales inválidas, sin filtrar detalles internos.
- ✅ **81 pruebas automáticas:** 45 en el back (generador de liga, clasificación, desempates, forma, series e inscripciones) y 36 en el front (componentes, sesión, interceptor, pipes y validadores).

### Hoja de ruta
- ⬜ Subida de **logos** de equipo.
- ⬜ **Jugadores** y página de cada equipo con su plantilla.
- ⬜ Despliegue en producción (Docker, migraciones con Flyway, HTTPS y CSP).
- ⬜ Formato **suizo** (ya modelado, pendiente de implementar).
- ⬜ Fases **eliminatorias** (playoffs) tras la liga.
- ⬜ Estadísticas de jugador (KDA, DPM, K/P) con datos de la API de Riot.

---

## Cómo ejecutarlo

### Requisitos
- Java 21
- MySQL 8 en marcha
- Node.js 22 o superior (para el front)

### 1. Crear la base de datos
```sql
CREATE DATABASE gestor_torneos;
```
Las tablas se crean solas al arrancar (Hibernate `ddl-auto=update`).

### 2. Configurar las variables de entorno
La contraseña de la base de datos y la clave para firmar los tokens **no están en el código**: se leen de variables de entorno.

| Variable | Qué es |
|---|---|
| `DB_PASSWORD` | Contraseña del usuario `root` de MySQL |
| `JWT_SECRET` | Clave secreta para firmar los tokens (una cadena larga y aleatoria) |

En PowerShell (Windows):
```powershell
$env:DB_PASSWORD="tu_contraseña"
$env:JWT_SECRET="una_clave_larga_y_aleatoria_de_al_menos_32_caracteres"
```

### 3. Arrancar el back
```bash
./mvnw spring-boot:run
```
La API queda disponible en `http://localhost:8080`.

### 4. Arrancar el front
```bash
cd frontend
npm install
npx ng serve
```
La web queda en `http://localhost:4200`. El servidor de Angular reenvía las peticiones a `/api` al back (`proxy.conf.json`), así que para el navegador todo sale del mismo sitio y las cookies funcionan sin configurar CORS.

### Ejecutar los tests
```bash
./mvnw test                          # back: usa H2 en memoria, no necesita MySQL
cd frontend && npx ng test --watch=false   # front
```

### Documentación de la API

Con el back arrancado, la documentación interactiva está en
[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html).

Para probar los endpoints protegidos haz login desde Swagger (`POST /api/auth/login`):
el navegador guarda la cookie de sesión y la envía sola en las siguientes peticiones.

---

## Seguridad

- El JWT viaja en una cookie **HttpOnly, Secure y SameSite=Lax**: JavaScript no puede leerla, así que un ataque XSS no puede robar la sesión.
- Las peticiones que modifican datos (POST, PUT, PATCH, DELETE) llevan además un **token CSRF**: el back lo deja en la cookie `XSRF-TOKEN` y Angular lo reenvía en la cabecera `X-XSRF-TOKEN`. Otra web no puede leer esa cookie, así que no puede falsificar peticiones en tu nombre.
- El front no guarda nada en `localStorage`. Para saber quién eres llama a `GET /api/auth/yo`.
- El login responde con el mismo mensaje si el email no existe o si la contraseña es incorrecta, para no revelar qué emails están registrados.
- Las respuestas públicas no incluyen emails de usuarios.

---

## Endpoints

🔓 = público · 🔒 = requiere sesión

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/usuarios` | 🔓 | Registrar usuario |
| POST | `/api/auth/login` | 🔓 | Iniciar sesión (deja la cookie de sesión) |
| POST | `/api/auth/logout` | 🔓 | Cerrar sesión (borra la cookie) |
| GET | `/api/auth/yo` | 🔒 | Datos del usuario con sesión iniciada |
| POST | `/api/equipos` | 🔒 | Crear equipo |
| GET | `/api/equipos` | 🔓 | Listar equipos |
| GET | `/api/equipos/mios` | 🔒 | Equipos de los que eres capitán |
| GET | `/api/equipos/{id}` | 🔓 | Ver un equipo |
| GET | `/api/equipos/tag/{tag}` | 🔓 | Buscar equipo por tag |
| POST | `/api/torneos` | 🔒 | Crear torneo |
| GET | `/api/torneos` | 🔓 | Listar torneos |
| GET | `/api/torneos/{id}` | 🔓 | Ver un torneo |
| POST | `/api/inscripciones` | 🔒 | Inscribir un equipo en un torneo |
| GET | `/api/torneos/{id}/inscripciones` | 🔓 | Equipos inscritos en un torneo |
| POST | `/api/torneos/{id}/iniciar` | 🔒 | Iniciar el torneo y generar el calendario (solo el organizador) |
| GET | `/api/torneos/{id}/calendario` | 🔓 | Jornadas y series del torneo |
| POST | `/api/series/{id}/partidos` | 🔒 | Registrar el ganador de una partida (solo el organizador) |
| GET | `/api/torneos/{id}/clasificacion` | 🔓 | Clasificación con % de victorias y forma |
| POST | `/api/torneos/{id}/desempates` | 🔒 | Organiza series de desempate entre equipos empatados (solo el organizador) |
| POST | `/api/torneos/{id}/finalizar` | 🔒 | Cierra el torneo (solo el organizador, sin series pendientes ni empates) |

---

## Ejemplo de uso

**1. Registrarse**
```http
POST /api/usuarios
Content-Type: application/json

{ "email": "maxi@ejemplo.com", "password": "contraseña123", "nombre": "Maxi" }
```

**2. Iniciar sesión** → la respuesta trae tus datos y una cookie `token` (HttpOnly)
```http
POST /api/auth/login
Content-Type: application/json

{ "email": "maxi@ejemplo.com", "password": "contraseña123" }
```

**3. Crear un torneo** (el navegador envía la cookie solo; Angular añade la cabecera CSRF)
```http
POST /api/torneos
Cookie: token=<jwt>; XSRF-TOKEN=<csrf>
X-XSRF-TOKEN: <csrf>
Content-Type: application/json

{ "nombre": "Liga de Otoño", "formato": "LIGA_CLASICA" }
```

**4. Crear equipos e inscribirlos**
```http
POST /api/equipos
{ "nombre": "Los Invocadores", "tag": "INV" }

POST /api/inscripciones
{ "torneoId": 1, "equipoId": 1 }
```

**5. Iniciar el torneo** → se genera el calendario de jornadas
```http
POST /api/torneos/1/iniciar
```

**6. Registrar resultados y consultar la clasificación**
```http
POST /api/series/1/partidos
{ "ganadorId": 1 }

GET /api/torneos/1/clasificacion
```

**7. Si hay un empate que ningún criterio rompe** → series de desempate al Bo3
```http
POST /api/torneos/1/desempates
{ "victoriasParaGanar": 2 }
```

**8. Cerrar el torneo**
```http
POST /api/torneos/1/finalizar
```

---

## Estructura del proyecto
```
src/main/java/com/maxi/gestortorneos/   # Back (Spring Boot)
├── controller/     # Endpoints REST
├── service/        # Lógica de negocio
├── repository/     # Acceso a datos (Spring Data JPA)
├── model/          # Entidades: Torneo, Equipo, Serie, Partido...
├── dto/            # Objetos de entrada y salida de la API
├── generador/      # Generación del calendario de liga
├── clasificacion/  # Clasificación y forma de los equipos
│   └── desempate/  # Criterios de desempate y resolutor
├── security/       # JWT, cookie de sesión y CSRF
├── config/         # Spring Security, CORS y Swagger
└── exception/      # Errores personalizados y manejador global

frontend/src/app/                       # Front (Angular)
├── auth/           # Login y registro
├── torneos/        # Lista, detalle, creación y calendario
├── equipos/        # Mis equipos
├── compartido/     # Componentes reutilizables (escudo)
├── services/       # Llamadas a la API
├── interceptors/   # Gestión de la sesión caducada
├── guards/         # Rutas que requieren sesión
├── pipes/          # Formato, estado y % de victorias
└── models/         # Tipos de los datos de la API
```

---

## Autor
**Maximiliano González Segura** · Desarrollador backend Java y Python · [GitHub](https://github.com/Maaxii00)
