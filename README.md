# ✈️ ViajesPallin – Aplicación Móvil de Gestión Turística

Aplicación móvil Android desarrollada en Kotlin para la consulta de destinos turísticos, visualización de ubicaciones geográficas y gestión de reservas de viajes. Integra Firebase, consumo de API REST mediante Retrofit y persistencia local con Room sobre SQLite.

## 👥 Equipo de desarrollo

| N.º | Integrante | Responsabilidad |
|---|---|---|
| 1 | Siri Vergara Maria Alejandra | Interfaces Android y módulo de destinos |
| 2 | Villasante Contreras Jean Paul | Integración API REST Geoapify y persistencia Room |
| 3 | Santisteban Manrique Adrian Daniel | Firebase, gestión de reservas e integración general |

## 🎯 Objetivo del proyecto

Desarrollar una aplicación móvil que facilite la consulta de destinos turísticos y la administración de reservas, centralizando la información y proporcionando herramientas para visualizar ubicaciones y gestionar datos de usuarios.

### Objetivos específicos

- Implementar una aplicación Android utilizando Kotlin.
- Incorporar autenticación mediante Firebase Authentication.
- Gestionar información mediante Cloud Firestore.
- Consumir servicios geográficos mediante una API REST.
- Implementar persistencia local con Room y SQLite.
- Aplicar MVVM en el módulo de destinos.
- Facilitar la consulta de información turística y la gestión de reservas.

## 🛠️ Tecnologías utilizadas

| Tecnología | Aplicación |
|---|---|
| Kotlin | Lenguaje de programación Android |
| Android Studio | Entorno de desarrollo |
| XML | Diseño de interfaces |
| Firebase Authentication | Autenticación de usuarios |
| Cloud Firestore | Almacenamiento remoto |
| Retrofit | Consumo de servicios REST |
| Geoapify | Servicio de información geográfica |
| Room / SQLite | Persistencia local |
| LiveData / ViewModel | Gestión de estado en MVVM |
| Kotlin Coroutines | Operaciones asíncronas |
| Gradle | Compilación |
| OSMDroid | Visualización de mapas |

## 🏗️ Arquitectura del sistema

El módulo de destinos implementa el patrón **MVVM (Model – View – ViewModel)**.

- **View:** Activities, Fragments y layouts XML.
- **ViewModel:** `DestinosViewModel.kt`.
- **Repository:** `GeoapifyRepository.kt`.
- **Fuente remota:** Retrofit y Geoapify.
- **Fuente local:** Room y SQLite.

### Flujo de datos

1. La interfaz solicita información al ViewModel.
2. El ViewModel coordina la operación mediante el Repository.
3. El Repository consulta Geoapify mediante Retrofit.
4. Los resultados pueden almacenarse localmente mediante Room.
5. La aplicación puede recuperar destinos previamente almacenados cuando no hay conexión con el servicio remoto.

> MVVM está identificado en el módulo de destinos. No se afirma que todos los módulos de autenticación y reservas estén implementados bajo este patrón.

## 🌐 API REST – Geoapify

La aplicación utiliza Retrofit para consumir servicios REST de Geoapify y obtener información geográfica.

Archivos relacionados:

- `GeoapifyApiService.kt`
- `GeoapifyResponse.kt`
- `RetrofitClient.kt`
- `GeoapifyRepository.kt`

La clave API debe configurarse localmente mediante `local.properties`. No debe publicarse en GitHub.

### Evidencia de consumo REST

![Tráfico de red de Geoapify](evidencias/API%20REST%20Geoapify/Tr%C3%A1fico%20de%20red%20de%20Geoapify.png)

## 🗄️ Persistencia local – Room / SQLite

Room se utiliza como capa de persistencia sobre SQLite para almacenar destinos turísticos.

Archivos principales:

- `DestinoEntity.kt`: entidad de la base de datos.
- `DestinoDao.kt`: operaciones de acceso a datos.
- `DestinoDatabase.kt`: configuración de la base de datos.
- `GeoapifyRepository.kt`: coordinación entre fuentes de datos.

La base `viajes_pallin.db` contiene la tabla `destinos_turisticos`, con campos para identificador, nombre, dirección, ciudad, país, latitud, longitud y tipo de resultado.

### Evidencias Room / SQLite

**Estructura y persistencia local**

![Estructura Room SQLite](evidencias/05_room_sqlite/estructura_room_sqlite.png)

**Registros de destinos**

![Registros almacenados](evidencias/05_room_sqlite/registros_destinos.png)

En la inspección previa se visualizaron 14 registros y se comprobó que permanecían disponibles después de cerrar y volver a abrir la aplicación.

## 🔥 Integración Firebase

### Firebase Authentication

- Registro de usuarios.
- Inicio de sesión con correo electrónico y contraseña.
- Validación de sesión.

### Cloud Firestore

- Almacenamiento de información de la aplicación.
- Consulta y gestión de documentos según las operaciones implementadas.

**Evidencia de usuarios registrados**

![Firebase Authentication](evidencias/01_autenticacion/registro_firebase.png)

**Evidencias de Firestore**

![Documentos en Firestore](evidencias/03_firebase/firestore_documentos.png)

![Reservas en Firestore](evidencias/03_firebase/reservas_firestore.png)

> Las capturas muestran documentos almacenados en Firestore. No se afirma sincronización bidireccional o en tiempo real entre Room y Firestore, salvo que esa funcionalidad se implemente y pruebe expresamente.

## 📱 Autenticación y pantallas principales

**Inicio de sesión**

![Inicio de sesión](evidencias/01_autenticacion/inicio_sesion.png)

**Panel principal**

![Panel principal](evidencias/01_autenticacion/panel_principal.png)

## 📋 Gestión de reservas

Las siguientes capturas documentan la visualización de reservas y la interfaz para cambiar el estado de una reserva.

![Listado de reservas](evidencias/02_crud_reservas/listado_reservas.png)

![Mis reservas](evidencias/02_crud_reservas/mis_reservas.png)

![Diálogo de cambio de estado](evidencias/02_crud_reservas/dialogo_cambio_estado.png)

![Estado de reserva](evidencias/02_crud_reservas/estado_actualizado.png)

Los estados utilizados en la interfaz incluyen `PENDIENTE`, `CONFIRMADO` y `FINALIZADO`. Las capturas disponibles muestran consulta y actualización de estado; no se consideran por sí solas prueba independiente de creación y eliminación.

## 📴 Funcionamiento sin conexión

Las siguientes capturas corresponden a la prueba del módulo de destinos durante el funcionamiento offline.

![Destinos offline 1](evidencias/06_funcionamiento_offline/destinos_offline_1.png)

![Destinos offline 2](evidencias/06_funcionamiento_offline/destinos_offline_2.png)

La persistencia local permite consultar destinos previamente almacenados. La disponibilidad de servicios remotos como Geoapify y Firebase requiere conexión a Internet.

## 📦 Instalación y ejecución

Requisitos:

- Android Studio.
- Android SDK compatible con la configuración del proyecto.
- JDK compatible con Gradle.
- Emulador Android o dispositivo físico.
- Conexión a Internet para Firebase y Geoapify.
- Archivo `google-services.json` autorizado.
- Clave API Geoapify válida.

### Clonar el repositorio

```bash
git clone https://github.com/santiman0408-sudo/ViajesPallin.git
```

Abrir la carpeta del proyecto desde Android Studio y esperar la sincronización de Gradle.

### Configurar Firebase

Colocar el archivo `google-services.json` autorizado dentro de `app/`.

### Configurar Geoapify

Crear o editar `local.properties` en la raíz del proyecto:

```properties
sdk.dir=RUTA_LOCAL_DEL_ANDROID_SDK
GEOAPIFY_API_KEY=TU_CLAVE_GEOAPIFY
```

Reemplazar los valores de ejemplo por la ruta local y una clave válida. No subir `local.properties` al repositorio.

### Generar APK en Windows PowerShell

```powershell
.\gradlew.bat assembleDebug
```

El APK de depuración se genera habitualmente en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### Evidencias de instalación y ejecución

![Aplicación instalada](evidencias/07_instalacion_emulador/aplicacion_instalada.png)

![Aplicación ejecutándose](evidencias/07_instalacion_emulador/aplicacion_ejecutandose.png)

El equipo informó que el APK compiló correctamente y fue instalado y ejecutado en el emulador Pixel 9.

## 🧪 Resumen de pruebas documentadas

| Prueba | Evidencia incluida |
|---|---|
| Registro e inicio de sesión | Capturas de aplicación y Firebase Authentication |
| Consulta de reservas | Capturas del listado |
| Actualización de estado | Capturas del diálogo y estado |
| Firebase / Firestore | Capturas de documentos |
| API REST Geoapify | Captura de tráfico de red |
| Room / SQLite | Estructura y registros locales |
| Funcionamiento offline | Capturas del módulo de destinos |
| Instalación APK | Capturas del emulador |

## 🔐 Seguridad

- No publicar claves API ni contraseñas.
- No subir archivos de firma `.jks` o `.keystore`.
- Excluir `local.properties`.
- Revisar las reglas de seguridad de Firebase Firestore.
- No publicar datos personales de usuarios en las evidencias.
- Si una clave fue expuesta, revocarla o regenerarla.

## 📌 Consideración sobre persistencia y sincronización

El módulo de destinos utiliza Room como almacenamiento local y Geoapify como fuente remota. Firebase Firestore se utiliza para datos remotos de la aplicación. La persistencia local de destinos no implica automáticamente sincronización bidireccional entre Room y Firestore.

## 📂 Estructura de evidencias

```text
evidencias/
├── 01_autenticacion/
├── 02_crud_reservas/
├── 03_firebase/
├── 04_api_rest_geoapify/
├── 05_room_sqlite/
├── 06_funcionamiento_offline/
└── 07_instalacion_emulador/
```

## 📌 Repositorio oficial

- **GitHub:** https://github.com/santiman0408-sudo/ViajesPallin
- **Rama principal:** `main`

## 🎓 Proyecto académico

- **Proyecto:** ViajesPallin
- **Plataforma:** Android
- **Lenguaje:** Kotlin
- **Modalidad:** Desarrollo grupal
- **Integrantes:** 3

---

*ViajesPallin – Tecnología móvil aplicada a la gestión turística.*
