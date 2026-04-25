# MediaPlayer - Reproductor Multimedia Android

Reproductor multimedia Android desarrollado en **Kotlin** con **Jetpack Compose** que permite reproducir archivos de **audio y video** locales del dispositivo usando **ExoPlayer (Media3)**.

---

## Estructura del Proyecto

```
app/src/main/java/com/example/mediaplayer/
├── MainActivity.kt              # Actividad principal con navegación
├── MediaPlayerApp.kt            # Clase Application
├── data/
│   ├── model/
│   │   └── MediaFile.kt         # Modelo de datos para archivos multimedia
│   └── repository/
│       └── MediaRepository.kt   # Escaneo de archivos via ContentResolver
├── service/
│   └── PlaybackService.kt       # Servicio de reproducción en segundo plano
├── viewmodel/
│   └── MediaViewModel.kt        # ViewModel con StateFlow (MVVM)
└── ui/
    ├── theme/                    # Material Design 3 (Color, Type, Theme)
    ├── components/
    │   ├── MediaListItem.kt      # Item de lista de archivos
    │   ├── MiniPlayer.kt         # Mini reproductor persistente
    │   └── PermissionHandler.kt  # Manejo de permisos en tiempo de ejecución
    ├── screens/
    │   ├── HomeScreen.kt         # Pantalla principal con tabs Audio/Video
    │   ├── AudioPlayerScreen.kt  # Reproductor de audio completo
    │   └── VideoPlayerScreen.kt  # Reproductor de video con fullscreen
    └── navigation/
        └── NavGraph.kt           # Rutas de navegación
```

## Cómo funciona ExoPlayer (Media3)

ExoPlayer es el reproductor multimedia recomendado por Google para Android. En esta app usamos **androidx.media3**, la versión más reciente:

1. **`ExoPlayer`**: Motor de reproducción principal. Maneja la decodificación de audio/video, buffering y renderizado.

2. **`MediaItem`**: Representa un elemento multimedia (URI del archivo). Se crea con `MediaItem.fromUri(uri)`.

3. **`PlayerView`**: Vista Android que renderiza el video. Se integra en Compose vía `AndroidView`.

4. **`MediaSessionService`**: Servicio que permite reproducción en segundo plano con controles en la notificación del sistema.

5. **Flujo de reproducción**:
   ```
   URI del archivo → MediaItem → ExoPlayer.setMediaItem() → prepare() → play()
   ```

6. **Formatos soportados**: MP3, WAV, AAC, OGG (audio) y MP4, MKV, WebM, AVI (video).

## Funcionalidades

### Reproductor de Audio
- Play / Pause
- Adelantar / Retroceder 10 segundos
- Barra de progreso (seekbar) interactiva
- Nombre del archivo y artista
- Duración total y posición actual
- Reproducción en segundo plano con notificación

### Reproductor de Video
- Reproductor integrado con ExoPlayer PlayerView
- Controles overlay: Play/Pause, Seekbar, Adelantar/Retroceder
- Pantalla completa (fullscreen) con rotación automática
- Soporte para rotación de pantalla

### UI/UX
- Material Design 3 con Dynamic Color
- Tabs para Audio y Video
- Mini reproductor persistente en la parte inferior
- Búsqueda por título y artista
- Animaciones suaves (slide, fade)
- Soporte modo oscuro

### Permisos
- Android 13+ (API 33): `READ_MEDIA_AUDIO`, `READ_MEDIA_VIDEO`
- Android 12 y anteriores: `READ_EXTERNAL_STORAGE`
- Manejo de permisos con Accompanist

## Instrucciones para ejecutar

### Requisitos
- Android Studio Hedgehog (2023.1.1) o superior
- JDK 17
- Android SDK 34
- Dispositivo/emulador con Android 7.0+ (API 24+)

### Pasos
1. Clona el repositorio
2. Abre el proyecto en Android Studio
3. Espera a que Gradle sincronice las dependencias
4. Conecta un dispositivo o inicia un emulador
5. Presiona **Run** (Shift+F10)
6. Acepta los permisos de almacenamiento cuando la app lo solicite

### APK
El APK de debug se puede instalar directamente en un dispositivo Android 7.0+.
Habilita "Instalar desde fuentes desconocidas" si es necesario.

## Tecnologías

| Tecnología | Versión | Uso |
|---|---|---|
| Kotlin | 1.9.22 | Lenguaje principal |
| Jetpack Compose | BOM 2024.02 | UI declarativa |
| Material Design 3 | Última | Diseño y tema |
| Media3 ExoPlayer | 1.2.1 | Reproducción multimedia |
| Media3 Session | 1.2.1 | Reproducción en segundo plano |
| Navigation Compose | 2.7.7 | Navegación |
| Accompanist | 0.34.0 | Permisos en runtime |
| Coil | 2.5.0 | Thumbnails |
| ViewModel | 2.7.0 | Gestión de estado (MVVM) |
| StateFlow | Coroutines | Flujos reactivos |
