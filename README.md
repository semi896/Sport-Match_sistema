# Sport Match

Plataforma web para **encontrar, publicar y unirse a actividades deportivas** en Lima. Los jugadores buscan partidos según deporte, nivel y distrito, y los organizadores publican eventos y gestionan a sus participantes.

Proyecto del curso **Arquitectura de Aplicaciones Web (1ASI0705)** – UPC, ciclo 2026-20, Grupo 01.

## Integrantes

- Baldeón Trigo, Diego Alejandro Arturo
- Achulla Canales, Fabian Mathias
- Rojas Alderete, Ronel Wilfredo
- Pariona Robles, Adrian Steven
- Rodríguez Mendoza, Luis Antonio de Jesús

## Estructura del repositorio

```
Sport-Match_sistema/
├── Frontend/     # Aplicación Angular 21 + Angular Material
├── Sportmatch/   # API REST con Spring Boot (Java 17)
├── DB/           # script.sql: esquema y datos de prueba (PostgreSQL)
└── .github/workflows/pages.yml   # Despliegue del frontend en GitHub Pages
```

## Tecnologías

| Capa | Tecnologías |
| --- | --- |
| Frontend | Angular 21, Angular Material / CDK, RxJS, TypeScript 5.9 |
| Backend | Spring Boot 4.1, Spring Web MVC, Spring Data JPA, Spring Security, JWT (jjwt), Lombok |
| Base de datos | PostgreSQL (extensión `pgcrypto` para el hash de contraseñas de prueba) |
| Documentación API | springdoc-openapi (Swagger UI) |
| Servicios externos | [Open-Meteo](https://open-meteo.com/) para el clima de cada actividad |
| Despliegue | Frontend en GitHub Pages, backend con Docker (Render) |

## Funcionalidades

**Públicas**
- Búsqueda y filtrado de actividades (deporte, nivel, distrito, etc.).
- Detalle de actividad con ubicación en Google Maps y pronóstico del clima.
- Registro e inicio de sesión.
- Interfaz en español e inglés (i18n).

**Jugador**
- Unirse a una actividad o retirarse (control de cupos).
- Mis actividades y recomendaciones según disponibilidad horaria y perfil.
- Gestión de disponibilidad semanal y perfil.
- Reporte de actividades o usuarios.

**Organizador**
- Crear y editar eventos.
- Ver mis eventos y gestionar participantes (incluye retirar jugadores).

## Requisitos previos

- Node.js 22 y npm
- JDK 17 (el proyecto incluye Maven Wrapper)
- PostgreSQL

## Puesta en marcha local

### 1. Base de datos

Crea una base de datos llamada `Sportmatch` y ejecuta el script:

```bash
createdb -U postgres Sportmatch
psql -U postgres -d Sportmatch -f DB/script.sql
```

> El script elimina y recrea las tablas (`DROP TABLE ... CASCADE`), así que no lo ejecutes sobre datos que quieras conservar.

### 2. Backend

```bash
cd Sportmatch
./mvnw spring-boot:run        # en Windows: mvnw.cmd spring-boot:run
```

La API queda en `http://localhost:8080` y la documentación Swagger en `http://localhost:8080/swagger-ui.html`.

Variables de entorno (todas tienen valor por defecto para desarrollo):

| Variable | Descripción | Valor por defecto |
| --- | --- | --- |
| `PORT` | Puerto del servidor | `8080` |
| `DB_URL` | URL JDBC de PostgreSQL | `jdbc:postgresql://localhost:5432/Sportmatch` |
| `DB_USER` | Usuario de la BD | `postgres` |
| `DB_PASSWORD` | Contraseña de la BD | `123` |
| `CORS_ORIGENES` | Orígenes permitidos (separados por coma) | `http://localhost:4200` |

Los valores por defecto son solo para desarrollo. En producción, define tus propias credenciales y no uses el `jwt.secret` incluido en `application.properties`.

### 3. Frontend

```bash
cd Frontend
npm ci
npm start                     # http://localhost:4200
```

El frontend usa `http://localhost:8080` como API cuando se ejecuta en `localhost`. En cualquier otro host apunta a la API desplegada (ver `Frontend/src/app/models/constantes.ts`).

## Usuarios de prueba

Cargados por `DB/script.sql` (contraseña de todos: `123456`):

| Rol | Correo |
| --- | --- |
| Organizador | `organizador@sportmatch.pe` |
| Organizador | `raqueta@sportmatch.pe` |
| Organizador | `runners@sportmatch.pe` |
| Jugador | `jugador@sportmatch.pe` |
| Jugador | `erika@sportmatch.pe`, `diego@sportmatch.pe`, `lucia@sportmatch.pe`, `carlos@sportmatch.pe` |

## API REST (resumen)

La autenticación es con JWT (`Authorization: Bearer <token>`). Los permisos se definen en `Security/SecurityConfig.java`.

| Recurso | Endpoints principales | Acceso |
| --- | --- | --- |
| `usuarios` | `POST /registrar`, `POST /login`, `GET/PUT /perfil` | Registro y login públicos |
| `actividades` | `GET /buscar`, `GET /listar_disponibles`, `GET /{id}`, `GET /{id}/clima`, `GET /deporte/{id}` | Público |
| `actividades` | `POST /registrar`, `PUT /{id}`, `GET /organizador/mis_actividades` | Organizador |
| `participaciones` | `POST /unirse`, `DELETE /actividad/{id}`, `GET /mis_participaciones` | Jugador |
| `participaciones` | `PUT /actividad/{id}/jugador/{jugadorId}/retirar` | Organizador |
| `jugadores` | `GET/POST/PUT/DELETE /disponibilidad`, `GET /recomendaciones` | Jugador |
| `reportes` | `POST /registrar`, `GET /mis_reportes` | Autenticado |
| `deportes`, `ubicaciones` | `GET /deportes/listar`, `GET /ubicaciones/listar` | Público |

## Modelo de datos

Tablas: `usuario`, `jugador`, `organizador`, `deporte`, `ubicacion`, `actividad`, `participacion`, `disponibilidad`, `reporte` y `auditoria`.

## Pruebas

```bash
cd Sportmatch
./mvnw test
```

Incluye pruebas unitarias de servicios (actividad, jugador, participación y usuario) y una prueba de integración. En `src/test/resources/features/` están los escenarios en Gherkin (participar en una actividad, publicar actividad, recomendaciones y reportar).

## Despliegue

- **Frontend:** el workflow `.github/workflows/pages.yml` compila con `ng build --base-href /Sport-Match_sistema/` y publica en GitHub Pages en cada push a `main`.
- **Backend:** `Sportmatch/Dockerfile` genera la imagen (build con Maven y ejecución con JRE 17, puerto 8080). Configura las variables de entorno de la tabla anterior en el servicio donde lo despliegues.

## Landing page

La landing page del proyecto está en un repositorio aparte: <https://semi896.github.io/Sport-Match-Landing-Page/>
