# PersonasDB - Aplicación Android CRUD con Voz

Aplicación Android desarrollada en **Kotlin** con **Jetpack Compose** que permite gestionar un registro de personas usando **SQLite (Room)** y cuenta con un módulo de **Text-to-Speech (TTS)** para leer la información de cada persona.

---

## Estructura del Proyecto

```
app/src/main/java/com/example/personasdb/
├── MainActivity.kt                  # Actividad principal
├── data/
│   ├── model/
│   │   └── Persona.kt              # Entidad Room (tabla SQLite)
│   ├── database/
│   │   ├── PersonaDao.kt           # Data Access Object (operaciones CRUD)
│   │   └── PersonaDatabase.kt      # Configuración de la base de datos Room
│   └── repository/
│       └── PersonaRepository.kt    # Repositorio (abstracción de acceso a datos)
├── viewmodel/
│   └── PersonaViewModel.kt         # ViewModel con StateFlow (MVVM)
├── tts/
│   └── TextToSpeechManager.kt      # Gestor de Text-to-Speech
└── ui/
    ├── theme/
    │   ├── Color.kt                # Paleta de colores (claro/oscuro)
    │   ├── Type.kt                 # Tipografía
    │   └── Theme.kt               # Tema Material Design 3
    ├── components/
    │   ├── PersonaCard.kt          # Tarjeta de persona para la lista
    │   └── DeleteConfirmDialog.kt  # Diálogo de confirmación de eliminación
    ├── screens/
    │   ├── PersonaListScreen.kt    # Pantalla principal (lista)
    │   ├── PersonaFormScreen.kt    # Pantalla de formulario (agregar/editar)
    │   └── PersonaDetailScreen.kt  # Pantalla de detalle con botón TTS
    └── navigation/
        └── NavGraph.kt             # Grafo de navegación (Compose Navigation)
```

## Arquitectura

La aplicación sigue el patrón **MVVM (Model-View-ViewModel)** con separación clara de capas:

```
UI (Compose Screens) → ViewModel (StateFlow) → Repository → DAO → Room/SQLite
```

- **Capa de datos**: Room abstrae SQLite, generando consultas SQL automáticamente desde las anotaciones del DAO.
- **Capa de lógica**: El ViewModel expone estados reactivos (`StateFlow`) que la UI observa.
- **Capa de UI**: Jetpack Compose con Material Design 3.

## Cómo funciona SQLite/Room

1. **`Persona.kt`**: Define la entidad con `@Entity`. Room crea la tabla `personas` con columnas para cada campo.
2. **`PersonaDao.kt`**: Interfaz con anotaciones `@Insert`, `@Update`, `@Delete`, `@Query`. Room genera la implementación SQL.
3. **`PersonaDatabase.kt`**: Clase abstracta `@Database` que actúa como punto de acceso principal. Usa patrón Singleton.
4. **`PersonaRepository.kt`**: Abstrae el DAO para el ViewModel. Permite cambiar la fuente de datos sin afectar la lógica.

Las consultas retornan `Flow<List<Persona>>`, lo que permite observar cambios en tiempo real.

## Cómo funciona el módulo de voz (TTS)

1. **`TextToSpeechManager.kt`** encapsula toda la lógica de Text-to-Speech:
   - Se inicializa con `TextToSpeech.OnInitListener`
   - Configura el idioma español (México) como preferencia
   - `speakPersona()` construye un texto descriptivo y lo lee en voz alta
   - `shutdown()` libera recursos al destruir la actividad

2. En la **pantalla de detalle**, el botón "Leer datos" invoca `ttsManager.speakPersona(persona)`.

3. El TTS lee: *"Nombre: Juan Pérez. Dirección: Av. Principal 123. Calle: Reforma. Ciudad: Monterrey. Estado: Nuevo León. Código Postal: 64000."*

## Funcionalidades

### CRUD Completo
- **Crear**: Formulario con validaciones (campos obligatorios)
- **Leer**: Lista con `LazyColumn` y pantalla de detalle
- **Actualizar**: Editar cualquier persona existente
- **Eliminar**: Con diálogo de confirmación

### Extras implementados
- **Búsqueda**: Por nombre, ciudad o estado
- **Ordenamiento**: Por nombre o ciudad
- **Modo oscuro**: Soporte automático con Material Design 3
- **Dynamic Color**: Colores del sistema en Android 12+
- **Navegación fluida**: Con Compose Navigation

## Instrucciones para ejecutar

### Requisitos
- Android Studio Hedgehog (2023.1.1) o superior
- JDK 17
- Android SDK 34
- Dispositivo/emulador con Android 7.0+ (API 24+)

### Pasos
1. Clona el repositorio:
   ```bash
   git clone https://github.com/Owgod-Kraken/app-base-de-datos-.git
   ```
2. Abre el proyecto en Android Studio
3. Espera a que Gradle sincronice las dependencias
4. Conecta un dispositivo o inicia un emulador
5. Presiona **Run** (Shift+F10)

### Nota sobre TTS
El módulo de voz requiere un motor TTS instalado en el dispositivo. La mayoría de dispositivos Android incluyen Google TTS por defecto. Si la voz no funciona:
- Ve a **Ajustes > Accesibilidad > Texto a voz**
- Descarga el paquete de idioma español

## Tecnologías

| Tecnología | Versión | Uso |
|---|---|---|
| Kotlin | 1.9.22 | Lenguaje principal |
| Jetpack Compose | BOM 2024.02 | UI declarativa |
| Material Design 3 | Última | Diseño y tema |
| Room | 2.6.1 | Base de datos SQLite |
| Navigation Compose | 2.7.7 | Navegación entre pantallas |
| KSP | 1.9.22-1.0.17 | Procesamiento de anotaciones |
| ViewModel | 2.7.0 | Gestión de estado (MVVM) |
| StateFlow | Coroutines | Flujos reactivos |
| TextToSpeech | Android SDK | Síntesis de voz |
