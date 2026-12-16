# Gestor de Torneos

![Tests](https://github.com/Maaxii00/gestor-torneos/actions/workflows/tests.yml/badge.svg)

API REST para organizar torneos de videojuegos: registro de usuarios, creación de equipos, inscripción en torneos, generación automática del calendario de liga, registro de resultados y clasificación en tiempo real.

**Stack:** Java 21 · Spring Boot 4 · Spring Security + JWT · Spring Data JPA · MySQL 8 · Maven · JUnit

**Estado:** en desarrollo activo (ver [Hoja de ruta](#hoja-de-ruta))

---

## Funcionalidades

### Implementado
- ✅ **Usuarios y autenticación:** registro y login con **JWT**; contraseñas cifradas con **BCrypt**; API sin sesiones (*stateless*).
- ✅ **Equipos:** creación con nombre y *tag* (2–5 caracteres), búsqueda por id o por tag.
- ✅ **Torneos:** creación con formato a elegir (`LIGA_RAPIDA` al mejor de 1, `LIGA_CLASICA` al mejor de 3).
- ✅ **Inscripciones** de equipos en torneos.
- ✅ **Generación automática del calendario:** liga "todos contra todos" repartida en jornadas.
- ✅ **Resultados por series:** cada enfrentamiento es una serie al mejor de N partidas; solo el organizador del torneo puede registrar resultados.
- ✅ **Clasificación con desempates:** cadena de criterios inspirada en el reglamento de la LEC —enfrentamiento directo, diferencia de partidas en el directo, diferencia global y *Strength of Victory*— con **resolución recursiva de empates múltiples**: cuando un criterio separa a un equipo del grupo, el desempate se reinicia entre los que quedan. Los empates que ningún criterio rompe se marcan como tales en la respuesta.
- ✅ **Gestión de errores centralizada:** respuestas claras para recurso no encontrado, conflicto, operación no permitida o credenciales inválidas.
- ✅ **42 pruebas automáticas** en el back (generador de liga, clasificación, desempates, series e inscripciones) y **31** en el front (componentes, sesión, interceptor, pipes y validadores).
### Hoja de ruta
- ⬜ Formato **suizo** (ya modelado, pendiente de implementar).
- ⬜ Fases **eliminatorias** (playoffs) tras la liga.
- ⬜ Estadísticas de jugador (KDA, DPM, K/P) con datos de la API de Riot.
- ⬜ Interfaz web.

---

## Cómo ejecutarlo

### Requisitos
- Java 21
- MySQL 8 en marcha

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

### 3. Arrancar la API
```bash
./mvnw spring-boot:run
```
La API queda disponible en `http://localhost:8080`.

### Ejecutar los tests
```bash
./mvnw test
```
No hace falta MySQL ni configurar nada: los tests usan una base de datos H2 en memoria.

### Documentación de la API

Con la aplicación arrancada, la documentación interactiva está en
[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html).

Para probar los endpoints protegidos haz login desde Swagger (`POST /api/auth/login`):
el navegador guarda la cookie de sesión y la envía sola en las siguientes peticiones.
---


## Endpoints

🔓 = público · 🔒 = requiere sesión

### Cómo funciona la sesión

- El JWT viaja en una cookie **HttpOnly, Secure y SameSite=Lax**: JavaScript no puede leerla, así que un ataque XSS no puede robar la sesión.
- Las peticiones que modifican datos (POST, PUT, PATCH, DELETE) llevan además un **token CSRF**: el back lo deja en la cookie `XSRF-TOKEN` y Angular lo reenvía en la cabecera `X-XSRF-TOKEN`. Otra web no puede leer esa cookie, así que no puede falsificar peticiones en tu nombre.
- El front no guarda nada en `localStorage`. Para saber quién eres llama a `GET /api/auth/yo`.

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/usuarios` | 🔓 | Registrar usuario |
| POST | `/api/auth/login` | 🔓 | Iniciar sesión (deja la cookie de sesión) |
| POST | `/api/auth/logout` | 🔓 | Cerrar sesión (borra la cookie) |
| GET | `/api/auth/yo` | 🔒 | Datos del usuario con sesión iniciada |
| GET | `/api/equipos/mios` | 🔒 | Equipos de los que eres capitán |
| POST | `/api/equipos` | 🔒 | Crear equipo |
| GET | `/api/equipos` | 🔓 | Listar equipos |
| GET | `/api/equipos/{id}` | 🔓 | Ver un equipo |
| GET | `/api/equipos/tag/{tag}` | 🔓 | Buscar equipo por tag |
| POST | `/api/torneos` | 🔒 | Crear torneo |
| GET | `/api/torneos` | 🔓 | Listar torneos |
| GET | `/api/torneos/{id}` | 🔓 | Ver un torneo |
| POST | `/api/inscripciones` | 🔒 | Inscribir un equipo en un torneo |
| GET | `/api/torneos/{id}/inscripciones` | 🔓 | Equipos inscritos en un torneo |
| POST | `/api/torneos/{id}/iniciar` | 🔒 | Iniciar el torneo y generar el calendario (solo el organizador) |
| POST | `/api/series/{id}/partidos` | 🔒 | Registrar el ganador de una partida (solo el organizador) |
| GET | `/api/torneos/{id}/clasificacion` | 🔓 | Clasificación del torneo |
| POST | `/api/torneos/{torneoId}/finalizar` | 🔒 | Cierra el torneo (solo el organizador, sin series pendientes) |
| POST | `/api/torneos/{torneoId}/desempates` | 🔒 | Organiza series de desempate entre equipos empatados (solo el organizador) |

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

---

## Estructura del proyecto
```
src/main/java/com/maxi/gestortorneos/
├── controller/     # Endpoints REST
├── service/        # Lógica de negocio
├── repository/     # Acceso a datos (Spring Data JPA)
├── model/          # Entidades: Torneo, Equipo, Serie, Partido...
├── dto/            # Objetos de entrada y salida de la API
├── generador/      # Generación del calendario de liga
├── clasificacion/  # Cálculo de la clasificación
│   └── desempate/  # Criterios de desempate y resolutor
├── security/       # Filtro y servicio JWT
├── config/         # Configuración de Spring Security
└── exception/      # Errores personalizados y manejador global
```

---

## Autor
**Maximiliano González Segura** · Desarrollador backend Java y Python · [GitHub](https://github.com/Maaxii00)
