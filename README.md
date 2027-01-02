# BovApp · prototipo de interfaz Android

Prototipo de la interfaz Android de BovApp, pensado para que quien administra una flota pequeña de buses lleve los días trabajados, las tarifas y los gastos; no es la aplicación actual, no tiene servidor y todos sus datos son simulados.

**Estado:** prototipo de interfaz de mayo de 2026, con datos de ejemplo en memoria.

<p>
  <img alt="Kotlin 2.1" src="https://img.shields.io/badge/Kotlin_2.1-14525e?style=flat-square&logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack_Compose-14525e?style=flat-square&logo=jetpackcompose&logoColor=white">
  <img alt="Material 3" src="https://img.shields.io/badge/Material_3-14525e?style=flat-square&logo=materialdesign&logoColor=white">
  <img alt="Navigation Compose" src="https://img.shields.io/badge/Navigation_Compose-14525e?style=flat-square">
  <img alt="Android, minSdk 24" src="https://img.shields.io/badge/Android_·_minSdk_24-14525e?style=flat-square&logo=android&logoColor=white">
  <img alt="Gradle 8.12" src="https://img.shields.io/badge/Gradle_8.12-14525e?style=flat-square&logo=gradle&logoColor=white">
</p>

<p align="center">
  <img src="docs/capturas/portada.jpg" alt="Tres pantallas del prototipo en un celular: Inicio, Resumen y Calendario">
</p>

[Qué hace](#qué-hace) · [Capturas](#capturas) · [Qué es real y qué es simulado](#qué-es-real-y-qué-es-simulado) · [Cómo ejecutarlo](#cómo-ejecutarlo) · [English summary](#english-summary)

## Qué hace

La aplicación abre en la pantalla de voz. Al cerrarla se llega a Inicio, y desde la barra inferior se pasa a Calendario, Dashboard, Resumen o de vuelta a Voz.

- **Inicio.** Estado del día de tres buses de ejemplo (trabajó o no, tarifa y nota) y una lista de actividad reciente.
- **Calendario.** Un mes por bus, con cada día marcado como trabajó, no trabajó o sin registro.
  - Al tocar un día se puede cambiar su estado y agregar, editar o borrar notas y gastos.
  - La ganancia, los ingresos y los gastos del bus se recalculan con cada cambio.
  - Permite cambiar de mes o de año y editar la tarifa.
- **Dashboard.** Selección de periodo y de buses, con ganancia neta, ingresos, gastos, comparación entre buses, gastos por categoría y tabla de días trabajados.
  - «Este Año» proyecta el mes a doce y muestra el mejor y el peor mes de una lista fija.
  - El bloque «Asistente Financiero (IA)» es texto armado con plantillas y cuentas simples; no usa ningún modelo.
- **Resumen.** Ganancia del mes, ingresos, gastos, barras por bus, un comentario de ejemplo y una lista de documentos.
- **Voz.** Botón para mantener presionado, con animación de escucha y una tarjeta de gasto para confirmar o reintentar.
- **Chat avanzado.** Se abre desde la pantalla de voz: lista de conversaciones, mensajes de ejemplo y campo de texto (aparece al silenciar el micrófono).

## Capturas

Tomadas en un emulador de Android, con la aplicación compilada desde este repositorio. Todos los datos que se ven son de ejemplo, y la voz, el chat y los textos de «IA» son simulados.

<table>
  <tr>
    <td width="50%"><img src="docs/capturas/detalle.jpg" alt="Detalle de un día del calendario y pantalla Dashboard"><br><sub><b>Día y Dashboard.</b> El detalle de un día, con su estado, tarifa, notas y gastos, y el Dashboard del mes.</sub></td>
    <td width="50%"><img src="docs/capturas/voz.jpg" alt="Pantalla de voz en dos momentos y una conversación del chat avanzado"><br><sub><b>Voz y chat, simulados.</b> No hay reconocimiento de voz ni modelo: la frase, el gasto y las respuestas son siempre los mismos.</sub></td>
  </tr>
</table>

## Qué es real y qué es simulado

| Parte | En este prototipo |
|---|---|
| Navegación entre pantallas | Funciona |
| Calendario | Funciona en memoria: los cambios duran mientras no se salga de la pantalla |
| Dashboard | Los filtros y las cuentas funcionan sobre datos fijos |
| Voz | Simulada: no graba audio y muestra siempre la misma frase y el mismo gasto; «Guardar» no guarda nada |
| Chat | Simulado: a cada mensaje responde la misma frase, tras 1,8 segundos |
| Exportar a Excel o PDF | Sin implementar: el menú del calendario no genera ningún archivo |
| Documentos y adjuntos | Solo dibujados: los botones de descarga no hacen nada |
| Guardado de datos, cuentas y servidor | No existen |

La aplicación no pide permiso de micrófono; el único permiso declarado es `INTERNET`.

## Tecnologías

| Parte | Tecnología |
|---|---|
| Lenguaje | Kotlin 2.1.20 |
| Interfaz | Jetpack Compose (BOM 2024.12.01) con Material 3 e iconos Material extendidos |
| Navegación | Navigation Compose 2.8.5 |
| Base de Android | Activity Compose 1.13.0 y Core KTX 1.18.0 |
| Tipografías | Plus Jakarta Sans e Inter, como fuentes descargables de Google Play services |
| Compilación | Android Gradle Plugin 8.9.1 y Gradle 8.12 (incluido como wrapper) |
| Java | JDK 21 para Gradle; el código se compila para Java 17 |
| Android | `minSdk` 24, `compileSdk` y `targetSdk` 36 |
| Pruebas | JUnit 4.13.2, AndroidX Test y Espresso 3.7.0 |

## Estructura

```text
app/
  build.gradle.kts            configuración del módulo y dependencias
  src/main/java/com/bova/Bovapp/
    MainActivity.kt           navegación y barra inferior
    ui/components/            piezas comunes: tarjetas, botones, montos, iconos y barra
    ui/screens/               una pantalla por archivo (Inicio, Calendario, Voz, Chat, Dashboard y Resumen)
    ui/theme/                 colores, tipografía y tema
  src/main/res/               recursos de Android
  src/test/                   prueba unitaria
  src/androidTest/            prueba instrumentada
gradle/libs.versions.toml     versiones de las dependencias
```

## Cómo ejecutarlo

Se necesita el Android SDK con la plataforma 36, JDK 21 y conexión a internet la primera vez, para descargar Gradle y las dependencias. No hay claves ni servicios que configurar.

**Con Android Studio** (una versión que admita Android Gradle Plugin 8.9):

1. Abrir la carpeta del repositorio y esperar la sincronización de Gradle.
2. Elegir un emulador o un teléfono con Android 7.0 o superior. Con Google Play services se ven las tipografías previstas.
3. Ejecutar la configuración `app`.

**Desde la terminal:**

El repositorio no trae `local.properties`. Antes de compilar, define la variable `ANDROID_HOME` con la ruta del SDK, o crea ese archivo en la raíz con la línea `sdk.dir=RUTA_DEL_SDK`.

```bash
./gradlew assembleDebug      # genera app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug       # lo instala en el dispositivo o emulador conectado
```

En Windows se usa `gradlew.bat` en lugar de `./gradlew`.

## Pruebas

Hay dos pruebas, las de la plantilla de Android Studio: una unitaria (una suma) y una instrumentada (el nombre del paquete). Ninguna comprueba el comportamiento de la aplicación.

```bash
./gradlew testDebugUnitTest          # la unitaria
./gradlew connectedDebugAndroidTest  # la instrumentada; necesita un dispositivo o emulador
```

## Limitaciones conocidas

- Nada se guarda: al salir de una pantalla o cerrar la aplicación se vuelve a los datos de ejemplo.
- El calendario usa los mismos datos en todos los meses; el detalle de un día siempre dice octubre de 2025 y el día 9 aparece como hoy.
- La tarifa es una sola para todos los buses y días, aunque el diálogo ofrezca tres alcances.
- Cada pantalla tiene sus propios datos fijos, así que los gastos y las ganancias de Calendario, Dashboard y Resumen no coinciden entre sí.
- El periodo «Personalizado» muestra lo mismo que «Este Mes».
- Solo hay tema claro y los textos están en español.

## Autoría

Fabricio Obando ([@Federjj](https://github.com/Federjj)). El prototipo se desarrolló del 15 al 21 de mayo de 2026, en 19 commits.

---

## English summary

- Interface prototype of the BovApp Android app, meant for the owner of a small bus fleet to track days worked, daily rates and expenses. It is not the current app and has no server.
- Screens: home, monthly calendar per bus, dashboard, summary, voice and an advanced chat.
- What works: navigation, editing days and expenses in the calendar (kept in memory only while the screen is open), and dashboard filters and totals over fixed sample data.
- What is simulated: voice recognition, chat replies and the "AI" financial text. Excel and PDF export are not implemented, and nothing is saved.
- Kotlin 2.1.20, Jetpack Compose with Material 3, Navigation Compose, Android Gradle Plugin 8.9.1, `minSdk` 24 and `targetSdk` 36.
- To run it: open it in Android Studio, or run `./gradlew assembleDebug` with the Android SDK and JDK 21.
- Tests: only the two template tests; none covers app behavior.
- The screenshots were taken on an Android emulator from a build of this repository; all data shown is sample data, and the voice, chat and "AI" parts are simulated.
- Written by Fabricio Obando ([@Federjj](https://github.com/Federjj)) between 15 and 21 May 2026.
