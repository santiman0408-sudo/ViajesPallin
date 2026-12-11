# ✈️ ViajesPallin – Aplicación Móvil de Gestión Turística

Aplicación móvil Android desarrollada en Kotlin para la consulta de destinos turísticos, visualización de ubicaciones geográficas y gestión de reservas de viajes. El proyecto integra servicios de Firebase, consumo de API REST mediante Retrofit y persistencia local utilizando Room sobre SQLite.

---

## 👥 Equipo de desarrollo

| N.º | Integrante | Responsabilidad |
|---|---|---|
| 1 | Siri Vergara Maria Alejandra | Interfaces Android y módulo de destinos |
| 2 | Villasante Contreras Jean Paul | Integración API REST Geoapify y persistencia Room |
| 3 | Santisteban Manrique Adrian Daniel | Firebase, gestión de reservas e integración general |

---

## 🎯 Objetivo del proyecto

Desarrollar una aplicación móvil que facilite la consulta de destinos turísticos y la administración de reservas, centralizando la información y proporcionando herramientas para visualizar ubicaciones y gestionar los datos de los usuarios.

### Objetivos específicos

- Implementar una aplicación Android utilizando Kotlin.
- Incorporar autenticación de usuarios mediante Firebase Authentication.
- Gestionar información mediante Cloud Firestore.
- Consumir servicios geográficos mediante una API REST.
- Implementar persistencia local con Room y SQLite.
- Aplicar el patrón arquitectónico MVVM en el módulo de destinos.
- Facilitar la consulta de información turística y la gestión de reservas.

---

## 🛠️ Tecnologías utilizadas

| Tecnología | Aplicación en el proyecto |
|---|---|
| Kotlin | Lenguaje de programación Android |
| Android Studio | Entorno de desarrollo |
| XML | Diseño de interfaces |
| Firebase Authentication | Autenticación de usuarios |
| Cloud Firestore | Almacenamiento de información en la nube |
| Retrofit | Consumo de servicios REST |
| Geoapify | Servicio de información geográfica |
| Room | Persistencia local |
| SQLite | Base de datos local |
| LiveData / ViewModel | Gestión de estado en MVVM |
| Kotlin Coroutines | Operaciones asíncronas |
| Gradle | Automatización de compilación |
| OSMDroid | Visualización de mapas |

---

## 🏗️ Arquitectura del sistema

El módulo de destinos implementa el patrón **MVVM (Model – View – ViewModel)**, separando la interfaz, la lógica de presentación y el acceso a datos.

### Componentes principales

**View**
- Activities.
- Fragments.
- Layouts XML.

**ViewModel**
- `DestinosViewModel.kt`

**Repository**
- `GeoapifyRepository.kt`

**Data Sources**
- Remoto: Retrofit y Geoapify.
- Local: Room y SQLite.

### Flujo de datos

1. La interfaz solicita información al ViewModel.
2. El ViewModel coordina la operación mediante el Repository.
3. El Repository consulta el servicio REST Geoapify.
4. Los resultados pueden almacenarse localmente mediante Room.
5. La aplicación puede recuperar destinos previamente almacenados cuando no se dispone de conexión al servicio remoto.

> Nota: MVVM está identificado en el módulo de destinos. No se afirma que todos los módulos de autenticación y reservas estén completamente implementados bajo este patrón.

---

## 🌐 Integración de API REST – Geoapify

El proyecto utiliza Retrofit para consumir los servicios REST de Geoapify y obtener información geográfica.

Archivos relacionados:

- `GeoapifyApiService.kt`
- `GeoapifyResponse.kt`
- `RetrofitClient.kt`
- `GeoapifyRepository.kt`

La clave API debe configurarse localmente mediante `local.properties`, sin publicarla en GitHub.

---

## 🗄️ Persistencia local – Room / SQLite

Se utiliza Room como capa de persistencia sobre SQLite para almacenar información de destinos turísticos.

Archivos principales:

- `DestinoEntity.kt`: entidad de la base de datos.
- `DestinoDao.kt`: operaciones de acceso a datos.
- `DestinoDatabase.kt`: configuración de la base de datos.
- `GeoapifyRepository.kt`: coordinación entre fuentes de datos.

Esta implementación permite conservar información de destinos y recuperarla localmente.

---

## 🔥 Integración Firebase

El proyecto utiliza Firebase para los servicios de autenticación y almacenamiento de información.

### Firebase Authentication
- Registro de usuarios.
- Inicio de sesión con correo electrónico y contraseña.
- Validación de sesión.

### Cloud Firestore
- Almacenamiento de información de la aplicación.
- Consulta y gestión de documentos según las operaciones implementadas.

Se requiere el archivo `google-services.json` correspondiente al proyecto Firebase y al identificador de aplicación configurado.

---

## 📱 Requisitos para ejecutar el proyecto

- Android Studio.
- Android SDK compatible con la configuración del proyecto.
- JDK compatible con Gradle.
- Emulador Android o dispositivo físico.
- Conexión a Internet para Firebase y Geoapify.
- Archivo de configuración Firebase autorizado.
- Clave API Geoapify válida.

---

## ⚙️ Instalación y configuración

### 1. Clonar el repositorio

```bash
git clone https://github.com/santiman0408-sudo/ViajesPallin.git
```

### 2. Abrir el proyecto

Abrir la carpeta `ViajesPallin` desde Android Studio y esperar la sincronización de Gradle.

### 3. Configurar Firebase

Colocar el archivo `google-services.json` autorizado dentro de la carpeta `app/`.

### 4. Configurar Geoapify

Crear el archivo `local.properties` en la raíz del proyecto y configurar:

```properties
sdk.dir=RUTA_LOCAL_DEL_ANDROID_SDK
GEOAPIFY_API_KEY=TU_CLAVE_GEOAPIFY
```

Reemplazar los valores de ejemplo por la ruta local y una clave válida.

**Importante:** `local.properties` no debe subirse al repositorio.

### 5. Ejecutar la aplicación

Desde Android Studio, seleccionar el emulador o dispositivo físico y pulsar Run.

---

## 📦 Generación del APK

Para generar el APK de depuración en Windows PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

El archivo generado se encuentra habitualmente en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## 🧪 Pruebas funcionales

El equipo debe documentar las pruebas realizadas con capturas reales:

| Prueba | Resultado que debe verificarse |
|---|---|
| Registro de usuario | Creación de cuenta |
| Inicio de sesión | Acceso autenticado |
| Gestión de reservas | Operaciones implementadas y verificadas |
| Firebase | Lectura y escritura de documentos |
| API REST Geoapify | Consulta y recepción de información |
| Room / SQLite | Almacenamiento y recuperación local |
| Funcionamiento offline | Consulta de destinos previamente almacenados |
| Instalación APK | Ejecución en emulador o dispositivo |

El equipo ha informado que el proyecto compiló correctamente y que el APK fue instalado y ejecutado en el emulador Pixel 9.

---

## 🔐 Seguridad del proyecto

Para proteger la configuración y las credenciales:

- No publicar claves API.
- No subir contraseñas.
- No subir archivos de firma `.jks` o `.keystore`.
- Excluir `local.properties`.
- Revisar las reglas de seguridad de Firebase Firestore.
- No publicar datos personales de usuarios en las evidencias.

---

## 📌 Consideración sobre persistencia y sincronización

El módulo de destinos utiliza Room como almacenamiento local y Geoapify como fuente remota. Firebase Firestore se utiliza para los datos de la aplicación.

La persistencia local de destinos no implica automáticamente sincronización bidireccional entre Room y Firestore. Cualquier funcionalidad de sincronización de reservas debe documentarse únicamente si está implementada y probada.

---

## 📂 Repositorio oficial

**GitHub:**

https://github.com/santiman0408-sudo/ViajesPallin

**Rama principal:** `main`

---


## 📸 Evidencias del proyecto

Las evidencias de funcionamiento de ViajesPallin se encuentran organizadas en la carpeta `evidencias/`.

| Evidencia | Ubicación |
|---|---|
| Autenticación | `evidencias/01_autenticacion/` |
| CRUD de reservas | `evidencias/02_crud_reservas/` |
| Sincronización | `evidencias/03_sincronizacion/` |
| API REST Geoapify | `evidencias/04_api_rest_geoapify/` |
| Persistencia Room | `evidencias/05_persistencia_room/` |
| Instalación en emulador | `evidencias/06_instalacion_emulador/` |

Las imágenes documentan las pruebas funcionales realizadas por el equipo.

### Persistencia local con Room y SQLite

La aplicación ViajesPallin implementa persistencia local mediante Room, utilizando SQLite como motor de base de datos.

La base de datos `viajes_pallin.db` contiene la tabla `destinos_turisticos`, que almacena información de los destinos, incluyendo identificador, nombre, dirección, ciudad, país, latitud, longitud y tipo de resultado.

**Pruebas realizadas:**
- Verificación de la estructura de la base de datos mediante Android Studio Database Inspector.
- Consulta SQL de los destinos almacenados.
- Verificación de 14 registros visibles.
- Comprobación de que los registros permanecen disponibles después de cerrar y volver a abrir la aplicación.

**Resultado:** persistencia local verificada mediante Room y SQLite.

## 🎓 Proyecto académico

**Proyecto:** ViajesPallin  
**Plataforma:** Android  
**Lenguaje:** Kotlin  
**Modalidad:** Desarrollo grupal  
**Integrantes:** 3

---

*ViajesPallin – Tecnología móvil aplicada a la gestión turística.*
