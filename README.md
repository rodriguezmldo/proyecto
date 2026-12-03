# Apoyo Emocional Estudiantil (`PROYECTO_MOBILES`)

## 1. Nombre y descripción del proyecto

**Apoyo Emocional Estudiantil** es una aplicación móvil nativa para Android desarrollada en Java con XML, diseñada para acompañar a estudiantes en el seguimiento diario de su bienestar emocional, el registro de evaluaciones de estrés académico, la práctica de ejercicios de respiración y relajación, la organización de eventos personales en un calendario interactivo y el acceso rápido a redes de apoyo y líneas de emergencia.

La aplicación integra persistencia local relacional mediante **SQLite**, sincronización automática en segundo plano con un servicio REST mediante **Volley**, un sistema de notificaciones internas y del sistema, y un menú circular flotante con acceso rápido (**Emotional Quiz Fast**).

---

## 2. Problemática que atiende

Durante la etapa escolar y universitaria, las y los estudiantes suelen enfrentar sobrecarga de entregas, periodos de exámenes, presión académica y situaciones personales que pueden desencadenar ansiedad, enojo, tristeza o agotamiento emocional. Con frecuencia no cuentan con una herramienta privada, sencilla e inmediata que les permita:

- Identificar y registrar sus emociones sin formularios invasivos.
- Relacionar su estado emocional con sus fechas de actividades y exámenes.
- Acceder de manera inmediata a ejercicios breves de respiración o relajación en momentos de tensión.
- Tener a la mano contactos de confianza, centros de atención psicológica y teléfonos de emergencia.

---

## 3. Objetivo general

Brindar a estudiantes una aplicación móvil funcional, estable y responsiva para el seguimiento emocional y el manejo del estrés y la ansiedad, combinando una interfaz serena y accesible con almacenamiento local confiable en **SQLite** y sincronización REST mediante **Volley**.

---

## 4. Funcionalidades principales

- **Autenticación convencional:** Inicio de sesión con contraseña alfanumérica y caracteres especiales (con botón para mostrar u ocultar la contraseña) validada contra SQLite, además de registro de nuevas cuentas con fecha de nacimiento mediante escritura manual autoformateada (`DD/MM/AAAA`) o calendario sincronizado (almacenada en formato ISO `AAAA-MM-DD`) y campos `Teléfono` e `Institución` opcionales inicialmente.
- **Pantalla principal (Home):** Saludo personalizado, tarjeta interactiva de consejos diarios (cacheados en SQLite y actualizados vía Volley), acceso a **Notificaciones** con indicador de no leídas, calendario trimestral interactivo con eventos personales y gráfica resumen general con botón **"Ver más"** e interacción directa hacia Estadísticas.
- **Emotional Quiz Fast:** Acceso rápido mediante pulsación prolongada en el botón central de la barra inferior para registrar cualquiera de las 5 emociones definitivas con fecha y hora exactas.
- **Checking ampliado:** Evaluación emocional compuesta por selector de las 5 emociones (con resaltado/difuminado visual), **5 preguntas de opción múltiple** y **5 preguntas abiertas** guardadas en formato JSON estructurado.
- **Estadísticas reales desde cero:** Gráfica de distribución emocional en porcentajes reales (calculados exclusivamente sobre registros emocionales válidos de Emotional Quiz Fast y Checking, sin doble conteo) y métricas independientes de sesiones de respiración y ejercicios completados.
- **Historial separado y de solo consulta:** Dos filtros opuestos (**Mes** a la izquierda y **Emociones / Respuestas de Checking** a la derecha), pantalla dedicada de detalle completo para cada Checking y eliminación con confirmación (sin edición de registros históricos).
- **Ayuda y atención inmediata (`!`):** Botón flotante de crisis en tonos terracota que abre acceso rápido a ejercicios interactivos de **Respiración** (con reloj animado y control de velocidad), carrusel de **Ejercicios** (con registro de actividades completadas), **Mis Contactos** (CRUD completo + marcado directo), **Centro de Ayuda** y **Teléfonos de Ayuda**.
- **Información y Privacidad:** Pantalla de **Información** exclusivamente de consulta con indicador **"Información completa"** / **"Falta información"**; edición centralizada en **Privacidad** (nombre, teléfono, institución, dirección, contraseña e interruptor de notificaciones) y **punto rojo sincronizado** tanto en el icono de **Configuración** como en el acceso a **Información** mientras existan campos requeridos pendientes.

---

## 5. Tecnologías utilizadas

| Tecnología / Dependencia | Versión / Detalle | Uso en el proyecto |
|---|---|---|
| **Android SDK** | `minSdk 24` · `compileSdk 37` · `targetSdk 37` | Plataforma objetivo |
| **Java** | Java 11 (`sourceCompatibility` / `targetCompatibility`) | Lenguaje principal del proyecto |
| **AndroidX AppCompat** | `1.8.0` | Compatibilidad de Activities y componentes UI |
| **Material Components** | `1.14.0` | Estilos base, elevaciones y controles modernos |
| **ConstraintLayout** | `2.2.2` | Diseño adaptable y responsivo |
| **Activity KTX** | `1.13.0` | Manejo moderno de `OnBackPressedDispatcher` y permisos |
| **SQLite (`SQLiteOpenHelper`)** | Nativo de Android (BD versión `3`) | Persistencia local relacional con transacciones |
| **Volley** | `com.android.volley:volley:1.2.1` | Consumo de servicios web REST (GET, POST, PUT, DELETE) |
| **JUnit / AndroidX Test** | `junit 4.13.2` · `ext-junit 1.3.0` · `espresso-core 3.7.0` | Pruebas unitarias y de instrumentación |

---

## 6. Arquitectura y estructura

El proyecto sigue una arquitectura modular por capas dentro de `com.example.proyecto_mobiles`:

```text
app/src/main/java/com/example/proyecto_mobiles/
├── datos/
│   ├── RepositorioEmocional.java         # Coordinador SQLite (hilo secundario) + Volley
│   ├── local/
│   │   └── BaseDatosEmocionalHelper.java # Esquema relacional SQLite v3 e índices
│   └── remoto/
│       ├── ClienteVolley.java            # Singleton de RequestQueue
│       └── ServicioWebVolley.java        # Peticiones GET, POST, PUT y DELETE con JSON
├── modelo/
│   ├── Usuario.java
│   ├── RegistroEmocional.java
│   ├── EvaluacionChecking.java
│   ├── ActividadRealizada.java
│   ├── EventoCalendario.java
│   ├── NotificacionApp.java
│   ├── ConsejoDiario.java
│   └── ContactoConfianza.java
└── ui/
    ├── autenticacion/
    │   ├── InicioSesionActivity.java     # Launcher con contraseña convencional y visibilidad
    │   └── RegistroUsuarioActivity.java  # Alta con fecha DD/MM/AAAA (manual/calendario) e ISO
    ├── principal/
    │   ├── InicioActivity.java           # Home, calendario, eventos y gráfica resumen
    │   ├── EstadisticasActivity.java     # Gráficas reales desde cero y métricas de ejercicios
    │   ├── EvaluacionCheckingActivity.java # 5 emociones + 5 opción múltiple + 5 abiertas
    │   ├── HistorialEmocionalActivity.java # Filtros opuestos (Mes y Emociones/Checking)
    │   ├── DetalleCheckingActivity.java  # Detalle completo de Checking y eliminación
    │   └── NotificacionesActivity.java   # Listado de notificaciones leídas y no leídas
    ├── ayuda/
    │   ├── AyudaActivity.java            # Centro de ayuda y modo de atención inmediata
    │   ├── RespiracionActivity.java      # Respiración guiada interactiva
    │   ├── EjerciciosActivity.java       # Carrusel de actividades con registro de progreso
    │   ├── MenuContactosActivity.java
    │   ├── MisContactosActivity.java     # CRUD completo de contactos de confianza
    │   ├── CentroAyudaActivity.java
    │   └── TelefonosAyudaActivity.java
    ├── configuracion/
    │   ├── ConfiguracionActivity.java    # Punto rojo sincronizado en Información y Configuración
    │   ├── InformacionUsuarioActivity.java # Solo lectura + estado de completitud
    │   ├── PrivacidadActivity.java       # Edición de perfil + Switch de notificaciones
    │   ├── TerminosCondicionesActivity.java
    │   └── CerrarSesionActivity.java
    ├── componentes/
    │   ├── MenuCircularInferiorVista.java # Barra inferior, submenú circular y Emotional Quiz Fast
    │   ├── GraficaBarrasVista.java       # Gráfica con eje vertical, escala y estado vacío
    │   ├── CalendarioTrimestralVista.java # Calendario preciso (6 filas, bisiestos, multi-día)
    │   └── RelojRespiracionVista.java    # Círculo animado de respiración
    └── util/
        ├── EmocionesUtil.java            # Constantes, colores e iconos de las 5 emociones
        ├── FechasCalendarioUtil.java     # Aritmética exacta de fechas sin desfase horario
        ├── FormateadorFechaNacimiento.java # Autoformateo DD/MM/AAAA, validación y conversión ISO
        ├── GestorNotificaciones.java     # Canal Android y notificaciones de barra de estado
        └── NavegacionUtil.java           # Edge-to-edge y encabezados reutilizables
```

Recursos clave:
- `app/src/main/res/drawable/`: iconos vectoriales de las 5 emociones, `ic_launcher_background.xml`, `ic_launcher_foreground.xml`, `ic_launcher_monochrome.xml` e `ic_notificacion_estado.xml` (blanco puro para la barra de estado).
- `app/src/main/res/mipmap-*/`: iconos adaptativos (`mipmap-anydpi-v26`) y PNG personalizados en densidades `mdpi`, `hdpi`, `xhdpi`, `xxhdpi` y `xxxhdpi`.
- `docs/esquema_base_datos.sql`: script SQL completo de la base de datos.

---

## 7. Base de datos

La base de datos local se llama `apoyo_emocional_estudiantil.db` (**versión 3**) y mantiene llaves foráneas habilitadas (`PRAGMA foreign_keys = ON`) con borrado en cascada por usuario. Todas las operaciones se ejecutan en un `ExecutorService` dedicado y las operaciones compuestas emplean transacciones (`beginTransaction` / `setTransactionSuccessful` / `endTransaction`).

| Tabla | Clave primaria | Relación principal | Propósito |
|---|---|---|---|
| `usuarios` | `id_usuario` | — | Credenciales, perfil (`telefono` e `institucion` vacíos al inicio) y preferencias de notificaciones |
| `registros_emocionales` | `id_registro` | `FK -> usuarios` | Registros de **Emotional Quiz Fast** con `estado_emocional`, `fecha_hora`, `id_remoto` y `sincronizado` |
| `evaluaciones_checking` | `id_evaluacion` | `FK -> usuarios` | Evaluaciones del Checking (`emocion`, `resumen_resultado`, `respuestas_multiples_json`, `respuestas_abiertas_json`) |
| `actividades_realizadas` | `id_actividad` | `FK -> usuarios` | Sesiones de `Respiración` y `Ejercicio` completadas |
| `eventos_calendario` | `id_evento` | `FK -> usuarios` | Eventos personales (`fecha_inicio`, `fecha_fin`, `descripcion`, `color_hex`) |
| `notificaciones` | `id_notificacion` | `FK -> usuarios` | Notificaciones generadas por la app con estado `leida` (`0`/`1`) |
| `consejos_diarios` | `id_consejo` | `UNIQUE(id_remoto)` | Caché local de consejos descargados desde el servicio web |
| `contactos_confianza` | `id_contacto` | `FK -> usuarios` | Directorio personal del estudiante con CRUD completo |

El esquema completo en SQL se encuentra en [`docs/esquema_base_datos.sql`](docs/esquema_base_datos.sql).

---

## 8. Servicios web

La comunicación HTTP se realiza con **Volley** mediante `ClienteVolley` y `ServicioWebVolley` contra el servicio REST funcional de prueba `https://jsonplaceholder.typicode.com/posts`:

| Método HTTP | Endpoint | Operación en la aplicación |
|---|---|---|
| `GET` | `/posts?_limit=5` | Descarga y caché local de consejos de bienestar en `consejos_diarios` |
| `POST` | `/posts` | Sincronización automática de emociones (Quiz Fast), Checking, actividades, eventos, notificaciones y contactos |
| `PUT` | `/posts/{id}` | Actualización de información personal en Privacidad y edición de contactos |
| `DELETE` | `/posts/{id}` | Sincronización de eliminación de registros del historial, eventos del calendario y contactos |

### Mecanismo de sincronización automática
- Se dispara automáticamente al registrarse cambios relevantes o al regresar al Home (sin botón manual).
- Opera en modo **offline-first**: todo cambio se guarda primero en SQLite (`sincronizado = 0`).
- Cuando hay conectividad, `RepositorioEmocional.sincronizarAutomaticamente()` envía únicamente los registros pendientes, emplea un conjunto sincronizado `registrosEnVuelo` para impedir envíos duplicados simultáneos y marca `sincronizado = 1` junto con el `id_remoto` único al recibir respuesta HTTP `2xx`.

---

## 9. Navegación

- **Barra inferior fija (`MenuCircularInferiorVista`):** Acceso directo a **Inicio**, **Estadísticas**, **Historial** y **Configuración** (con punto rojo automático si faltan datos del perfil).
- **Botón central — Pulsación normal (toque breve):** Despliega el submenú circular flotante con accesos a **Checking**, **Respirar**, **Ejercicios** y **Ayuda**.
- **Botón central — Pulsación prolongada (`Long Press`):** Despliega (o sustituye con animación suave) **Emotional Quiz Fast** con las 5 emociones definitivas, registrando fecha/hora en SQLite al instante.
- **Control de estado entre pantallas:** Al cambiar de pestaña o salir de la ventana, el submenú se cierra y reinicia automáticamente cancelando cualquier pulsación prolongada pendiente.
- **Botón flotante `!`:** Acceso directo en un toque al módulo de **Ayuda** en modo de atención inmediata.

---

## 10. Sistema de emociones

Las cinco emociones definitivas se centralizan en `EmocionesUtil.java` y se aplican de manera idéntica en **Emotional Quiz Fast**, **Checking**, **Historial** y **Estadísticas**:

| Emoción | Color | Código Hex | Recurso gráfico |
|---|---|---|---|
| **Alegría** | Amarillo | `#F4C430` | `ic_emocion_alegria.xml` |
| **Tristeza** | Azul | `#4A90E2` | `ic_emocion_tristeza.xml` |
| **Enojo** | Rojo | `#E04F4F` | `ic_emocion_enojo.xml` |
| **Aburrimiento** | Gris | `#9AA5B1` | `ic_emocion_aburrimiento.xml` |
| **Ansiedad** | Naranja | `#F28C38` | `ic_emocion_ansiedad.xml` |

---

## 11. Calendario y notificaciones

### Calendario (`CalendarioTrimestralVista` + `FechasCalendarioUtil`)
- Muestra tres meses con **6 filas completas** por mes, alineando cada día `1` en su día real de la semana (`L` a `D`) mediante cálculo gregoriano independiente de zona horaria y configuración regional.
- Calcula años bisiestos con exactitud (`29` días en febrero en años bisiestos, `28` en años comunes).
- Permite navegar entre meses (`‹` / `›`) y volver al trimestre actual tocando el encabezado de rango.
- Inicia sin eventos personales precargados; los eventos creados por el usuario abarcan uno o varios días (`fecha_inicio` a `fecha_fin` en formato puro `yyyy-MM-dd`) con color personalizado y se muestran diferenciados visualmente de los puntos automáticos (emociones, respiración y actividades).

### Notificaciones (`NotificacionesActivity` + `GestorNotificaciones`)
- Durante el primer registro se solicita permiso de notificaciones explicando su utilidad (en Android 13+ solicita `POST_NOTIFICATIONS` una única vez).
- En **Configuración → Privacidad** existe un interruptor (`SwitchCompat`) persistido en SQLite; al desactivarlo se detiene la creación de notificaciones opcionales.
- El acceso desde la campana del Home abre el historial de notificaciones (estilo listado de actividad), diferenciando visualmente leídas y no leídas, marcando como leída al abrir cada elemento y actualizando el indicador del Home.

---

## 12. Instalación y ejecución

1. Clonar o abrir la carpeta del proyecto en **Android Studio** (compatible con AGP `9.5.3` y Gradle `9.6.0`).
2. Verificar en `local.properties` que `sdk.dir` apunte a una instalación válida del Android SDK con API `37` (o compilar con SDK actualizado).
3. Esperar a que **Gradle Sync** descargue dependencias (`com.android.volley:volley:1.2.1` y librerías AndroidX).
4. Ejecutar desde Android Studio en un emulador o dispositivo físico con **Android 7.0 (API 24) o superior**, o compilar desde terminal:

```bash
./gradlew assembleDebug
```

5. **Acceso rápido para pruebas:**
   - **Usuario demo:** `estudiante` (o `estudiante@universidad.edu.mx`)
   - **Contraseña demo:** `12345678`
   - También puedes crear un usuario nuevo desde **Regístrate** con cualquier contraseña alfanumérica (mínimo 6 caracteres).

---

## 13. Configuración del servicio web

La configuración de red se concentra en [`ServicioWebVolley.java`](app/src/main/java/com/example/proyecto_mobiles/datos/remoto/ServicioWebVolley.java):

```java
public static final String URL_BASE = "https://jsonplaceholder.typicode.com/posts";
private static final int TIEMPO_ESPERA_MS = 7000;
```

Para conectar un servidor propio (Node.js, PHP, Spring Boot, etc.):
1. Sustituir `URL_BASE` por la URL HTTPS de tu API REST.
2. Ajustar las rutas y campos JSON en `obtenerConsejosRemotos`, `enviarEntidadRemota`, `actualizarEntidadRemota` y `eliminarRecursoRemoto` según el contrato del servidor.
3. Si pruebas en red local con HTTP sin cifrar (`http://10.0.2.2:...`), configurar una política `networkSecurityConfig` en `AndroidManifest.xml`.

---

## 14. Consideraciones adicionales

- **Permisos declarados en `AndroidManifest.xml`:**
  - `android.permission.INTERNET` (peticiones Volley).
  - `android.permission.ACCESS_NETWORK_STATE` (detección de conexión para modo offline-first).
  - `android.permission.POST_NOTIFICATIONS` (notificaciones del sistema en Android 13+).
- **Persistencia sin conexión:** Todas las pantallas operan con SQLite local aunque el dispositivo esté en modo avión; los registros pendientes se sincronizan automáticamente al recuperar conectividad.
- **Verificación en Android Studio:** Puedes inspeccionar tablas SQLite en tiempo real en **App Inspection → Database Inspector** y el tráfico REST de Volley en **App Inspection → Network Inspector** o filtrando `VOLLEY_HTTP` en **Logcat**.
- **Aviso importante:** Esta aplicación es una herramienta educativa y de acompañamiento emocional cotidiano para estudiantes; no sustituye diagnóstico ni atención profesional en salud mental.
