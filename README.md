# Albrimon

App Android para diseñadores de moda y sus clientas. Versión **26.2.0**.

Permite registrar clientes con sus medidas, crear proyectos (prendas) con piezas de patronaje, administrar retazos de tela con foto, calcular un plan de corte y los costos de una prenda, generar la ficha técnica en PDF y vincular la cuenta de una clienta con su ficha mediante un código QR.

## Funciones

- **Clientes:** alta, lista y detalle con medidas corporales.
- **Proyectos:** fecha de entrega, estado, cliente asociado y piezas (nombre, ancho y alto en cm).
- **Retazos:** foto desde cámara o galería, tipo de tela, color, medidas y disponibilidad.
- **Plan de corte:** acomoda las piezas de un proyecto en los retazos disponibles (`CutPlanner`).
- **Costos:** materiales, mano de obra, imprevistos (%) e IVA (`CostCalculator`).
- **Ficha técnica en PDF:** proyecto, cliente, medidas y piezas; se comparte por WhatsApp, correo, Drive, etc.
- **Vínculo por QR:** el diseñador muestra un QR en la ficha del cliente y la clienta lo escanea al registrarse.

Roles: `DISENADOR` (administra todo) y `CLIENTE` (ve los proyectos vinculados).

## Tecnologías

| Capa | Detalle |
|---|---|
| UI | Kotlin, Jetpack Compose, Material 3, Navigation Compose |
| Arquitectura | MVVM: ViewModel + StateFlow |
| Inyección | Hilt |
| Red | Retrofit, OkHttp, Gson; JWT con `AuthInterceptor` |
| Local | Room (caché de retazos) y DataStore (sesión) |
| Cámara | Cámara y galería con `FileProvider` |
| PDF | `android.graphics.pdf.PdfDocument` |
| QR | ZXing (generar) y zxing-android-embedded (escanear) |
| Backend | Node.js 22, Express 5, PostgreSQL, JWT (carpeta `backend/`) |
| Accesibilidad | Contraste WCAG AA, etiquetas para TalkBack, áreas táctiles de 48 dp |

## Integraciones (rúbrica)

1. **Cámara / galería:** foto de los retazos.
2. **PDF y compartir:** ficha técnica del proyecto.
3. **QR:** vínculo de cuenta de cliente.

## Estructura

```
app/src/main/java/com/albrimon/app/
├── core/           di (Hilt) · ui/theme · ui/components · ui/util · util
├── data/
│   ├── remote/     AlbrimonApi (único servicio Retrofit), AuthInterceptor, ApiResult
│   │   └── dto/    auth · client · project · scrap  (un DTO y su mapper por archivo)
│   ├── local/      Room (dao, entity), DataStore (TokenStore), PhotoStorage
│   ├── repository/ implementaciones (*RepositoryImpl)
│   └── file/       generador de la ficha técnica en PDF
├── domain/
│   ├── model/      auth · client · project · scrap · cut · cost  (un modelo por archivo)
│   ├── repository/ contratos (interfaces)
│   └── cut, cost   CutPlanner, CostCalculator
├── navigation/     Routes, AppNavGraph, StartViewModel
└── presentation/   una carpeta por pantalla con Screen + ViewModel + UiState
    ├── auth/       login · register · welcome · common
    ├── client/     list · detail · form
    ├── project/    list · detail · form
    ├── scrap/      list · form · plan
    └── home · cost
backend/            API REST y esquema de la base de datos (ver backend/README.md)
docs/               DESPLIEGUE.md · FIRMA_Y_RELEASE.md · ENTREGA_CONTEXTO.md
```

Flujo de datos (MVVM): **API / Room → Repository → ViewModel (StateFlow) → UI Compose**.
Cada clase lleva un KDoc con "Qué es" y "Función principal".

## Requisitos

- Android Studio reciente con SDK Android (minSdk 24).
- Para correr tu propia API: Docker, o Node 20+ y PostgreSQL 14+.

## Cómo correr el backend

Guía completa en `backend/README.md` y `docs/DESPLIEGUE.md`. En resumen:

```powershell
cd backend
Copy-Item .env.example .env     # edita JWT_SECRET (32+ caracteres) y DB_PASSWORD
docker compose up -d --build
Invoke-RestMethod http://localhost:8080/api/health
```

Los valores los eliges tú; no guardes contraseñas reales en el repositorio. Para ser diseñador, regístrate en la app **sin** código de vínculo.

## Cómo correr la app

1. Abre la carpeta del proyecto en Android Studio y espera la sincronización de Gradle.
2. Con el backend corriendo, elige un emulador o un celular y pulsa **Run**.

### Dirección del servidor (`BASE_URL`)

Por defecto la app usa `http://10.0.2.2:8080/api/`, que es como el emulador de Android llega al `localhost` de la PC.

Si publicas la API en la nube (ver `docs/DESPLIEGUE.md`), define en `~/.gradle/gradle.properties`:
`albrimon.baseUrl=https://TU-SERVICIO/api/` (debug) y `albrimon.releaseBaseUrl=https://TU-SERVICIO/api/` (release). En planes gratuitos el servicio puede "dormirse" y el primer arranque tardar cerca de un minuto.

En un **celular físico** usa la IP de la PC en la misma red Wi-Fi. Agrega esta línea en `gradle.properties` y sincroniza:

```
albrimon.baseUrl=http://192.168.X.X:8080/api/
```

Si no conecta, permite el puerto 8080 en el firewall de Windows para redes privadas.

## Generar el APK

- **Debug (pruebas):** *Build → Build Bundle(s) / APK(s) → Build APK(s)*. Queda en `app/build/outputs/apk/debug/app-debug.apk`.
- **Release firmado (APK y AAB):** ver `docs/FIRMA_Y_RELEASE.md`. El release exige HTTPS y el keystore **no** se sube a Git.

## Pruebas

Pruebas unitarias de `CutPlanner` y `CostCalculator`:

```
./gradlew testDebugUnitTest
```

Pruebas de la API (29 de integración):

```
cd backend && npm install && npm test
```

## Flujo de trabajo en Git

Ramas `feat/...` → Pull Request → `develop`. `main` contiene la versión estable y cada entrega se marca con una etiqueta (`v26.2.0`).

## Equipo

Proyecto del curso, entrega 10 de noviembre de 2026.
