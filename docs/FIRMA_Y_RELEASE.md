# Firma y release (APK y AAB firmados)

Versión de la app: `versionName = "26.2.0"`, `versionCode = 3` (en `app/build.gradle.kts`). Cada entrega nueva debe subir **versionCode** en 1 y cambiar **versionName**.

**Regla de oro:** el archivo `.jks` y `keystore.properties` NO se suben a Git (ya están en `.gitignore`). Guarda una copia del `.jks` y de sus claves en un lugar seguro: si lo pierdes, no podrás actualizar la app firmada con la misma identidad.

## 1. Crear el keystore (una sola vez)

**Opción A · Android Studio:** *Build → Generate Signed App Bundle / APK… → Create new…*
Elige la ruta `keystore/albrimon-release.jks`, alias `albrimon`, validez 25+ años, y llena tus datos.

**Opción B · Terminal** (desde la raíz del proyecto; `keytool` viene con el JDK de Android Studio):

```powershell
mkdir keystore
keytool -genkeypair -v -keystore keystore/albrimon-release.jks -alias albrimon -keyalg RSA -keysize 2048 -validity 10000
```

Te pedirá las contraseñas y tus datos; **elígelas tú** y no las compartas ni las escribas en el repositorio ni en el manual.

## 2. Conectar el keystore con Gradle

```powershell
Copy-Item keystore.properties.example keystore.properties
notepad keystore.properties     # llena storePassword y keyPassword
```

## 3. Apuntar a la API publicada (HTTPS)

En `gradle.properties` (o `~/.gradle/gradle.properties`):

```
albrimon.releaseBaseUrl=https://TU-SERVICIO/api/
```

El release **no permite HTTP** (`usesCleartextTraffic=false`); el debug sí, para pruebas locales. Si no defines la propiedad, el release usa por defecto `https://albrimon-api.onrender.com/api/` (la demo anterior del proyecto); cámbiala por tu API oficial.

## 4. Generar APK y AAB firmados

```powershell
./gradlew clean assembleRelease bundleRelease
```

| Archivo | Ruta |
|---|---|
| APK firmado | `app/build/outputs/apk/release/app-release.apk` |
| AAB firmado | `app/build/outputs/bundle/release/app-release.aab` |

(En Android Studio también: *Build → Generate Signed App Bundle / APK*.)

## 5. Verificar la firma

```powershell
# APK (apksigner está en <SDK>\build-tools\<versión>\)
apksigner verify --verbose --print-certs app\build\outputs\apk\release\app-release.apk

# AAB
jarsigner -verify -verbose -certs app\build\outputs\bundle\release\app-release.aab

# Huella (SHA-256) del certificado del keystore
keytool -list -v -keystore keystore\albrimon-release.jks -alias albrimon
```

Guarda capturas de estas salidas: son la evidencia para el manual técnico (sección 07). Si `apksigner` no se encuentra, usa la ruta completa de tu SDK.

## 6. Instalar y comprobar

```powershell
adb install -r app\build\outputs\apk\release\app-release.apk
```

O copia el APK al celular y ábrelo (permite "instalar apps desconocidas" para el gestor de archivos). Toma capturas de: instalación, ícono y nombre "Albrimon", pantalla de inicio de sesión y una operación contra la API.

## 7. Etiqueta y release en Git

```powershell
git switch develop
git pull
git switch main
git pull
git merge --no-ff develop
git tag -a v26.2.0 -m "Albrimon 26.2.0: arquitectura MVVM modular, accesibilidad, API y release firmado"
git push origin main develop v26.2.0
```

En GitHub: *Releases → Draft a new release* → elige la etiqueta `v26.2.0` → adjunta `app-release.apk` y `app-release.aab` → publica. El enlace de ese release es parte de la entrega.

## Lista de comprobación de release

- [ ] `applicationId` = `com.albrimon.app`; nombre "Albrimon"; ícono propio
- [ ] `versionCode`/`versionName` actualizados
- [ ] Sin contraseñas ni `.jks` en el repositorio (`git status` limpio de esos archivos)
- [ ] APK y AAB firmados y verificados
- [ ] Release en HTTPS apuntando a la API publicada
