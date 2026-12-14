# YT Auto: solución de problemas

[English](troubleshooting.md) · [Português (Brasil)](troubleshooting.pt-BR.md) · **Español**

Volver al [README](../README.es.md).

- [YT Auto no aparece en el coche, o el coche muestra solo el reproductor](#yt-auto-no-aparece-en-el-coche-o-el-coche-muestra-solo-el-reproductor)
  - [Por qué pasa](#por-qué-pasa)
  - [Empieza aquí](#empieza-aquí)
  - [Paso 1. Revisa la lista de apps del coche](#paso-1-revisa-la-lista-de-apps-del-coche)
  - [Paso 2. Mira el aviso en la app del teléfono](#paso-2-mira-el-aviso-en-la-app-del-teléfono)
  - [Paso 3. Reinstala con KingInstaller](#paso-3-reinstala-con-kinginstaller)
  - [Paso 4. Reinstala con el método Shizuku de KingInstaller](#paso-4-reinstala-con-el-método-shizuku-de-kinginstaller)
  - [Paso 5. Activa Fuentes desconocidas en Android Auto](#paso-5-activa-fuentes-desconocidas-en-android-auto)
- [Otros problemas](#otros-problemas)
- [Opciones avanzadas: root o computadora](#opciones-avanzadas-root-o-computadora)
- [¿Sigue sin funcionar? Reporta el problema](#sigue-sin-funcionar-reporta-el-problema)

## YT Auto no aparece en el coche, o el coche muestra solo el reproductor

Síntomas:

- YT Auto no está en la lista de apps del coche.
- O el coche muestra solo un reproductor de medios: una pantalla de audio con pestañas como Historial y Suscripciones,
  sin video. Y el teléfono dice **"Abre YT Auto desde la lista de apps del coche"**.

### Por qué pasa

Android Auto solo muestra la app completa (la pantalla de video) de las apps que cree que vienen de Play Store. YT
Auto no está en Play Store: se instala con un archivo `.apk` (el instalador de la app). Por eso hay que instalarlo con
**KingInstaller**, una app que hace que el teléfono registre Play Store como el origen de YT Auto.

Si abriste el `.apk` directamente, desde el navegador o un gestor de archivos, el teléfono registra otro origen, y el
coche muestra solo el reproductor. **Esto vale también para cada actualización:** cada versión nueva tiene que
instalarse con KingInstaller.

### Empieza aquí

Todos: haz los pasos 1 y 2. Son rápidos y no hace falta reinstalar nada.

Después, según tu teléfono:

| Teléfono | Ve a |
|---|---|
| Xiaomi, Redmi, POCO | [Paso 4 (Shizuku)](#paso-4-reinstala-con-el-método-shizuku-de-kinginstaller) |
| Oppo, realme, OnePlus | [Paso 3](#paso-3-reinstala-con-kinginstaller), con el método Oppo/Realme/OnePlus |
| Teléfono con root | [Opciones avanzadas](#opciones-avanzadas-root-o-computadora) |
| Otras marcas (Samsung, Motorola, Pixel...) | [Paso 3](#paso-3-reinstala-con-kinginstaller); si no funciona, el 4 y después el 5 |

Para en cuanto funcione. Después de cada paso, reinicia el teléfono y vuelve a conectar al coche.

### Paso 1. Revisa la lista de apps del coche

1. En el coche, abre YT Auto desde la **lista de apps** (el icono de cuadrícula), no desde la tarjeta de medios ni el
   botón de medios.
2. ¿No está en la lista? En el teléfono, abre los ajustes de Android Auto (Ajustes > Dispositivos conectados > Android
   Auto, o busca "Android Auto") y toca **Personalizar menú de aplicaciones** (Customize launcher). Recorre toda la
   lista, incluidas las **Apps ocultas**, y comprueba que **YT Auto** esté marcado.

### Paso 2. Mira el aviso en la app del teléfono

<img src="help/app-banner.es.jpg" alt="Aviso de YT Auto: YT Auto no quedó registrado como de Play Store" width="360">

Abre **YT Auto** en el teléfono. Si arriba aparece un aviso como el de la imagen, el teléfono no registró Play Store
como origen:

- **"Reinstala con KingInstaller"**: instalaste YT Auto de otra forma. Ve al paso 3.
- **"YT Auto no quedó registrado como de Play Store ... elige otro método (Shizuku o Root)"**: usaste KingInstaller,
  pero su método por defecto no funcionó en este teléfono. Ve al paso 4.

¿Sin aviso? La instalación está bien. Si el coche sigue mostrando solo el reproductor, ve al paso 5.

### Paso 3. Reinstala con KingInstaller

**Oppo, realme y OnePlus:** en el punto 4 de abajo, activa el método **Oppo/Realme/OnePlus** en lugar de dejar todos
desactivados.

1. Descarga el archivo `.apk` más reciente de YT Auto en la [página de descargas de YT Auto](https://github.com/begati/yt-auto/releases)
   y el de KingInstaller en la [página de descargas de KingInstaller](https://github.com/fcaronte/KingInstaller/releases).
2. Instala KingInstaller abriendo su archivo normalmente. Si el teléfono lo pide, permite "instalar apps desconocidas"
   para el navegador o el gestor de archivos.
3. Abre KingInstaller, toca **Selecciona el APK a instalar** y elige el archivo de YT Auto.
4. Deja los métodos (Oppo/Realme/OnePlus, Root, Shizuku) **desactivados**, toca **Instalar como king** y confirma.
5. Mira la línea roja arriba en KingInstaller. Funcionó si muestra **"Installed by: com.android.vending"**
   (`com.android.vending` es Play Store). Si muestra **"Installed by: com.google.android.packageinstaller"** o "puede
   NO ser compatible con AA", este método no funciona en tu teléfono: ve al paso 4.

### Paso 4. Reinstala con el método Shizuku de KingInstaller

[Shizuku](https://shizuku.rikka.app/) es una app que le da a KingInstaller los permisos que le faltan, sin root y sin
computadora. Es el paso más largo, con cuatro partes (4.1 a 4.4), pero casi todo se hace una sola vez. Necesita una
red Wi-Fi (cualquiera, no hace falta internet).

**Xiaomi, Redmi y POCO:** este es el paso que funciona. Un usuario lo confirmó en un Xiaomi
([#15](https://github.com/begati/yt-auto/issues/15)), y el autor de KingInstaller en un POCO F6 con Android 16. No te
saltes las opciones extra de Xiaomi en el 4.2.

#### 4.1 Instala Shizuku

Descárgalo de [Play Store](https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api) y ábrelo. Permite
sus notificaciones: el emparejamiento se hace desde una notificación.

Si KingInstaller dijo **"Shizuku no se está ejecutando"**, eso es lo que faltaba: la app Shizuku tiene que estar
instalada e iniciada (4.1 a 4.3) antes de usar el método Shizuku.

<img src="help/shizuku-off.es.jpg" alt="Shizuku no se está ejecutando, con los botones Emparejar e Iniciar" width="300">

#### 4.2 Activa las Opciones para desarrolladores

Las Opciones para desarrolladores son un menú oculto de los ajustes del teléfono. Para mostrarlo, toca 7 veces el
número de compilación. El camino depende de la marca:

| Teléfono | Toca 7 veces en | Después abre |
|---|---|---|
| Xiaomi, Redmi, POCO | Ajustes > Sobre el teléfono > **Versión del SO** (o Versión de MIUI) | Ajustes > Ajustes adicionales > Opciones de desarrollador |
| Samsung | Ajustes > Acerca del teléfono > Información de software > **Número de compilación** | Ajustes > Opciones de desarrollador (al final) |
| Pixel, Motorola, Nokia | Ajustes > Información del teléfono > **Número de compilación** | Ajustes > Sistema > Opciones para desarrolladores |
| OnePlus, OPPO, realme | Ajustes > Acerca del dispositivo > Versión > **Número de compilación** | Ajustes > Ajustes adicionales (o Ajustes del sistema) > Opciones para desarrolladores |

Los nombres cambian un poco entre versiones; el buscador de Ajustes encuentra "Número de compilación" y "Opciones para
desarrolladores".

En las Opciones para desarrolladores, activa la **Depuración por USB**.

**Solo Xiaomi, Redmi y POCO:**

- Activa también **Instalar vía USB** y **Depuración USB (ajustes de seguridad)**, si existen. Pueden pedir iniciar
  sesión en una cuenta Mi y tener una SIM en el teléfono. Sin ellas, el teléfono rechaza la instalación con Shizuku.
- En Ajustes > Apps > Shizuku > Ahorro de batería, elige **Sin restricciones**, para que el teléfono no cierre Shizuku
  por su cuenta.

#### 4.3 Empareja e inicia Shizuku

<img src="help/shizuku-pairing.es.jpg" alt="Pasos de emparejamiento de Shizuku, con la notificación buscando el servicio de emparejamiento" width="300" align="right">

1. Conecta el teléfono a una red Wi-Fi.
2. En Shizuku, en **Iniciar vía Depuración inalámbrica**, toca **Emparejar**. Shizuku muestra los pasos y una
   notificación "Buscando servicios de emparejamiento".
3. En esa pantalla de pasos de Shizuku, toca el botón **Opciones para desarrolladores**. En las opciones, toca el
   **texto** "Depuración inalámbrica" (no solo el interruptor de al lado) para abrir su página, y actívala.
4. Toca **Vincular dispositivo con código de sincronización**. Aparece un código de seis dígitos.
5. Sin cerrar esa ventana, baja la barra de notificaciones, abre la notificación de Shizuku, toca **Introducir código
   de emparejamiento** y escribe el código. Shizuku avisa que el emparejamiento funcionó.
6. Vuelve a Shizuku y toca **Iniciar**. En unos segundos aparece **"Shizuku se está ejecutando"**.

El emparejamiento se hace una sola vez. Pero, cuando el teléfono se reinicia, Shizuku se detiene. Para iniciarlo otra
vez: activa el Wi-Fi, activa la Depuración inalámbrica y toca **Iniciar** en Shizuku. Solo tiene que estar en marcha
cuando instalas o actualizas YT Auto.

<br clear="right">

<img src="help/shizuku-on.es.jpg" alt="Shizuku se está ejecutando" width="300">

#### 4.4 Instala YT Auto con Shizuku

<img src="help/king-ready.es.jpg" alt="KingInstaller con el APK de YT Auto seleccionado y el método Shizuku activado" width="300" align="right">

1. **Desinstala YT Auto** (mantén pulsado el icono > Información de la app > Desinstalar). Así se borra el registro de
   la instalación antigua. Después tendrás que iniciar sesión de nuevo y rehacer los ajustes.
2. Abre KingInstaller y activa **Shizuku** en Método de instalación. Shizuku pregunta si puede dar acceso a
   KingInstaller: toca **Permitir siempre**.
3. Toca **Selecciona el APK a instalar** y elige el archivo de YT Auto.
4. Toca **Instalar como king** y confirma la instalación.
5. Mira la línea roja arriba en KingInstaller: debe decir **"Installed by: com.android.vending"** (Play Store). Abre
   YT Auto: el aviso del paso 2 ya no debe aparecer.

¿No funcionó? Por ejemplo: **Instalar como king** no hace nada con Shizuku activado (ninguna pantalla de instalación,
o la línea roja no cambia), o el teléfono no deja que Shizuku se inicie. Entonces este método no funciona en tu
teléfono. Pasa en algunos teléfonos, como Pixel y Samsung. Si el teléfono tiene root, consulta las
[Opciones avanzadas](#opciones-avanzadas-root-o-computadora); si no, ve al paso 5.

<br clear="right">

### Paso 5. Activa Fuentes desconocidas en Android Auto

Si ningún método de instalación funciona en tu teléfono, puedes hacer que el propio Android Auto acepte apps que no
vienen de Play Store. Las capturas están en inglés: los ajustes para desarrolladores de Android Auto casi no están
traducidos.

<img src="help/aa-menu.jpg" alt="Ajustes de Android Auto, menú con Developer settings" width="300" align="right">

1. Abre los ajustes de Android Auto en el teléfono (Ajustes > Dispositivos conectados > Android Auto, o busca
   "Android Auto"; en GrapheneOS: Ajustes > Apps > Android Auto).
2. Baja hasta el final y toca unas 10 veces **Versión**, hasta que pregunte si quieres permitir los ajustes de
   desarrollo. Toca **Aceptar**.
3. Toca **⋮** (los tres puntos, arriba a la derecha) > **Ajustes para desarrolladores** (Developer settings).
4. Baja y activa **Fuentes desconocidas** (Unknown sources). Desbloquear solo los ajustes para desarrolladores no
   basta.
5. Reinicia el teléfono y vuelve a conectar al coche.

<br clear="right">

<img src="help/aa-unknown.jpg" alt="Ajustes para desarrolladores de Android Auto con Unknown sources" width="300">

## Otros problemas

**El teléfono dice "Los videos solo se reproducen en el auto".** Es normal: el teléfono es el control remoto. El video
se reproduce en la pantalla del coche.

<img src="help/open-car.es.jpg" alt="Mensaje en el teléfono: Abre YT Auto desde la lista de apps del coche" width="360">

**Al tocar un video en el teléfono, abajo aparece "Abre YT Auto desde la lista de apps del coche. ¿No aparece? ...".**
El video está esperando la pantalla del coche, y el coche no está mostrando YT Auto. Con el teléfono conectado al
coche, abre YT Auto desde la **lista de apps** del coche (el icono de cuadrícula); el video empieza allí. Si YT Auto
no está en la lista, o el coche muestra solo el reproductor, sigue [Empieza aquí](#empieza-aquí). Fuentes
desconocidas, que menciona el mensaje, es el paso 5.

**"App no instalada" o "el paquete entra en conflicto con un paquete existente".** El YT Auto que está en el teléfono
viene de otro lugar (otra versión, o una copia modificada por otra persona). Desinstálalo e instálalo de nuevo con
KingInstaller.

**YT Auto aparecía en el coche y desapareció después de una actualización.** La actualización se instaló sin
KingInstaller. Reinstala con KingInstaller (paso 3 o 4). Cada actualización tiene que ir por el mismo camino.

**No aparece la indicación de giro sobre el video.** YT Auto necesita acceso a las notificaciones: en los ajustes de
la app del teléfono, activa **Navegación en pantalla** y permítelo. Google Maps solo muestra el giro cuando la ruta
empieza en el teléfono; una ruta iniciada en la pantalla del coche no muestra giro. Waze funciona de las dos formas.

**No puedo iniciar sesión en el coche.** El inicio de sesión solo funciona en el teléfono (aviso arriba en la app del
teléfono); el coche usa la misma cuenta.

**Una función de YouTube dejó de funcionar.** YT Auto usa el sitio móvil de YouTube, así que un cambio del lado de
YouTube puede romper algo. Actualiza a la [última versión](https://github.com/begati/yt-auto/releases/latest) (con
KingInstaller). Si sigue roto, [reporta el problema](#sigue-sin-funcionar-reporta-el-problema).

## Opciones avanzadas: root o computadora

Esta parte es solo para teléfonos con **root** (acceso total al sistema del teléfono, desbloqueado a propósito por su
dueño) o para quien usa una computadora. Si no sabes qué es root, sáltala: el paso 5 es tu opción.

- **Teléfono con root:** en KingInstaller, activa **Root** y toca Instalar como king. Es el método más sencillo. En
  ROMs HyperOS y MIUI que no traen el instalador de paquetes de Google, el módulo root
  [AA-Installer](https://github.com/Forsigh/AA-Installer) (Magisk, KernelSU o APatch) lo añade, y las instalaciones
  pasan a tener el registro que Android Auto comprueba. Con LSPosed, el menú de KingInstaller también indica
  **XLauncher**, un módulo que desbloquea todas las apps en Android Auto, sea cual sea el instalador.
- **Computadora:** no uses `adb install -i com.android.vending`. Play Store aparece en "Installed by", pero el shell
  (`com.android.shell`) aparece en "Requested by", y Android Auto 14 o más nuevo lo rechaza.

## ¿Sigue sin funcionar? Reporta el problema

Los problemas se reportan en GitHub, el sitio donde se publica YT Auto. Necesitas una cuenta gratis de GitHub.
[Abre una "issue"](https://github.com/begati/yt-auto/issues/new/choose) (un reporte de problema) con:

- la versión de YT Auto, y la versión de Android Auto (ajustes de Android Auto > Versión, un número como 15.6.x);
- el modelo del teléfono y la versión de Android;
- cómo instalaste YT Auto, y qué pasos de arriba probaste, con lo que mostró cada uno;
- la línea "Installed by" de KingInstaller, y si el aviso del paso 2 sigue apareciendo;
- capturas del teléfono y una foto de la pantalla del coche.
