# Albrimon API

API REST de Albrimon (Node.js 22 + Express 5 + PostgreSQL). Implementa el contrato que consume `AlbrimonApi.kt` en la app.

## Qué incluye

| Ruta | Contenido |
|---|---|
| `db/schema.sql` | Esquema de PostgreSQL (idempotente: se puede aplicar varias veces) |
| `src/modules/*` | Rutas por módulo: `auth`, `client`, `project`, `scrap` |
| `src/middleware/auth.js` | Verificación del JWT y de roles (`DISENADOR` / `CLIENTE`) |
| `src/validate.js`, `src/errors.js` | Validación de entradas y errores con forma `{ "error": "mensaje" }` |
| `test/` | 29 pruebas de integración (node:test + supertest + PGlite) |

## Endpoints (prefijo `/api`)

| Método y ruta | Acceso |
|---|---|
| `GET /health` | público |
| `POST /auth/register` · `POST /auth/login` | público (con límite de peticiones) |
| `GET /auth/me` | sesión |
| `GET /clients` · `POST /clients` · `PUT /clients/:id` | diseñador |
| `GET /clients/:id` | diseñador, o la clienta dueña de la ficha |
| `GET /clients/me` | clienta vinculada |
| `GET /projects` · `GET /projects/:id` | diseñador; la clienta solo ve los suyos |
| `POST /projects` · `PUT /projects/:id` | diseñador |
| `GET/POST /projects/:projectId/pieces` · `DELETE /projects/:projectId/pieces/:pieceId` | lectura según rol; escritura diseñador |
| `GET/POST /scraps` · `PUT/DELETE /scraps/:id` | diseñador |
| `POST /scraps/apply-plan` | diseñador (transacción: descuenta retazos y guarda el historial) |
| `GET /scraps/usage/project/:projectId` | diseñador |

Registro: **sin** código de vínculo la cuenta es `DISENADOR`; **con** código (QR de la ficha del cliente) es `CLIENTE` ligada a esa ficha.

## Ejecutar en local

Con Docker (recomendado):

```bash
cd backend
cp .env.example .env        # edita JWT_SECRET y DB_PASSWORD
docker compose up -d --build
curl http://localhost:8080/api/health
```

Sin Docker (necesitas PostgreSQL 14+ y Node 20+):

```bash
cd backend
cp .env.example .env        # pon tu DATABASE_URL y JWT_SECRET
npm install
npm start                   # crea las tablas al arrancar
```

## Pruebas

```bash
npm install
npm test
```

No requieren PostgreSQL instalado: usan PGlite (PostgreSQL en memoria).

## Variables de entorno

Ver `.env.example`. Obligatorias: `DATABASE_URL` y `JWT_SECRET` (mínimo 32 caracteres). `DB_SSL=true` si el proveedor de la base de datos exige SSL. El archivo `.env` nunca se sube a Git.

## Seguridad

Contraseñas con bcrypt; JWT firmado (HS256) con caducidad; `helmet`; límite de peticiones; consultas parametrizadas; la clienta solo accede a lo suyo. Despliegue: `docs/DESPLIEGUE.md`.
