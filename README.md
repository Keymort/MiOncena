# MiOncena ⚽ — Control de tu equipo de fútbol

App Android (Kotlin + Jetpack Compose + Room + MVVM) para llevar el control de un equipo de fútbol 11.

## Qué hace

**Plantilla**
- Registrar, editar y eliminar jugadores con nombre, número, posición y **foto** (desde la galería).
- Al tocar un jugador se abre su ficha completa para editarla, con sus estadísticas de la temporada
  (partidos, goles, asistencias, amarillas y rojas).
- Avisa si el número ya lo usa otro jugador.

**Formaciones**
- 8 esquemas de fútbol 11: 4-4-2, 4-3-3, 4-2-3-1, 4-1-4-1, 4-5-1, 3-5-2, 3-4-3 y 5-3-2.
- Editor sobre una **cancha de fútbol 11 dibujada** (áreas, medialunas, círculo central, porterías).
- Toca una ficha para elegir al jugador y cambiar su rol; mantén y arrastra para moverla.
- Botones: acomodar automático (según la posición de cada jugador), reiniciar posiciones y vaciar.
- Muestra la banca (jugadores que no están en la cancha).

**Partidos**
- Registro por jornada: número, fecha, rival, local/visitante.
- Marcador con botones + / −.
- Formación utilizada (se ve la alineación en la cancha).
- Jugadores que asistieron (al elegir la formación se marcan solos).
- Goles con asistencia y minuto; tarjetas amarillas y rojas.
- Cuánto se pagó de arbitraje y notas.
- Resumen de temporada: PJ, G, E, P, GF, GC, puntos, total de arbitraje y goleadores.
- El nombre del equipo se cambia con el lápiz de la pestaña Partidos.

## Cómo ejecutarla

1. Descomprime el .zip.
2. En Android Studio: **File → Open** y elige la carpeta `MiOncena`.
3. Espera a que termine el *Gradle Sync* (la primera vez descarga dependencias, necesita internet).
4. Elige un emulador o tu celular y presiona **Run ▶**.

Requisitos: Android Studio reciente (compatible con el plugin de Android 9.3), JDK 17 o superior
(viene incluido en Android Studio), SDK de Android 36 instalado (Android Studio lo ofrece si falta)
y dispositivo con Android 8.0 (API 26) o superior.

Versiones: plugin de Android 9.3.3 · Gradle 9.5.0 · Kotlin 2.4.0 (integrado en el plugin) · KSP 2.3.11 ·
Room 2.8.4 · Compose BOM 2026.04.01.

## Estructura (MVVM)

```
app/src/main/java/com/example/mioncena/
├── MainActivity.kt, MiOncenaApp.kt
├── data/                 ← Modelo: entidades Room, DAOs, base de datos, repositorio, fotos
│   ├── Models.kt             Player, Formation, Match, MatchEvent, estadísticas
│   ├── FormationTemplates.kt Coordenadas de los 8 esquemas de fútbol 11
│   ├── Converters.kt         Listas ↔ texto para Room
│   ├── Daos.kt / AppDatabase.kt / Repository.kt
│   └── PhotoStorage.kt       Copia y reduce la foto al almacenamiento interno
└── ui/                   ← Vista + ViewModel
    ├── theme/                Colores de estadio (verde césped, dorado, tarjetas)
    ├── components/           Cancha (Canvas), fichas de jugador, selectores
    ├── players/              Plantilla y ficha del jugador
    ├── formations/           Lista y editor de formaciones
    ├── matches/              Jornadas, marcador, goles, tarjetas, arbitraje
    └── navigation/           Barra inferior y rutas
```

Pruebas unitarias en `app/src/test/.../LogicTest.kt` (esquemas, conversores, estadísticas y acomodo automático).
