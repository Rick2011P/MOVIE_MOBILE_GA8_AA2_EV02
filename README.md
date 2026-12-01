# MOVIE Mobile — GA8-220501096-AA2-EV02 (SENA)

Proyecto nativo Android desarrollado en **Java**, que consume la API REST PHP de MOVIE y su base de datos MySQL `movie_ev03`.

## Módulos desarrollados
- Verificar estado de conexión (`GET /api/health`).
- Registrar usuario (`POST /api/auth/register`).
- Iniciar sesión JWT (`POST /api/auth/login`).
- Consultar perfil (`GET /api/users/me`).
- Consultar películas (`GET /api/movies`).
- Listar, agregar y retirar favoritos (`GET/POST/DELETE /api/favorites`).
- Cerrar sesión y descartar token en memoria.

**Nota de alcance:** este APK demuestra módulos móviles de usuario; la administración CRUD de películas continúa disponible en la aplicación web, no en esta app móvil.

## Cómo abrir
1. Instalar Android Studio con SDK Platform 35 y JDK 17. Abrir la carpeta `AndroidStudio/MOVIEMobile` con `File > Open`.
2. Dejar que Android Studio sincronice Gradle y descargue los componentes necesarios.
3. Ejecutar la **API PHP existente** desde la carpeta interna GA8_MOVIE_ENTREGA de tu PC:
   ```powershell
   & "C:\xampp\php\php.exe" -S 0.0.0.0:8000 -t public public/router.php
   ```
   Solo usar `0.0.0.0` dentro de una red local confiable; para el emulador y el servidor ligado a `127.0.0.1`, puede mantenerse el comando habitual. **No exponer el servidor PHP a internet.**
4. Comprobar en el navegador del PC `http://127.0.0.1:8000/api/health`.
5. Iniciar un emulador Android, ejecutar Run ▶, y utilizar la URL predeterminada `http://10.0.2.2:8000` (10.0.2.2 identifica el host del emulador).
6. Para teléfono físico en la misma Wi-Fi, usar `http://IP_DEL_COMPUTADOR:8000`, permitir acceso en el Firewall de Windows y levantar PHP escuchando en la IP de la LAN. **No sirve 127.0.0.1 ni 10.0.2.2 desde un teléfono físico.**
7. Probar conexión → registrar/iniciar sesión → catálogo → favoritos.

## Compilar APK
En Android Studio: `Build > Build Bundle(s) / APK(s) > Build APK(s)` (puede variar según versión). Ubicación típica: `app/build/outputs/apk/debug/app-debug.apk`.
Alternativamente, si instalaste Gradle y el wrapper del proyecto: `gradlew.bat assembleDebug`.

**El paquete entregado aquí contiene código fuente, no un APK compilado.** No se dispone de Android SDK/Gradle de compilación en el entorno usado para prepararlo. El APK real y las capturas de prueba deben generarse en Android Studio.

## Pruebas unitarias
`app/src/test/java/com/sena/moviemobile/ValidationTest.java`. Ejecutar desde Android Studio mediante `Run 'ValidationTest'` o `testDebugUnitTest` con Gradle configurado. Prueba URLs, correo, contraseña e identificadores de película.

## Seguridad
- Nunca incluir `.env`, contraseñas reales ni secretos JWT en el repositorio o evidencias.
- JWT solo permanece en memoria y se pierde al cerrar el proceso.
- HTTP sin cifrar habilitado exclusivamente en **debug** para el laboratorio local; en **release** se deshabilita (se requiere API con HTTPS).
- No usar las credenciales personales en el video; usar cuentas de demostración.
- Código compatible con el backend PHP existente; la API y MySQL **no** corren dentro del APK.

## Control de versiones
Publicar el proyecto en un repositorio de Git o en carpeta nueva del repositorio actual, desde el equipo del estudiante. Registrar `git status`, `git add`, `git commit`, `git push`, y adjuntar captura real del commit; aquí no se ha realizado un push remoto.
