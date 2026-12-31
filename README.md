# CozyRoom

CozyRoom es una aplicación Android para consultar y controlar una habitación conectada desde el teléfono. Muestra información de los sensores, como la temperatura, la humedad y el movimiento, y permite manejar la luz y el motor de forma automática o manual.

El proyecto forma parte de **Iot_3** y está desarrollado con Kotlin, Jetpack Compose (Material 3) y Firebase.

## ¿Qué incluye?

La aplicación tiene las funciones necesarias para gestionar la cuenta y controlar la habitación:

- **Acceso a la cuenta:** permite registrarse, iniciar sesión y recuperar la contraseña.
- **Menú lateral:** muestra el usuario y las habitaciones disponibles. Desde ahí también se puede entrar a *Ver usuario*, *Ajustes* o cerrar sesión. Se abre con el botón ☰ o deslizando desde el borde izquierdo.
- **Control de la habitación:** muestra la temperatura, la humedad, la detección de movimiento y el estado del motor.
  - En **modo automático**, la luz se activa según el sensor de movimiento y el motor responde a la temperatura.
  - En **modo manual**, ambos se manejan directamente con interruptores.
- **Datos de usuario:** permite cambiar el correo electrónico o la contraseña. Para cualquiera de los dos cambios se solicita la contraseña actual.
- **Ajustes de apariencia y accesibilidad:** se puede elegir el tamaño de letra, usar el tema del sistema o seleccionar el modo claro u oscuro, cambiar el color de fondo y activar opciones como alto contraste, texto en negrita o reducción de animaciones.

Los ajustes se guardan en el propio teléfono y se aplican en el momento, sin tener que reiniciar la aplicación.

## Antes de empezar

Para abrir y ejecutar el proyecto necesitas:

- Android Studio, o bien JDK 17 o superior junto con el SDK de Android 35.
- Un teléfono o emulador con Android 6.0 (API 23) o posterior.
- Un proyecto de Firebase configurado para la aplicación.

## Conectar Firebase

La aplicación utiliza Firebase para las cuentas y para intercambiar información con la habitación. Para dejarlo configurado:

1. En Firebase Console, registra una aplicación Android con este nombre de paquete: `com.example.evaluacion_iot`.
2. Descarga el archivo `google-services.json` y colócalo dentro de la carpeta `app/`.
   Este archivo no viene incluido en el repositorio, por lo que tendrás que añadir el tuyo. **Sin él, la aplicación no compila.**
3. En la sección **Authentication**, habilita el inicio de sesión con correo electrónico y contraseña.
4. Crea una **Realtime Database**. Si vas a utilizar una base de datos distinta de la del proyecto original, actualiza `URL_REALTIME_DB` en `vistas/Home.kt`.

### Estructura de los datos

La aplicación espera encontrar los datos con esta estructura en Realtime Database:

```text
proyecto/
├── actual/        datos que envía el dispositivo
│   ├── t          temperatura (°C)
│   ├── h          humedad (%)
│   ├── mov        movimiento (0 o 1)
│   ├── luz        estado de la luz (0 o 1)
│   └── motor      estado del motor (0 o 1)
└── control/       órdenes que envía la aplicación
    ├── auto       modo automático (0 o 1)
    ├── luz        orden para la luz (0 o 1)
    └── motor      orden para el motor (0 o 1)
```

**Importante:** el archivo `firestore.rules` corresponde a Cloud Firestore, pero la pantalla de la habitación trabaja con **Realtime Database**. Las reglas de esta última se configuran directamente desde Firebase Console.

## Ejecutar la aplicación

La forma más sencilla es abrir la carpeta del proyecto en Android Studio, esperar a que termine la sincronización de Gradle y pulsar **Run**.

También puedes generar el APK de depuración desde la terminal de Windows:

```powershell
.\gradlew.bat assembleDebug
```

Cuando termine la compilación, encontrarás el archivo aquí:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Cómo está organizado el proyecto

El código principal se encuentra en `app/src/main/java/com/example/evaluacion_iot/`. Está dividido para separar la navegación, los ajustes y las distintas pantallas:

```text
app/src/main/java/com/example/evaluacion_iot/
├── MainActivity.kt          inicio de la app; carga los ajustes y el tema
├── AppCozyRoom.kt           navegación, barra superior y menú lateral
├── ajustes/
│   └── Ajustes.kt           opciones disponibles y guardado de preferencias
├── ui/theme/                colores, tema y tipografía
└── vistas/
    ├── Login.kt             inicio de sesión
    ├── Registrar.kt         registro de cuenta
    ├── RecuperarClave.kt    recuperación de contraseña
    ├── MenuLateral.kt       contenido del menú lateral
    ├── Seleccion.kt         selección de habitaciones
    ├── Rfid.kt              lista de habitaciones
    ├── Home.kt              lecturas y controles de la habitación
    ├── Usuario.kt           información de la cuenta
    ├── CambiarCorreo.kt     cambio de correo electrónico
    ├── CambiarClave.kt      cambio de contraseña
    ├── Configuracion.kt     pantalla de ajustes
    └── Componentes.kt       elementos compartidos: tarjetas, botones e interruptores
```

Para agregar otra habitación a la lista de la aplicación, edita `habitaciones` en `vistas/Rfid.kt`. La nueva entrada aparecerá en el menú y en la pantalla de selección.

## Algunas limitaciones actuales

Hay un par de detalles que conviene tener presentes al probar el proyecto:

- Aunque la aplicación muestra tres habitaciones, por ahora todas consultan y controlan los mismos datos. La base de datos utiliza una sola ruta: `proyecto/actual` para las lecturas y `proyecto/control` para las órdenes.
- Cuando se cambia el correo, Firebase envía un enlace a la nueva dirección. El cambio se completa al abrir ese enlace y, después, es necesario iniciar sesión otra vez.
