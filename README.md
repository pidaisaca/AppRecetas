# AppRecetas

> ABP UT3 — Fase 10 · Programación Multimedia y Dispositivos Móviles (PGL) · 2º DAM · CIFP Villa de Agüimes

| | |
|---|---|
| **Equipo** | [Tu Nombre Apellido] *(trabajo individual)* |
| **Proyecto base** | AppRecetas (versión nativa Kotlin/Jetpack Compose + Room en la rama `master`) |
| **Framework elegido** | Flutter (Dart) |
| **Plataformas objetivo** | Web (Chrome/Edge — principal) + Android (AVD) + Escritorio (Windows/Linux/macOS) + iOS |
| **Fuente de datos** | API REST pública **TheMealDB** (sin clave de API) + persistencia local **`shared_preferences`** |
| **Vídeo (4–5 min)** | [Enlace al vídeo] |
| **Mockups UT1** | [Enlace a Figma] |

## 1. Descripción

**AppRecetas** es la versión multiplataforma de la aplicación de recetas desarrollada originalmente en Kotlin/Jetpack Compose para la UT2. Permite explorar recetas reales con fotografías obtenidas desde **TheMealDB**, filtrarlas por categoría, texto, tiempo máximo, dificultad y preferencias, consultar ingredientes y pasos detallados, iniciar sesión con control de intentos fallidos y roles (`usuario_normal`, `usuario_premium`, `admin`), guardar favoritas y crear/editar/eliminar recetas propias almacenadas localmente.

La versión nativa original se conserva intacta en la rama `master`, mientras que esta rama (`multiplataform`) sustituye la raíz del proyecto por la implementación completa en Flutter.

### Requisitos mínimos cubiertos

- [x] Estructura limpia: pantallas separadas de widgets, modelos, servicios, repositorio y providers (sin llamadas HTTP ni persistencia en `build()`)
- [x] Pantallas navegables con paso de parámetros (`go_router`: `/home`, `/search`, `/favorites`, `/profile`, `/login`, `/recipe/:id`, `/recipe-form`, `/recipe-form/:id`), fieles a la identidad visual de la UT1/UT2
- [x] Datos dinámicos reales (API REST **TheMealDB** + persistencia local estructurada con **`shared_preferences`**)
- [x] Multimedia y adaptación visual responsive (`Image.network` con carga y fallback, `LayoutBuilder` con `NavigationBar` móvil / `NavigationRail` ancho y cuadrícula adaptativa de 1/2/3 columnas)
- [x] Compilación Web verificada (`flutter build web`), análisis estático sin incidencias (`flutter analyze`) y suite de tests (`flutter test` — 5/5 OK)
- [ ] Ejecución verificada con capturas en Android (AVD) y Chrome/Edge *(pendiente de instalar `cmdline-tools` / aceptar licencias SDK y añadir capturas en `docs/img/`)*
- [x] `.gitignore` estándar de Flutter configurado

## 2. Cómo arrancar el proyecto

### Requisitos previos

| Herramienta | Versión usada |
|---|---|
| Flutter SDK | `3.50.4` (channel `stable`) |
| Dart SDK | `3.14.4` |
| DevTools | `2.61.0` |
| Navegador Web | Google Chrome `149.0.7827.201` / Microsoft Edge `159.0.4402.78` |
| Visual Studio Build Tools | `2019 16.11.47` (opcional, para compilar Windows Desktop) |
| Emuladores AVD detectados | `Pixel_9` · `Medium_Phone_API_37.0` |

> **Nota sobre Android y Windows Desktop:** En el entorno actual `flutter doctor` advierte que falta el componente `cmdline-tools` en Android SDK (necesario para aceptar licencias con `flutter doctor --android-licenses`), y en Windows la compilación con plugins nativos requiere activar el **Modo de desarrollador** (`start ms-settings:developers`). La compilación y ejecución en **Web** funciona de inmediato sin requisitos extra.

### Instalación y ejecución

```bash
git clone [url-del-repositorio]
cd AppRecetas
git checkout multiplataform

# Instalar dependencias
flutter pub get

# Ejecutar en Web (plataforma principal)
flutter run -d chrome

# Ejecutar en Android (emulador AVD)
flutter emulators --launch Pixel_9
flutter run -d android

# Ejecutar en Escritorio Windows (requiere Modo desarrollador activado)
flutter run -d windows

# Verificación estática, tests y compilación Web
flutter analyze
flutter test
flutter build web
```

### Dependencias principales

| Librería | Versión | Para qué se usa |
|---|---|---|
| `material_ui` | `^1.1.0` | Sistema de diseño Material 3 (Flutter 3.50+) |
| `provider` | `^6.1.6` | Gestión de estado reactiva (`ChangeNotifier`, `MultiProvider`) |
| `go_router` | `^18.2.1` | Navegación declarativa con shell persistente y paso de parámetros (`/recipe/:id`) |
| `http` | `^1.7.0` | Peticiones REST a TheMealDB API |
| `shared_preferences` | `^2.5.6` | Persistencia multiplataforma (sesión, usuarios, favoritos, búsquedas recientes y recetas propias) |
| `crypto` | `^3.0.8` | Hash SHA-256 de contraseñas (equivalente a `SecurityUtils.kt`) |

### Configuración / Cuentas de prueba

La API **TheMealDB** (`https://www.themealdb.com/api/json/v1/1`) es pública y **no requiere clave de API ni archivo `.env`**.

Al iniciar por primera vez se cargan localmente las siguientes cuentas de prueba (contraseña `1234`, almacenada únicamente como hash SHA-256):

| Usuario | Correo | Rol | Regla de negocio |
|---|---|---|---|
| Lucía Martín | `lucia@recetas.com` | `usuario_premium` | Recetas propias ilimitadas |
| Juan Normal | `juan@recetas.com` | `usuario_normal` | Máximo 5 recetas propias |
| María Admin | `maria@recetas.com` | `admin` | Recetas propias ilimitadas y edición global |

## 3. Arquitectura y gestión de estado

```text
lib/
├── main.dart                         # Punto de entrada, MultiProvider y MaterialApp.router
├── config/
│   ├── app_theme.dart                # Paleta Figma y ThemeData Material 3
│   └── app_router.dart               # Rutas go_router (StatefulShellRoute + detalle + formulario)
├── models/                           # Modelos puros Dart con Null Safety
│   ├── complexity.dart
│   ├── ingredient.dart
│   ├── recipe.dart
│   ├── recipe_category.dart
│   ├── recipe_step.dart
│   └── user.dart
├── services/                         # Acceso a red, almacenamiento local y criptografía
│   ├── recipe_api_service.dart       # Cliente HTTP para TheMealDB con timeouts y try/catch
│   ├── local_storage_service.dart    # shared_preferences (Android/Web/Windows)
│   └── security_utils.dart           # SHA-256 con crypto
├── repositories/
│   └── recipe_repository.dart        # Fuente única de verdad (API + local + reglas de negocio)
├── providers/                        # Estado reactivo (equivalente a ViewModel + StateFlow)
│   ├── auth_provider.dart            # Sesión, login/bloqueo, registro, favoritos, cupo por rol
│   └── recipe_provider.dart          # Catálogo, categorías, filtros reales, búsqueda y CRUD
├── screens/                          # Pantallas (solo UI)
│   ├── main_shell_screen.dart        # NavigationBar (móvil) / NavigationRail (ancho >= 700 px)
│   ├── home_screen.dart              # Hero card, categorías circulares y listado/grid responsive
│   ├── search_screen.dart            # Buscador, historial y filtros reales
│   ├── favorites_screen.dart         # Favoritos persistidos (requiere sesión)
│   ├── recipe_detail_screen.dart     # Detalle responsive (ingredientes, pasos, editar/eliminar)
│   ├── add_edit_recipe_screen.dart   # Formulario validado de alta/edición con límite de rol
│   ├── profile_screen.dart           # "Mi cocina" con estadísticas reales
│   └── login_screen.dart             # Login/registro con bloqueo 3 intentos / 5 min
└── widgets/                          # Componentes reutilizables
    ├── hero_recipe_card.dart
    ├── horizontal_recipe_card.dart
    ├── network_recipe_image.dart     # Image.network con loadingBuilder y errorBuilder
    └── state_feedback_widgets.dart   # Estados de carga, error con reintento y vacío
```

- **Patrón seguido:** `Screens / Widgets` → `Providers (ChangeNotifier)` → `RecipeRepository` → `RecipeApiService` (TheMealDB) + `LocalStorageService` (`shared_preferences`). Ningún widget ejecuta peticiones HTTP ni lecturas de disco dentro de `build()`.
- **Gestión de estado:** `Provider` (`AuthProvider` y `RecipeProvider`) conectado con `ChangeNotifierProxyProvider` para sincronizar automáticamente el modo invitado al iniciar o cerrar sesión.
- **Navegación y paso de parámetros:** `go_router` con `StatefulShellRoute.indexedStack` (mantiene el estado de las 4 pestañas) y rutas de nivel superior `/login`, `/recipe/:id` y `/recipe-form/:id`.
- **Multimedia y diseño responsive:** Imágenes remotas reales mediante `Image.network` con indicador de carga y fallback gráfico; `LayoutBuilder` / `SliverLayoutBuilder` adaptan tanto la navegación (`NavigationBar` vs `NavigationRail`) como la distribución (1 columna en móvil, 2–3 columnas en Web/Escritorio y vista de detalle en 2 columnas a partir de 820 px).

## 4. Capturas: mockups UT1 vs. app

> Coloca las capturas finales en `docs/img/` con estos nombres para que se rendericen automáticamente en GitHub/GitLab.

| Pantalla | Mockup UT1 | Android (AVD) | Web (Chrome) |
|---|---|---|---|
| Listado (`Home`) | ![](docs/img/mockup_listado.png) | ![](docs/img/android_listado.png) | ![](docs/img/web_listado.png) |
| Detalle (`RecipeDetail`) | ![](docs/img/mockup_detalle.png) | ![](docs/img/android_detalle.png) | ![](docs/img/web_detalle.png) |
| Formulario (`AddEditRecipe`) | ![](docs/img/mockup_form.png) | ![](docs/img/android_form.png) | ![](docs/img/web_form.png) |

**Diferencias respecto al mockup y su motivo:**
- Las ilustraciones vectoriales locales de Android (`res/drawable/*.xml`) se sustituyeron por fotografías reales obtenidas desde **TheMealDB API** mediante `Image.network`.
- Se añadió la pantalla de formulario (`AddEditRecipeScreen`) para cubrir el alta/edición de recetas propias y aprovechar la regla de negocio del límite de 5 recetas por rol.
- Los filtros de *"Afina tu búsqueda"* en `SearchScreen` ahora filtran realmente los resultados por tiempo máximo, dificultad, temporada y recetas propias.

## 5. Comparativa: Nativo (Kotlin/Compose) vs. Flutter

| Aspecto | Nativo (UT2 — rama `master`) | Flutter (UT3 — rama `multiplataform`) | Valoración |
|---|---|---|---|
| Estructura de archivos | Módulos Android (`app/src/main/java/...`, `res/`) | Raíz unificada (`lib/` + carpetas por plataforma `android/`, `web/`, `windows/`, etc.) | Flutter simplifica compartir lógica y UI en una sola base de código |
| Gestión de estado | `RecipeViewModel` (`AndroidViewModel`) + `StateFlow` + `collectAsState()` | `AuthProvider` / `RecipeProvider` (`ChangeNotifier`) + `context.watch()` | Curva de aprendizaje similar y separación de responsabilidades muy clara |
| Navegación | `Navigation Compose` (`NavHost` + `sealed class Screen`) | `go_router` (`StatefulShellRoute` + parámetros de ruta `:id`) | Equivalencia casi 1:1; `go_router` además sincroniza la URL del navegador en Web |
| Adaptar los mockups de la UT1 | Material 3 (`Color.kt`, `Theme.kt`, `LazyColumn`, `LazyRow`) | `ThemeData` Material 3 (`material_ui`), `CustomScrollView`, `LayoutBuilder` | Muy rápido portar paleta y componentes; `LayoutBuilder` facilita Web/Escritorio |
| Persistencia / datos | Room (SQLite local, DAOs, 10 entidades) | TheMealDB REST API + `shared_preferences` (multiplataforma) | `shared_preferences` evita las limitaciones de `sqflite` en Web y Windows |
| Recarga en caliente | Compose Live Edit / recompilación Gradle | Hot Reload / Hot Restart en segundos | Flutter agiliza notablemente el ajuste visual |

### Evidencias de rendimiento

| Medida | Nativo (Kotlin/Compose) | Flutter | Cómo se midió |
|---|---|---|---|
| Compilación inicial Web (`build web`) | N/A | **33,7 s** (`35,28 s` total CLI) | `Stopwatch` en PowerShell (`flutter build web`) |
| Tamaño del bundle Web (`build/web`) | N/A | **40,7 MB** (iconos Material reducidos 99,6%: 1,6 MB → 7 KB) | `Get-ChildItem -Recurse` en `build\web` |
| Wasm dry run Web | N/A | **Exitoso** | Salida oficial de `flutter build web` |
| Análisis estático y tests unitarios/widget | [Completar] | `flutter analyze`: **0 issues** (`7,1 s`) · `flutter test`: **5/5 OK** | Salida de CLI |
| Tiempo de primer arranque en AVD | [Medir y completar] | [Medir y completar] | Cronómetro / logcat |
| Tamaño del APK debug / release | [Medir y completar] | [Medir y completar] | `app/build/outputs/apk/` vs `build/app/outputs/flutter-apk/` |

### Conclusión

Elegiría **Flutter** cuando se necesita lanzar una misma interfaz cuidada en **móvil, Web y escritorio** manteniendo una sola base de código y aprovechando el ciclo rápido de Hot Reload. Optaría por **nativo (Kotlin/Jetpack Compose)** cuando el proyecto requiere integración profunda con APIs exclusivas de Android, widgets del sistema, mínimo tamaño de APK o persistencia relacional avanzada con Room sin capas intermedias.

## 6. Uso de IA

| | |
|---|---|
| **Herramientas utilizadas** | Asistente de IA integrado en Android Studio (Gemini) |

### Consultas o partes en las que se pidió ayuda

| Parte del proyecto | Qué se preguntó (resumen) | ¿Se usó la respuesta? |
|---|---|---|
| Planificación y arquitectura | Lectura de requisitos UT3, propuesta de fuente de datos multiplataforma y migración de la raíz Kotlin a Flutter | Sí |
| Modelos, servicios y providers | Diseño de `RecipeApiService` (TheMealDB), `LocalStorageService` (`shared_preferences`), `RecipeRepository` y `AuthProvider`/`RecipeProvider` | Sí |
| UI responsive y navegación | Implementación de `go_router` con `StatefulShellRoute`, `NavigationBar`/`NavigationRail`, tarjetas reutilizables y formulario CRUD | Sí |
| Pruebas y documentación | Tests unitarios de bloqueo de login, hash SHA-256, mapeo JSON, límite de rol, widget test y redacción del `README.md` | Sí |

### Correcciones manuales

| Qué generó la IA | Problema | Cómo se corrigió y se adaptó al proyecto |
|---|---|---|
| Imports `package:flutter/material.dart` | En **Flutter 3.50.4** (deprecado tras v3.47.0), `flutter analyze` emitió avisos `deprecated_member_use` recomendando `package:material_ui/material_ui.dart` | Se migraron todos los archivos en `lib/` a `package:material_ui/material_ui.dart`, dejando `flutter analyze` en **0 incidencias** |
| Llamada `context.read()` tras `await` en `RecipeDetailScreen` | Aviso `use_build_context_synchronously` tras esperar `showDialog` | Se capturaron las referencias de `RecipeProvider` y `AuthProvider` antes del `await` y se mantuvo la guarda `mounted` |
| Estrategia de base de datos local | `sqflite` no funciona de forma directa en Web/Windows | Se sustituyó por **TheMealDB API** + **`shared_preferences`** para compatibilidad multiplataforma real sin configuración FFI |
| Detección de Flutter SDK | `flutter` no estaba en el `PATH` del entorno integrado | Se localizó la instalación en `C:\Users\Pidaisaca\develop\flutter\bin` y se validaron las versiones instaladas con `flutter doctor -v` |

> Este apartado no incluye claves de API ni credenciales privadas.

## 7. Planificación y reparto

| Hito | Fecha | Estado | Commit / evidencia |
|---|---|---|---|
| Sesión 3: proyecto Flutter creado, Git y navegación base | [dd/mm] | ✅ | Rama `multiplataform` (`lib/config/app_router.dart`, `lib/providers/`) |
| Sesión 6: datos reales (TheMealDB), UI responsive y filtros | [dd/mm] | ✅ | `HomeScreen`, `SearchScreen`, `RecipeDetailScreen`, `AddEditRecipeScreen`, `build web` OK |
| Sesión 9: capturas, métricas AVD, vídeo y defensa | [dd/mm] | ⏳ | Pendiente de añadir capturas en `docs/img/`, métricas AVD y enlace al vídeo |

| Integrante | Tareas principales |
|---|---|
| [Tu Nombre Apellido] *(individual)* | Migración completa Kotlin → Flutter, integración TheMealDB + `shared_preferences`, UI responsive, pruebas, documentación y vídeo |

### Problemas encontrados y cómo se resolvieron

- **`flutter` no reconocido en la terminal del IDE** → Se localizó el SDK en `C:\Users\Pidaisaca\develop\flutter\bin` y se invocó directamente.
- **Drawables XML de Android no compatibles con Flutter** → Se sustituyeron por fotografías reales obtenidas desde **TheMealDB API** con `Image.network` y fallback visual.
- **Aviso de `cmdline-tools` faltante en Android SDK** → Documentado en requisitos previos; Web y tests corren correctamente y se requiere instalar `cmdline-tools` para compilar APK desde CLI.
- **Aviso de symlinks en Windows** → Documentado que `flutter run -d windows` con plugins requiere activar el Modo de desarrollador.
- **Aviso de obsolescencia de `package:flutter/material.dart` en Flutter 3.50.4** → Migrado a `package:material_ui/material_ui.dart` hasta dejar `flutter analyze` limpio.
