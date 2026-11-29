# AppRecetas - MVP

**Programación Multimedia y Dispositivos Móviles — 2º DAM**  
**Unidad de Trabajo 2 (UT2): Implementación de la App con Jetpack Compose, MVVM y Room**

---

## Descripción del Proyecto

**AppRecetas** es un Producto Mínimo Viable (MVP) desarrollado en Android nativo mediante **Jetpack Compose**, el patrón arquitectónico **MVVM (Model-View-ViewModel)** y la librería de persistencia **Room**. 

La aplicación adopta un modelo de negocio **Freemium / Guest Mode**:
* **Modo Invitado**: Cualquier usuario puede abrir la aplicación, explorar categorías y ver recetas gratuitas sin necesidad de autenticarse.
* **Modo Usuario Autenticado**: Al iniciar sesión, el usuario desbloquea el catálogo completo de recetas, la gestión de recetas favoritas persistentes por usuario y su perfil personalizado.

---

## Conceptualización Inicial y Primeras Ideas

Durante la fase de diseño inicial de la UT1 (`Aplicación de recetas.txt`), se definieron las bases estructurales del proyecto:

* **Estructura de Navegación Propuesta**:
  * Barra de navegación inferior (`BottomBar`): Inicio, Búsqueda, Favoritos y Perfil.
  * Botón de perfil directo en la barra superior.
  * Carrusel de filtros horizontales para navegación por categorías gastronómicas.
* **Modelo de Negocio e Idea Principal**:
  * Implementar el concepto de *"Recetas de invitado"* para permitir al usuario explorar la app sin barreras de registro.
  * Bloqueo estratégico de funciones avanzadas (favoritos, listas de compra, recetas exclusivas) hasta que el usuario inicie sesión.
* **Diseño de Base de Datos Relacional (SQLite / Room)**:
  * Diseño completo de tablas: `Usuarios`, `Roles`, `Ingredientes`, `Recetas`, `PasosReceta`, `LogsUsuario`, `CategoriaReceta`, `ListaCompra` y tablas pivote para relaciones N:M (`RecetaIngredientes`, `CategoriaRecetaReceta`, `ListaCompraIngredientes`, `FavoritosUsuarios`).

---

## Alcance del MVP Implementado

Se han materializado los mockups y el diseño planteados en la UT1 en las siguientes **6 pantallas principales**:

1. **Pantalla de Inicio (`HomeScreen`)**:
   * Carrusel horizontal de categorías (`LazyRow` con `FilterChip`).
   * Receta destacada de la semana y recetas de temporada.
   * Tarjetas informativas de recetas gratuitas y bloqueadas.
2. **Pantalla de Búsqueda (`SearchScreen`)**:
   * Buscador en tiempo real por nombre de receta o por ingredientes.
   * Panel de filtros por **Tiempo Máximo** (15 min, 30 min, 45+ min) y **Dificultad** (Fácil, Media, Avanzada).
   * Píldoras de búsquedas frecuentes.
3. **Pantalla de Detalle de Receta (`RecipeScreen`)**:
   * Cabecera con imagen del plato y botones flotantes para volver o marcar favorito.
   * Ficha técnica (Tiempo de preparación, Raciones y Dificultad).
   * Lista de ingredientes interactivas con `Checkbox` para marcar/tachar productos durante la cocina.
   * Pasos de preparación numerados paso a paso.
4. **Pantalla de Favoritos (`FavoritesListScreen`)**:
   * Muestra las recetas guardadas por el usuario actual en la base de datos de Room de forma reactiva mediante `Flow`.
   * Si se accede como invitado, muestra una pantalla de bloqueo invitando a iniciar sesión.
5. **Pantalla de Login y Registro (`LoginScreen`)**:
   * Formulario alternable entre Inicio de Sesión y Registro con validación de campos.
   * Sistema de seguridad con **hasheo SHA-256** de contraseñas (`SecurityUtils`).
   * Control de **bloqueo temporal de cuenta** (5 minutos) tras superar 3 intentos fallidos de inicio de sesión (`login_attempts` y `unblock_time`).
6. **Pantalla de Perfil de Usuario (`UserProfileScreen`)**:
   * En modo invitado: tarjeta informativa clara indicando el estado y botón para acceder.
   * En usuario logueado: datos personales, recuento real de recetas favoritas guardadas en Room y roles de usuario (`admin`, `usuario_normal` con límite de 5 recetas creadas, `usuario_premium`).

---

## Puntos Pendientes y Roadmap Futuro (Planificación UT3 / UT4)

Con el fin de mantener un enfoque riguroso en el **Producto Mínimo Viable (MVP)** acorde al temario de la UT2, las siguientes funcionalidades de la conceptualización inicial han quedado planificadas para las siguientes unidades del curso:

1. **Formulario de Creación de Recetas Propias por el Usuario (`AñadirRecetaScreen`)**:
   * Permitir a los usuarios registrados crear y publicar sus propias recetas familiares,con la intención de tener un repositorio público de recetas de usuario.
2. **Lista de la Compra Interactiva Persistente (`ListaCompraScreen`)**:
   * Generación automática de la lista de la compra desde los ingredientes de las recetas seleccionadas.
3. **Planificador Semanal de Menús y Recordatorios de Cocina**:
   * Calendario de recetas organizadas por días de la semana con notificaciones del sistema.
4. **Autenticación Externa / Social Login (Google Sign-In / OAuth)**:
   * Acceso rápido mediante cuenta de Google/Gmail.
5. **Módulo de Comunidad y Moderación Social (Social Feed)**:
   * Muro comunitario para compartir fotos de platillos y moderación de contenido por parte del usuario `admin`.

---

## Arquitectura y Tecnologías Utilizadas

El proyecto respeta de forma estricta los principios de arquitectura limpia de Android:

* **UI (Interfaz de Usuario)**: Declarativa con **Jetpack Compose**, componentes de **Material 3** y paleta de colores gastronómica personalizada (`ForestGreen`, `WarmCream`, `MintSoft`).
* **Navegación**: Gestionada con `Navigation Compose` mediante una `sealed class Screen` que soporta rutas simples y paso de parámetros (`recipe/{recipeId}`).
* **Patrón MVVM**:
  * **View**: Composables pasivos que observan el estado.
  * **ViewModel**: Instancia de `RecipeViewModel` que gestiona el estado asíncrono con `StateFlow` y `viewModelScope`.
  * **Inyección de Dependencias**: Implementación nativa mediante **Inyección Manual (`AppContainer`)** e instanciación con **`ViewModelProvider.Factory`** (`RecipeViewModelFactory`), cumpliendo con la prohibición de frameworks externos como Hilt/Koin.
* **Persistencia con Room**:
  * **Base de Datos**: `AppDatabase` (Singleton, versión con migración destructiva para desarrollo y *DatabaseCallback* para la población inicial de datos).
  * **Entidades (`@Entity`)**: Estructura relacional completa en `AppEntities.kt` (`UserEntity`, `RecipeEntity`, `RolEntity`, `IngredientEntity`, `CategoryEntity`, `StepEntity`, `FavoriteEntity`, `UserLogEntity` y tablas pivote).
  * **DAOs (`@Dao`)**: Operaciones CRUD completas con consultas reactivas mediante **`Flow`** de Kotlin para que la interfaz se actualice automáticamente en tiempo real.

---

## Estructura del Proyecto

```
com.example.recetas/
├── MainActivity.kt                      # Actividad principal con Jetpack Compose
├── RecetasApplication.kt                # Aplicación global que sostiene el AppContainer
│
├── data/
│   ├── RecipeRepository.kt              # Repositorio (Mapeador entre Room y Modelos de Dominio)
│   ├── di/
│   │   └── AppContainer.kt              # Contenedor de Inyección de Dependencias
│   └── local/
│       ├── AppDatabase.kt               # Base de datos de Room (Version 5 con Seeding)
│       ├── dao/                         # Interfaces DAO (RecipeDao, UserDao)
│       └── entities/                    # Entidades de Room (AppEntities.kt)
│
├── model/                               # Modelos de dominio de la UI (User, Recipe, Category, etc.)
├── navigation/                          # Definición de rutas y NavHost (Screen, AppNavigation)
├── util/                                # Utilidades de seguridad (SecurityUtils para SHA-256)
└── ui/
    ├── components/                      # Componentes Compose reutilizables (RecipeCard, HorizontalRecipeCard)
    ├── screens/                         # Pantallas de la aplicación (Home, Search, Recipe, Login, Profile)
    ├── themes/                          # Tema Material 3, colores y tipografías
    └── viewmodel/                       # RecipeViewModel y RecipeViewModelFactory
```

---

## Prototipo de Base de Datos

Se presenta el primer prototipo de base de datos de la apliación.

![Prototipo de Base de Datos](PrototipoDB.png)

---

## Comparativa Visual (Mockup UT1 vs. App Real UT2)

| Pantalla | Mockup UT1 | Captura Real UT2 (Diseño Actual) |
| :--- | :---: | :---: |
| **Inicio (`HomeScreen`)** | <img src="images/originalMock/inicio.png" width="220" alt="Mockup Inicio" /> | <img src="images/currentDesign/inicio.png" width="220" alt="Diseño actual Inicio" /> |
| **Búsqueda (`SearchScreen`)** | <img src="images/originalMock/busqueda.png" width="220" alt="Mockup Búsqueda" /> | <img src="images/currentDesign/busqueda.png" width="220" alt="Diseño actual Búsqueda" /> |
| **Detalle (`RecipeScreen`)** | <img src="images/originalMock/receta.png" width="220" alt="Mockup Detalle" /> | <img src="images/currentDesign/receta.png" width="220" alt="Diseño actual Detalle" /> |
| **Favoritos (`FavoritesListScreen`)** | <img src="images/originalMock/favoritos.png" width="220" alt="Mockup Favoritos" /> | <img src="images/currentDesign/favoritos.png" width="220" alt="Diseño actual Favoritos" /> |
| **Perfil (`UserProfileScreen`)** | <img src="images/originalMock/perfil.png" width="220" alt="Mockup Perfil" /> | <img src="images/currentDesign/perfil.png" width="220" alt="Diseño actual Perfil" /> |

---

## Uso de Inteligencia Artificial (AI Log)

En cumplimiento con la normativa de la asignatura, se detalla el uso de herramientas de IA generativa en el desarrollo de esta práctica:

* **Herramientas utilizadas**: Asistente integrado de Android Studio (Gemini / Claude / ChatGPT).
* **Tareas concretas en las que ha intervenido**:
  1. **Planificación y Diseño de la Base de Datos**: Asistencia en la definición del esquema relacional en Room con claves foráneas y tablas pivote N:M (`RecetaIngredientes`, `CategoriaRecetaReceta`).
  2. **Resolución de asincronía en el primer inicio**: Diagnóstico y refactorización a consultas reactivas con **`Flow` de Kotlin** en las interfaces DAO de Room para garantizar que la interfaz se actualice de inmediato tras la población inicial (*seeding*) de datos.
  3. **Inyección de Dependencias Novedosa**: Creación del contenedor de dependencias manual `AppContainer` y la fábrica `RecipeViewModelFactory` evitando frameworks externos no permitidos.
  4. **Hasheo de contraseñas**: Implementación de la clase de utilidad `SecurityUtils` para encriptar en SHA-256 las contraseñas guardadas en la entidad `UserEntity`.
* **Verificación y Autoría**: Todo el código generado por IA fue revisado, probado, adaptado al estándar del proyecto y verificado mediante la compilación y pruebas de ejecución en el emulador.

---

## Credenciales de Prueba

| Correo Electrónico | Contraseña | Rol de Usuario | Permisos / Características |
| :--- | :---: | :---: | :--- |
| `lucia@recetas.com` | `1234` | **`usuario_premium`** | Acceso a recetas ilimitadas y catálogo completo. |
| `juan@recetas.com` | `1234` | **`usuario_normal`** | Acceso al catálogo completo y límite de 5 recetas creadas. |
| `admin@recetas.com` | `1234` | **`admin`** | Permisos totales de administración. |
