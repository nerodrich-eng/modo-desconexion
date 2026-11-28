# Modo Desconexión (Android)

App nativa en Kotlin que, a tu hora de dormir: silencia el celular (No molestar), tapa las apps que elijas con una pantalla de descanso, y al amanecer lo apaga y suma tu racha.

## Cómo obtener el APK sin Android Studio (todo desde el navegador)
1. Crea un repositorio nuevo en github.com (público o privado).
2. Sube TODO el contenido de esta carpeta (incluida la carpeta `.github`). Si GitHub no te deja subir `.github`, crea el archivo a mano: "Add file → Create new file", nombre `.github/workflows/build.yml`, y pega el contenido.
3. Ve a la pestaña **Actions** → **Build APK** → **Run workflow**. Espera unos minutos.
4. Abre la ejecución terminada y baja **ModoDesconexion-APK** (abajo, en Artifacts). Descomprime y pasa `app-debug.apk` a tu celular.
5. Instálalo (Android te pedirá permitir instalar de esta fuente).

## Primer uso en el celular
1. Abre la app y toca "Dar permiso" en **No molestar**; activa Modo Desconexión en la lista.
2. En **Bloqueo de apps** activa el servicio "Modo Desconexión" en Accesibilidad. Si sale bloqueado (Android 13+): Ajustes → Apps → Modo Desconexión → ⋮ → "Permitir configuración restringida".
3. Elige tu hora de dormir y despertar, activa "Programar cada noche" y prueba con "Activar ahora".

## Dónde ponerle tu sazón
- Colores y textos de pantalla: `Ui.kt` (arriba están los colores).
- Apps bloqueadas por defecto: `Prefs.kt` (`DEFAULT_BLOCKED`).
- Lógica del modo y alarmas: `ModeController.kt`.
