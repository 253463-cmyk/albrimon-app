# Despliegue de la API y la base de datos

La app Android necesita una API accesible desde el celular. Esta guía cubre tres caminos, del más simple al más "real". Elige uno.

> La app ya viene configurada: `albrimon.baseUrl` en `gradle.properties` decide a qué servidor apunta (ver README).

## Opción A · En tu PC con Docker (para probar y para la exposición)

1. Instala Docker Desktop.
2. En PowerShell:
   ```powershell
   cd backend
   Copy-Item .env.example .env
   notepad .env        # cambia JWT_SECRET (32+ caracteres) y DB_PASSWORD
   docker compose up -d --build
   Invoke-RestMethod http://localhost:8080/api/health
   ```
3. Emulador: la app ya usa `http://10.0.2.2:8080/api/`.
4. Celular físico (misma red Wi-Fi): en `gradle.properties` pon `albrimon.baseUrl=http://192.168.X.X:8080/api/` (IP de tu PC) y permite el puerto 8080 en el firewall. Solo funciona en **debug** (HTTP).

La base de datos queda en un volumen de Docker (`albrimon-data`); `docker compose down` no la borra, `docker compose down -v` sí.

## Opción B · En la nube (APK que funcione fuera de tu casa)

Necesitas dos cosas: una **base PostgreSQL** y un **servicio web** que corra el contenedor de `backend/`. Hay proveedores con plan gratuito (por ejemplo Render para la API y Neon o el PostgreSQL de Render para la base); los planes y límites cambian, **revisa la página del proveedor antes de elegir**. El plan gratuito suele "dormir" el servicio tras un rato sin uso, así que la primera petición puede tardar.

Pasos generales (en Render, como ejemplo):

1. **Base de datos:** crea una base PostgreSQL y copia su *Connection string* (la URL `postgres://...`).
2. **Servicio web:** *New → Web Service* desde tu repositorio de GitHub.
   - Root Directory: `backend`
   - Runtime: Docker (usa el `Dockerfile`)
   - Health Check Path: `/api/health`
3. **Variables de entorno** del servicio (en el panel del proveedor, no en el repo):

   | Variable | Valor |
   |---|---|
   | `DATABASE_URL` | la connection string del paso 1 |
   | `DB_SSL` | `true` |
   | `JWT_SECRET` | una clave aleatoria de 32+ caracteres |

   Genera la clave con: `node -e "console.log(require('crypto').randomBytes(48).toString('hex'))"`
4. Al arrancar, la API crea las tablas sola (`AUTO_MIGRATE`). Comprueba `https://TU-SERVICIO/api/health`.
5. En la app, apunta a esa URL **con HTTPS y `/api/` al final**:
   ```
   albrimon.releaseBaseUrl=https://TU-SERVICIO/api/
   ```
   (en `gradle.properties` o en `~/.gradle/gradle.properties`).

### Dónde se conecta la base de datos

Un solo lugar: la variable `DATABASE_URL` de la API (`backend/src/config.js` → `backend/src/db.js`). La app Android **nunca** se conecta a la base: solo habla con la API por HTTP y guarda en el celular una copia de retazos (Room) y la sesión (DataStore).

## Opción C · Mantener el backend Spring Boot que ya tienes

El README anterior describía un backend Spring Boot + SQLite (`albrimon-backend`) publicado en Render. Esa carpeta no está en este repositorio. Si lo conservas, la app funciona igual mientras responda el mismo contrato (`/api/auth`, `/api/clients`, `/api/projects`, `/api/scraps`). **Elige una sola API como la oficial de la entrega** y documenta esa en el manual técnico; no mezcles las dos.

## Primer uso

Abre la app → **Registrarse** sin código de vínculo → queda como diseñador. Crea un cliente, abre su ficha, muestra el QR; la clienta se registra escaneándolo y queda como `CLIENTE`.
