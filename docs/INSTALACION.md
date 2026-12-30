# Instalar RataGym en Android

**[Descargar RataGym.apk](../RataGym.apk)** · [Volver al README](../README.md)

La versión 0.6.0 ocupa 42,5 MiB y requiere Android 9 o posterior con procesador y sistema ARM64 (`arm64-v8a`). Es una compilación de prueba firmada. El catálogo y las animaciones ya están incluidos.

## Desde el celular

1. Copiá la APK al celular o abrí el enlace de descarga de esta versión. En GitHub, elegí **Download raw file**. Si te pide iniciar sesión, usá una cuenta con acceso al repositorio.
2. En **Descargas**, abrí **RataGym.apk**. Si bajaste un ZIP con el código, volvé al enlace de la APK.
3. Si Android pide autorización para instalar desde esa aplicación, comprobá el origen y habilitá el permiso para el navegador o gestor de archivos que estés usando. Mantené Play Protect activo. Los nombres de los menús pueden variar según el fabricante. [Ayuda de Android](https://support.google.com/android/answer/9457058?hl=es-419)
4. Tocá **Instalar** y luego **Abrir**. Si habilitaste un permiso temporal, podés retirarlo en **Ajustes → Aplicaciones → Acceso especial → Instalar apps desconocidas**.
5. Entrá en **Ejercicios** para comprobar que aparece el catálogo. En **Mi perfil** podés indicar tu peso antes de empezar a entrenar.

## Actualizar sin perder el historial

Abrí la nueva APK en el mismo teléfono y elegí **Actualizar**. La instalación debe usar el mismo paquete (`com.ratagym.app`) y la misma firma. En el emulador se probaron las actualizaciones de 0.2.0 a 0.3.0, de 0.3.0 a 0.4.0, de 0.4.0 a 0.5.0 y de 0.5.0 a 0.6.0. Las rutinas que ya tenías quedan sin día fijo. Abrí una y tocá el lápiz para elegir sus días.

**No desinstales RataGym ni borres sus datos si querés conservar tus registros.** El perfil, las rutinas y el historial se guardan en el dispositivo. No hay sincronización en la nube ni exportación de respaldo en esta versión.

## Si la instalación falla

| Mensaje o síntoma | Qué revisar |
| --- | --- |
| No se pudo abrir el archivo | Comprobá que termine en `.apk` y que la descarga esté completa. |
| Aplicación incompatible | Revisá la versión de Android y la compatibilidad con ARM64. |
| Conflicto con un paquete existente | La firma puede ser distinta. Usá una actualización de la misma procedencia. |
| No se puede instalar desde esta fuente | Revisá el permiso de la aplicación desde la que abriste el archivo. Si el teléfono está administrado, consultá al administrador. |

## Verificar el archivo en Windows

Para comprobar la descarga de la versión 0.6.0, abrí PowerShell en la carpeta que contiene la APK y ejecutá lo siguiente.

```powershell
(Get-FileHash .\RataGym.apk -Algorithm SHA256).Hash
```

El resultado para la APK incluida en esta versión es `8E655898587A31347F7FCB311A08F202E68D07CE65546EC2B4DE9DB849DD972F`.

## Instalación opcional por USB

Si ya tenés [Android Debug Bridge](https://developer.android.com/tools/adb?hl=es-419) configurado, conectá el teléfono, autorizá la depuración en el dispositivo y comprobá que solo aparezca el equipo de destino.

```powershell
adb devices
adb install -r .\RataGym.apk
```

Si querés hacer tu propia compilación, consultá la [guía para desarrolladores](COMPILAR.md).
