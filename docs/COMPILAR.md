# Compilar RataGym en Windows

Si solo querés usar la aplicación, seguí la [guía de instalación](INSTALACION.md). Para generar una APK propia, ejecutá los bloques de esta página en una misma sesión de PowerShell 7.

## Herramientas

Estas son las versiones usadas para construir RataGym 0.5.0 en Windows x64.

- Git, Python 3.14 y PowerShell 7.
- [Blood](https://github.com/anomalyco/blood) 0.0.25, LLVM y herramientas de compilación de MSVC x64 con el SDK de Windows. Usá una terminal con el entorno de compilación x64 de Visual Studio cargado para las pruebas de escritorio.
- JDK 24.
- SDK de Android con la plataforma `android-36.1` y Build Tools `36.1.0`.
- NDK de Android r30 para Windows.

El proyecto usa Blood, JNI y las herramientas del SDK directamente. La compilación genera bibliotecas ARM64 para Android a partir de API 28.

## 1. Obtener el código y configurar las rutas

Elegí una ruta corta sin espacios para el proyecto y los directorios de compilación. Ajustá los valores siguientes a las ubicaciones de tus herramientas. Si `blood` y `clang` ya están en el PATH, omití la línea que los agrega.

```powershell
git clone https://github.com/leitolml1/RataGym_App.git
Set-Location RataGym_App
$env:Path = "D:\BloodToolchain\v0.0.25\bin;D:\BloodToolchain\llvm\bin;$env:Path"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_NDK_HOME = "D:\BloodToolchain\ndk\android-ndk-r30"
$env:JAVA_HOME = "C:\Program Files\Java\jdk-24"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
$env:RATAGYM_BUILD = Join-Path $PWD "build"
New-Item -ItemType Directory -Force -Path build, $env:RATAGYM_BUILD | Out-Null
Get-Command blood, clang, git, python, java, javac
```

Podés usar otra unidad para `RATAGYM_BUILD`. Elegí una carpeta exclusiva para RataGym porque el script vuelve a crear sus subcarpetas `classes` y `dex`. La cabecera `build/workout.h` siempre se genera dentro del repositorio.

## 2. Preparar los ejercicios

La primera compilación descarga [open-exercises-3d](https://github.com/yupipi93/open-exercises-3d/tree/1.2.0). La APK incluye el catálogo preparado. Para recompilar con la misma copia local, podés omitir la descarga.

```powershell
$catalog = Join-Path $env:RATAGYM_BUILD "open-exercises-3d"
if (-not (Test-Path $catalog)) {
    git clone --branch 1.2.0 --depth 1 https://github.com/yupipi93/open-exercises-3d.git $catalog
}
if ((git -C $catalog rev-parse HEAD) -ne "2e71b32c9f78c1c9302772638204fbfafae1e86c") {
    throw "La copia del catálogo no coincide con la versión esperada"
}
python scripts/catalog.py
```

El importador genera `assets/exercises.json`, las imágenes, las animaciones y los créditos bajo `RATAGYM_BUILD`. Comprueba que haya 549 ejercicios y 514 animaciones. La app añade la escalera eléctrica al cargar el catálogo, para un total de 550 ejercicios.

## 3. Validar el motor y las estadísticas

```powershell
blood check
blood test
javac -encoding UTF-8 -d build\stat-tests android\java\com\ratagym\app\Performance.java android\java\com\ratagym\app\RoutineExercises.java scripts\PerformanceTest.java scripts\RoutineExercisesTest.java
java -ea -cp build\stat-tests com.ratagym.app.PerformanceTest
java -ea -cp build\stat-tests com.ratagym.app.RoutineExercisesTest
```

Esperá ocho pruebas aprobadas de Blood y los mensajes `Performance checks passed` y `Routine checks passed`. Si algún comando falla, resolvé el error antes de empaquetar.

## 4. Crear y verificar la APK

```powershell
blood build --target aarch64-linux-android28 --emit cdylib --emit-header build/workout.h -o libapp.so
if ($LASTEXITCODE) { throw "Falló la compilación de Blood" }
$apk = Join-Path $PWD "build\RataGym-debug.apk"
.\scripts\build-apk.ps1 -OutApk $apk
$tools = Join-Path $env:ANDROID_HOME "build-tools\36.1.0"
& "$tools\apksigner.bat" verify --verbose $apk
& "$tools\zipalign.exe" -c -P 16 4 $apk
```

El archivo para instalar queda en `build/RataGym-debug.apk`. La APK incluida en la raíz del repositorio permanece intacta.

### Firma local

El script admite `RATAGYM_DEBUG_KEYSTORE` con la ruta completa de una clave de depuración. Si no se define, reutiliza la clave del entorno original cuando está disponible o crea una en `$HOME\.android\ratagym-debug.keystore`. La clave usa la configuración de depuración de Android. Guardala fuera del repositorio y conservá la misma para futuras actualizaciones de tus propias compilaciones.

Una APK firmada con una clave nueva no puede actualizar directamente la APK del repositorio. Probala en un emulador o dispositivo separado si tenés datos que querés conservar.

[Volver al README](../README.md)
