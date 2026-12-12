# CorpalivMobile – Plataforma de Impacto Social y Vinculación Empresarial

> DSY1105 Desarrollo de Aplicaciones Móviles · Evaluación Parcial 4 · DuocUC

- Repositorio de la app: <https://github.com/Vania-Bustos-Fuentealba/CorpalivMobile>
- Repositorio del backend: <https://github.com/benjamin-encina/corpaliv-backend>
- Historial anterior (oct–nov 2026, PR #1–#6): <https://github.com/Vania-Bustos-Fuentealba/CorpalivApp>

**Contenido:** [1. Nombre del proyecto](#1-nombre-del-proyecto) · [2. Integrantes](#2-integrantes) · [3. Funcionalidades](#3-funcionalidades) · [4. Endpoints utilizados](#4-endpoints-utilizados) · [5. Pasos para ejecutar](#5-pasos-para-ejecutar)

---

## 1. Nombre del proyecto

**CorpalivMobile** (paquete `com.duocuc.corpalivapp`): app Android en Kotlin y Jetpack Compose (Material 3, MVVM) que
centraliza las oportunidades de colaboración, los programas de RSE empresarial y las donaciones para la
**Corporación de Padres y Amigos por el Limitado Visual (CORPALIV)**, la **Escuela Especial Jean Van Dijk** y la red
sociolaboral **Alba Lab**. Se conecta a tres microservicios Spring Boot propios (`corpaliv-backend`) y a una API externa.

---

## 2. Integrantes

| Integrante | GitHub | Aporte principal |
|------------|--------|------------------|
| **Vania Bustos Fuentealba** | `Vania-Bustos-Fuentealba` | Proyecto base Android (tema, recursos, compilación), inicio adaptativo y modelos, listado de oportunidades, integración de la API externa, pruebas MockK |
| **Benjamín Encina** | `benjamin-encina` | Navegación y menú, registro, institución y modo especial, cuenta de administrador y Dashboard, login JWT y CRUD contra los microservicios, script de APK firmado y host configurable, pruebas unitarias, README; backend completo |

Aporte por pull request en este repositorio (cada funcionalidad en su rama, revisada y mergeada por la otra persona):

| PR | Rama | Autor | Aporte |
|----|------|-------|--------|
| #1 | `mobile-base` | Vania | Proyecto base Android con tema, recursos y configuración de compilación |
| #2 | `feature/inicio-modelos` | Vania | Pantalla de inicio adaptativa y modelos base |
| #3 | `feature/navegacion-menu` | Benjamín | Navegación, menú lateral y barras superior e inferior |
| #4 | `feature/registro-institucion` | Benjamín | Registro, institución, modo especial y almacenamiento local |
| #5 | `feature/cuenta-administrador` | Benjamín | Cuenta de administrador con perfil y Dashboard |
| #6 | `feature/oportunidades` | Vania | Listado de oportunidades con tarjeta y ViewModel |
| #7 | `feature/api-externa` | Vania | Cliente Retrofit, servicio, repositorio y pantalla de la API externa |
| #8 | `test/mockk` | Vania | Regla de corrutinas y pruebas MockK de API externa y sesión remota |
| #9 | `feature/login-microservicios` | Benjamín | Login y sesión JWT con `auth-service` |
| #10 | `feature/crud-oportunidades` | Benjamín | CRUD de oportunidades y aportes conectado a los microservicios |
| #11 | `build/script-apk` | Benjamín | Script de APK firmado, cobertura ampliada y host del backend configurable |
| #12 | `test/unitarias-app` | Benjamín | Pruebas de utilidades, modelos, clientes Retrofit, repositorios, navegación y ViewModels |
| #13–#14 | `docs/readme`, `docs/readme-v2` | Benjamín | README de entrega |

> ⏳ **Pendiente del equipo** (solo ustedes pueden completarlo):
> - Tablero de Trello (RNF-10): `PENDIENTE: pegar aquí la URL pública del tablero` (Vania).
> - Capturas de la app, del APK firmado y del `.jks` (solo su ubicación) en `docs/capturas/` (Vania).
> - Agregar a la tabla los PR que falten cuando se mergeen (capturas/Trello, release `v1.0`).

---

## 3. Funcionalidades

| Funcionalidad | Pantalla / ruta | Detalle |
|---------------|-----------------|---------|
| Inicio institucional | `home_page` | Información de Corpaliv en bloques, diseño adaptativo (Compact, Medium, Expanded) con menú lateral y barra inferior en todas las pantallas |
| Quiénes somos | `institucion_page` | Escuela Jan Van Dijk y Alba Lab, leídos desde archivos `.md` en `assets/institucion/` |
| Oportunidades (RSE) | `oportunidades_page` | Listado desde `oportunidades-service` (`GET /api/oportunidades`) |
| Gestión de oportunidades (administrador) | `OportunidadFormScreen` | Crear, editar y eliminar oportunidades contra `oportunidades-service` con el token JWT del administrador |
| Formulario de aporte o postulación | `registro_page` → `resumen_page` | Selector Persona / Empresa, validación en tiempo real (RUN/RUT por formato, correo, teléfono), frecuencia de donación, barra de carga, agradecimiento de 5 segundos y retorno al inicio. Se envía a `aportes-service` (`POST /api/aportes`) |
| Inicio de sesión | `LoginScreen` | Login real contra `auth-service` (`POST /api/auth/login`), token JWT en memoria y rol de la cuenta |
| Perfil | `perfil_page` | Información de la cuenta, badge de rol, foto con **cámara o galería** (`FileProvider`, permiso `CAMERA`) y cierre de sesión |
| Dashboard de administrador | `dashboard_page` | Aportes y postulaciones desde `aportes-service`: listar, marcar como contactado, eliminar y botón «Contactar WhatsApp». Solo rol `ADMINISTRADOR` |
| Aprende sobre inclusión (API externa) | `api_externa_page` → `ArticulosInclusionScreen` (menú lateral «Aprende sobre inclusión») | Artículos de Wikipedia en español sobre discapacidad visual, Braille, bastón blanco, perro guía, tiflotecnología, accesibilidad, RSE y voluntariado: resumen, imagen y enlace «Leer en Wikipedia», con estados de carga, vacío, error, reintento y actualización |
| Modo especial | `ModoEspecialScreen` | Interruptor persistente con DataStore y animaciones de estado |
| Host del backend configurable | `BuildConfig.BACKEND_HOST` | `10.0.2.2` en el emulador (por defecto) o la IP del PC para un celular físico |
| Pruebas y cobertura | — | JUnit, MockK y `kotlinx-coroutines-test`; JaCoCo exige ≥ 80 % (27-11-2026: 139 pruebas, 94 % de instrucciones, 96,7 % de líneas) |

Tecnologías: Kotlin, Jetpack Compose + Material 3, MVVM con `StateFlow`, Retrofit 2 + Gson, Coil, Coroutines y DataStore.

---

## 4. Endpoints utilizados

### 4.1 API externa

| API | URL base | Endpoint | Cliente en la app | Uso |
|-----|----------|----------|-------------------|-----|
| Wikipedia en español (MediaWiki Action API, sin clave) | `https://es.wikipedia.org/` | `GET /w/api.php?action=query&prop=extracts\|pageimages\|info&titles=...` (una sola petición para los 12 temas) | `WikipediaApiService` + `WikipediaApiClient` (Retrofit propio, **sin** el token JWT y con `User-Agent` propio, porque Wikimedia responde `403` al de OkHttp) | Pantalla `ArticulosInclusionScreen` |

El contenido de Wikipedia se publica bajo licencia CC BY-SA 4.0; la pantalla muestra la atribución al final de la lista.

### 4.2 Microservicios propios (`corpaliv-backend`)

La app arma la URL como `http://<BACKEND_HOST>:<puerto>/api/` en `RetrofitClient`. `BACKEND_HOST` vale `10.0.2.2` en el emulador.

**auth-service** · puerto **8083** · `AuthApiService`

| Método | Ruta | Acceso | Uso en la app |
|--------|------|--------|---------------|
| POST | `/api/auth/login` | Público | Iniciar sesión (body `{correo, clave}` → token y datos de la sesión) |

### 4.2 Microservicios (`corpaliv-backend`)

La app arma la URL como `http://<BACKEND_HOST>:<puerto>/api/` en `RetrofitClient` (`BACKEND_HOST` = `10.0.2.2` en el emulador).

| Servicio · puerto | Método | Ruta | Acceso | Uso en la app |
|-------------------|--------|------|--------|---------------|
| auth-service · **8083** | POST | `/api/auth/login` | Público | Iniciar sesión (`{correo, clave}` → token y sesión) |
| oportunidades-service · **8081** | GET | `/api/oportunidades` | Público | Listado de oportunidades |
| | POST | `/api/oportunidades` | Admin | Crear oportunidad |
| | PUT | `/api/oportunidades/{id}` | Admin | Editar oportunidad |
| | DELETE | `/api/oportunidades/{id}` | Admin | Eliminar oportunidad (`204`) |
| aportes-service · **8082** | POST | `/api/aportes` | Público | Enviar aporte (persona o empresa) o postulación |
| | GET | `/api/aportes` | Admin | Listado del Dashboard |
| | PATCH | `/api/aportes/{id}/estado` | Admin | Marcar `CONTACTADO` / `PENDIENTE` |
| | DELETE | `/api/aportes/{id}` | Admin | Eliminar registro (`204`) |

Las rutas de administrador exigen `Authorization: Bearer <token>`: sin token responden `401` y con otro rol `403`.
La lista completa de endpoints del backend está en el README de `corpaliv-backend`.

---

## 5. Pasos para ejecutar

### 5.1 Requisitos

| Para | Necesitas |
|------|-----------|
| App | Android Studio (SDK 35, `minSdk 24`). Gradle 9.6.0 y AGP 9.3.0 vienen con el wrapper; el JDK de la app lo resuelve el toolchain de Gradle |
| Backend | **JDK 21** (no 24) y **Maven 3.9+**. Docker Desktop solo si usas MySQL |

### 5.2 Levantar el backend

```powershell
git clone https://github.com/benjamin-encina/corpaliv-backend.git
```

Sigue la sección 5 del README de `corpaliv-backend` (instalación de JDK 21 y Maven en Windows incluida). Resumen,
con **H2 por defecto** (no hay que instalar base de datos), en **tres terminales** desde la raíz del repositorio:

```powershell
cd auth-service;          mvn spring-boot:run   # terminal 1, puerto 8083
cd oportunidades-service; mvn spring-boot:run   # terminal 2, puerto 8081
cd aportes-service;       mvn spring-boot:run   # terminal 3, puerto 8082
```

Comprueba que responde: `curl.exe http://localhost:8081/api/oportunidades`.

### 5.3 Ejecutar la app

1. Clonar y abrir en Android Studio:
   ```powershell
   git clone https://github.com/Vania-Bustos-Fuentealba/CorpalivMobile.git
   ```
   *File › Open* › carpeta `CorpalivMobile`, y esperar el *Gradle Sync* (crea `local.properties` con `sdk.dir`, ignorado por Git).
2. Iniciar un **emulador** (Device Manager). La app apunta por defecto a `10.0.2.2`, que en el emulador es el
   `localhost` del PC, así que no hay que configurar nada.
3. ▶ **Run 'app'**, o en PowerShell `.\gradlew.bat :app:assembleDebug` (APK en `app\build\outputs\apk\debug\`).
4. Iniciar sesión con la cuenta de demostración: **`admin@corpaliv.cl` / `admin`** (solo entorno académico).
5. Pruebas y cobertura (no necesitan backend ni emulador):
   ```powershell
   .\gradlew.bat :app:testDebugUnitTest :app:jacocoTestReport
   .\gradlew.bat :app:jacocoTestCoverageVerification   # falla si baja de 80 %
   ```
   Informe: `app\build\reports\jacoco\jacocoTestReport\html\index.html`.

### 5.4 Celular físico (opcional)

<!-- ![APK generado](docs/capturas/01-apk-generado.png) -->
<!-- ![APK release](docs/capturas/02-apk-release.png) -->
<!-- ![Archivo .jks](docs/capturas/03-archivo-jks.png) -->
<!-- ![apksigner](docs/capturas/04-apksigner.png) -->
<!-- ![App en el emulador](docs/capturas/05-app-emulador.png) -->

### 6.3 El `.jks` y el repositorio

> ✍️ **Decisión del grupo.** Hoy `.gitignore` excluye `*.jks`, `*.keystore`, `*.p12`, `keystore.properties` y `/app/release/`, por lo que la clave y el APK **no** se suben.

- **Opción A (recomendada): entregar aparte.** El `.jks` real y el APK se entregan por el canal del curso (no por GitHub) y este README solo muestra las capturas. La clave real nunca queda pública.
- **Opción B: llave solo de entrega en el repositorio.** Si la pauta exige un `.jks` funcional dentro del repositorio, generar una clave **nueva y desechable** (no la real), por ejemplo `entrega/corpaliv-entrega.jks`, agregar al final de `.gitignore` la excepción `!entrega/corpaliv-entrega.jks` e indicar aquí su alias y contraseña. Cualquiera que clone el repositorio podrá firmar con ella, así que no debe usarse para publicar la app.

`<Indicar aquí la opción elegida — completar a mano>`

---

## 7. Detalle técnico

### 🚀 Tecnologías y Herramientas

* **Lenguaje:** [Kotlin](https://kotlinlang.org/)
* **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose) con **Material Design 3**
* **Arquitectura:** MVVM (*Model-View-ViewModel*) con estados reactivos (*StateFlow*)
* **Conexión de Red:** [Retrofit 2](https://square.github.io/retrofit/) + **Gson**
* **Carga de Imágenes:** [Coil](https://coil-kt.github.io/coil/) (*Coroutine Image Loader*)
* **Concurrencia:** Kotlin Coroutines

---

### 📁 Estructura del Proyecto

```text
com.duocuc.corpalivapp/
├── data/
│   ├── local/          # EstadoDataStore y RegistroDataStore (DataStore Preferences)
│   ├── model/          # OportunidadModel, Persona, Empleado, ArticuloInclusion (Wikipedia), DTOs de auth y aportes, UsuarioUiState...
│   ├── network/        # Retrofit: RetrofitClient (host configurable, RB-08), ApiService, AuthApiService, AportesApiService, WikipediaApiClient
│   └── repository/     # AuthRepository, OportunidadesRepository, AportesRepository, ArticulosInclusionRepository
├── assets/institucion/ # Textos en Markdown: Corpaliv (Inicio), Escuela Jan Van Dijk y Alba Lab (Quiénes somos)
├── navigation/         # Screen.kt (rutas), NavigationEvent.kt, AppNavigation.kt (NavController + NavHost + ViewModels compartidos)
├── ui/
│   ├── components/     # OportunidadCard, AppTopBar, AppDrawerContent, AppBottomBar, MarkdownText, ImagenInteligente...
│   ├── screens/        # Home, Oportunidades, OportunidadForm (CRUD admin), Institucion, Registro, Resumen,
│   │                   # Login, Dashboard (admin), Perfil, ModoEspecial, ArticulosInclusion (API externa)
│   ├── theme/          # Paleta de colores, tipografía y tema (Material 3)
│   └── viewmodel/      # Oportunidad, OportunidadForm, Dashboard, Usuario, Sesion, Estado, Perfil, Institucion, ArticulosInclusion...
├── util/               # WindowSizeUtils, ArchivosUtils (FileProvider), RutUtils, ContactoUtils
└── MainActivity.kt     # Punto de entrada: llama a AppNavigation()
```

---

### 🧭 Guía 10 - Navegación y estructura visual

Flujo de navegación (MVVM): `Pantalla → MainViewModel (emite NavigationEvent) → AppNavigation (NavController) → destino`.

| Ruta | Pantalla | Componentes de navegación |
|------|----------|---------------------------|
| `home_page` | Inicio adaptativo (Guía 8 y 9) con la información de Corpaliv en bloques | `TopAppBar` + `ModalNavigationDrawer` (Compact/Medium) o `PermanentNavigationDrawer` (Expanded) |
| `oportunidades_page` | Oportunidades y proyectos RSE | `TopAppBar` con flecha de retorno |
| `institucion_page` | Quiénes somos: Escuela Jan Van Dijk y Alba Lab, leídos desde `.md` y mostrados en bloques | Selector de sección (una a cada costado, en azul) |
| `perfil_page` | Mi perfil: pide iniciar sesión y, con la cuenta de administrador, muestra la información general, el badge con el rol, la foto (cámara o galería), la opción Dashboard y cerrar sesión | Menú lateral, sección "Herramientas" |
| `dashboard_page` | Dashboard para administradores: aportes de personas y empresas con su botón "Contactar Whatsapp" | Botón "Dashboard" del perfil (requiere sesión de administrador) |

La `NavigationBar` inferior se declara una sola vez en `AppNavigation` y se muestra en **todas** las pantallas.

Para no repetir opciones, cada destino aparece en un solo lugar (`ui/components/DestinosNavegacion.kt`):

| Dónde | Lista | Opciones |
|-------|-------|----------|
| Barra inferior (`AppBottomBar`) | `destinosNavegacion` | Inicio, Oportunidades, Institución |
| Menú lateral (`AppDrawerContent`), sección «Herramientas» | `destinosFuncionales` | Mi perfil, Modo especial, Aprende sobre inclusión |

---

### 📝 Guía 11 - Formularios, validaciones y paso de información

- `UsuarioUiState` y `UsuarioErrores` modelan el estado del formulario (`data/model`).
- `UsuarioViewModel` guarda el estado en un `MutableStateFlow` y valida con `validarFormulario()`; los errores se corrigen en tiempo real mientras se escribe.
- `RegistroScreen` (`OutlinedTextField`, desplegable de motivo, `Button`, `isError` + `supportingText`) y `ResumenScreen` comparten el **mismo** `UsuarioViewModel`, sin pasar argumentos por la ruta.
- Flujo: `oportunidades_page` → clic en una oportunidad → `registro_page` → barra de carga → `resumen_page` (agradecimiento y aviso de contacto en un día hábil por WhatsApp o teléfono).
- `registro_page` tiene un selector **Persona / Empresa** que cambia los campos sin borrar lo ya escrito. Persona: nombre, apellido, RUN, correo, teléfono (+569) y motivo (aportar o ingresar a programa); si el motivo es "Aportar" se pide además la frecuencia de la donación (única, mensual o anual). Empresa: razón social, dirección comercial, RUT, giro, representante legal y su RUT, correo corporativo y teléfono.
- Al confirmar un aporte (persona que aporta o empresa) se muestra una pantalla de carga y luego, por 5 segundos, el mensaje de agradecimiento antes de volver al inicio. Esos aportes se guardan en el dispositivo (DataStore) y aparecen en el Dashboard.
- La pantalla de acceso usa `iniciarSesionRemoto()` contra `auth-service`; el token JWT y la sesión viven en memoria. El método local `iniciarSesion()` se conserva para las pruebas de la guía anterior y no es el acceso utilizado por la pantalla.
- El RUN y el RUT se validan por formato (`XXXXXXXX-X`); el dígito verificador queda desactivado por ahora (`VERIFICAR_DIGITO_VERIFICADOR` en `RutUtils.kt`).
- Pruebas unitarias en `UsuarioViewModelTest`, `RutUtilsTest` y `MarkdownParserTest`.

### ✨ Guía 12 - Animaciones y estados

- `ModoEspecialScreen`: interruptor persistente con **DataStore Preferences** (`EstadoDataStore` + `EstadoViewModel`).
- Estado derivado con `derivedStateOf`, panel con `rememberSaveable`, carga inicial con `CircularProgressIndicator`.
- Animaciones: `animateColorAsState`, `animateFloatAsState`, `AnimatedContent`, `AnimatedVisibility` y `animateContentSize`.

### 📷 Guía 13 - Recurso nativo: cámara y galería

- `PerfilScreen` usa `rememberLauncherForActivityResult` con `GetContent()` (galería) y `TakePicture()` (cámara) + permiso `CAMERA` en tiempo de ejecución.
- `FileProvider` (`res/xml/file_paths.xml` y `AndroidManifest.xml`) entrega a la cámara un `Uri` temporal seguro.
- `PerfilViewModel` guarda el `Uri?` en un `StateFlow`; `ImagenInteligente` lo muestra en círculo (o un ícono por defecto) y también se reutiliza en la cabecera del menú lateral.
- Probar en un **teléfono físico**; cancelar la galería o la cámara no cierra la app.

---

Ramas de evidencia en el remoto: `feature/navegacion-menu`, `feature/flujo-registro-oportunidad`, `feature/barra-institucion`, `feature/cuenta-administrador` y `feature/actualizacion-proyecto`.

### Pruebas y cobertura

El proyecto usa Gradle Wrapper 9.6.0, Android Gradle Plugin 9.3.0 y el JDK 25 definido
en `gradle/gradle-daemon-jvm.properties`. Configura la ruta del SDK en `local.properties`
o desde Android Studio. Las pruebas unitarias usan JUnit, MockK y `kotlinx-coroutines-test`
y no requieren un backend ni emulador.

Desde la raíz del proyecto, en PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug -Pcorpaliv.backendHost=192.168.1.50
```

En macOS/Linux, usa `bash ./gradlew` en lugar de `.\gradlew.bat`.

- Pruebas: `app/build/reports/tests/testDebugUnitTest/index.html`.
- Cobertura HTML: `app/build/reports/jacoco/jacocoTestReport/html/index.html`.
- Cobertura XML: `app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml`.
- Análisis estático: `app/build/reports/lint-results-debug.html`.

**Cobertura.** La cobertura se mide con JaCoCo sobre el código lógico de la app: ViewModels, repositorios, modelos, DataStore, clientes de red y utilidades. Se excluyen las pantallas y componentes de Jetpack Compose (`ui/screens`, `ui/theme`, barras, menú y tarjetas de `ui/components`, `AppNavigation`), `MainActivity` y las clases generadas (`R`, `BuildConfig`, `ComposableSingletons`), porque son interfaz declarativa que se valida en el emulador y no con pruebas unitarias en la JVM. Las exclusiones están en la lista `exclusionesCobertura` de `app/build.gradle.kts`. La tarea `:app:jacocoTestCoverageVerification` exige un mínimo de 80 % de instrucciones y líneas. Resultado (27-11-2026, 139 pruebas): **94 % de instrucciones, 90 % de ramas y 96,7 % de líneas**.

`ArticulosInclusionViewModelTest` cubre carga, éxito, respuesta vacía, errores, reintentos,
actualización, peticiones simultáneas y cancelación. `ArticulosInclusionRepositoryTest`
cubre la petición única, el orden de los temas con redirecciones, el descarte de artículos
inexistentes o sin resumen, los valores por defecto y la lectura de un JSON real de Wikipedia. `SesionRemotaViewModelTest`
cubre el flujo remoto con respuestas simuladas, el token, la limpieza del formulario
y el cierre de sesión. Se mantienen las pruebas anteriores, y `ClientesRetrofitTest`
comprueba que el `User-Agent` propio se envía sin el token JWT.

La API externa está separada en `data/model/ArticuloInclusion`, `data/network/WikipediaApiService`,
`data/network/WikipediaApiClient` y `data/repository/ArticulosInclusionRepository`.
Su cliente no comparte el interceptor JWT del backend.
La opción «Aprende sobre inclusión» del menú lateral está registrada en `AppNavigation`,
por lo que su ruta abre `ArticulosInclusionScreen` dentro del grafo de navegación.

Los archivos de la API externa, su pantalla y ViewModel, el menú lateral, las
pruebas nuevas y la configuración de compilación incluyen notas en español
junto a las instrucciones. Estas explican los datos, las acciones y las
comprobaciones para facilitar el estudio del proyecto. Se conservan también
los comentarios de las guías anteriores en el resto de las clases.

### APK firmado por script (RNF-09, alternativa)

La `signingConfig` de `release` ya existe en `app/build.gradle.kts` y se usa al compilar por consola (el asistente de Android Studio de la sección 6 no la necesita). La clave nunca se versiona.

**Opción A — script.** En PowerShell, desde la raíz del proyecto:

```powershell
.\scripts\generar-apk-firmado.ps1
# Para celular físico:  .\scripts\generar-apk-firmado.ps1 -BackendHost 192.168.1.50
```

El script localiza `keytool`, crea `%USERPROFILE%\corpaliv-signing\corpaliv-release.jks` si no existe (keytool pide la contraseña y los datos del certificado), pide las contraseñas por consola, las deja solo como variables de entorno de esa sesión, ejecuta `:app:assembleRelease` y verifica la firma con `apksigner` si lo encuentra. Si PowerShell bloquea el script: `powershell -ExecutionPolicy Bypass -File .\scripts\generar-apk-firmado.ps1`.

**Opción B — pasos manuales:**

1. Crear el almacén fuera del repositorio:
   ```powershell
   keytool -genkeypair -keystore $env:USERPROFILE\corpaliv-signing\corpaliv-release.jks -storetype JKS -alias corpaliv-release -keyalg RSA -keysize 3072 -validity 10000
   ```
   (si `keytool` no está en el PATH: `"$env:ProgramFiles\Android\Android Studio\jbr\bin\keytool.exe"`).
2. Copiar `keystore.properties.example` a `keystore.properties` y completar ruta (con `/`), alias y contraseñas, o bien definir las variables de entorno `CORPALIV_STORE_FILE`, `CORPALIV_STORE_PASSWORD`, `CORPALIV_KEY_ALIAS` y `CORPALIV_KEY_PASSWORD`.
3. `.\gradlew.bat :app:assembleRelease`
4. Resultado: `app/build/outputs/apk/release/app-release.apk`. Verificar con `apksigner verify --verbose --print-certs app-release.apk` (en `<Android SDK>\build-tools\<versión>\`).

### 5.5 APK firmado (release)

*Build › Generate Signed App Bundle or APK… › APK*, crear un `.jks` propio **fuera del repositorio** y elegir
**release**. Alternativa por consola: `.\scripts\generar-apk-firmado.ps1`, que pide las contraseñas por teclado.
El `.jks`, `keystore.properties` y el APK están en `.gitignore`: no se suben al repositorio ni se escriben aquí sus contraseñas.
Si al instalar aparece `INSTALL_FAILED_UPDATE_INCOMPATIBLE`, quitar antes la versión debug: `adb uninstall com.duocuc.corpalivapp`.

### 5.6 Problemas frecuentes

| Síntoma | Solución |
|---------|----------|
| La app muestra error al cargar oportunidades o al iniciar sesión | Los 3 servicios deben estar encendidos; en el emulador el host es `10.0.2.2`, no `localhost` |
| Error de Maven o Java al levantar el backend | Ver «Problemas frecuentes» en el README de `corpaliv-backend` (JDK 21, `JAVA_HOME`, Maven) |
| Celular físico no conecta | Misma Wi-Fi, IP correcta en `corpaliv.backendHost` y puertos 8081–8083 abiertos en el firewall |
