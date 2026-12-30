param(
    [string]$NativeLib = "$PSScriptRoot\..\libapp.so",
    [string]$OutApk = "$PSScriptRoot\..\build\RataGym-debug.apk",
    [switch]$SkipJava
)

$ErrorActionPreference = "Stop"

$Root = Split-Path $PSScriptRoot
$Build = Join-Path $Root "build"
if (-not $env:RATAGYM_BUILD -and (Test-Path "D:\BloodToolchain\RataGym-build\assets\exercises.json")) { $env:RATAGYM_BUILD = "D:\BloodToolchain\RataGym-build" }
if ($env:RATAGYM_BUILD) { $Build = [IO.Path]::GetFullPath($env:RATAGYM_BUILD) }
$Sdk = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { "$env:LOCALAPPDATA\Android\Sdk" }
$AndroidJar = Join-Path $Sdk "platforms\android-36.1\android.jar"
$BuildTools = Join-Path $Sdk "build-tools\36.1.0"
$Jdk = if ($env:JAVA_HOME) { $env:JAVA_HOME } else { "C:\Program Files\Java\jdk-24" }
$Javac = Join-Path $Jdk "bin\javac.exe"

$KeyStore = if ($env:RATAGYM_DEBUG_KEYSTORE) {
    $env:RATAGYM_DEBUG_KEYSTORE
} elseif (Test-Path "D:\BloodToolchain\keys\debug.keystore") {
    "D:\BloodToolchain\keys\debug.keystore"
} else {
    Join-Path $HOME ".android\ratagym-debug.keystore"
}

New-Item -ItemType Directory -Force -Path $Build | Out-Null

if (-not (Test-Path $NativeLib) -or -not (Test-Path "$Root\build\workout.h")) {
    throw "Missing native library or build/workout.h. Run blood build as described in docs/COMPILAR.md."
}
if (-not $env:ANDROID_NDK_HOME) { $env:ANDROID_NDK_HOME = "D:\BloodToolchain\ndk\android-ndk-r30" }
$clang = Join-Path $env:ANDROID_NDK_HOME "toolchains\llvm\prebuilt\windows-x86_64\bin\clang.exe"
$bridge = Join-Path $Build "libengine.so"
& $clang --target=aarch64-linux-android28 -O2 -shared -fPIC "-Wl,-z,max-page-size=16384" "-Wl,-z,defs" "-I$Root\build" (Join-Path $Root "android\engine.c") $NativeLib -o $bridge
if ($LASTEXITCODE -ne 0) { throw "JNI build failed" }
if (-not (Test-Path "$Build\assets\exercises.json")) {
    python "$Root\scripts\catalog.py"
    if ($LASTEXITCODE -ne 0) { throw "Catalog failed" }
}


$d8Bat = Join-Path $BuildTools "d8.bat"
$aapt2 = Join-Path $BuildTools "aapt2.exe"
$zipalign = Join-Path $BuildTools "zipalign.exe"
$apksigner = Join-Path $BuildTools "apksigner.bat"

if (-not $SkipJava) {
    Write-Host "[1/6] javac"
    $classes = Join-Path $Build "classes"
    if (([IO.Path]::GetFullPath($classes)) -ne "$Build\classes" -or ((Test-Path $classes) -and (Get-Item $classes).LinkType)) { throw "Invalid classes path" }
    if (Test-Path $classes) { Remove-Item -Recurse -Force -LiteralPath $classes }
    New-Item -ItemType Directory -Force -Path $classes | Out-Null
    $sources = @()
    $sources += Get-ChildItem (Join-Path $Root "android\java\com") -Recurse -Filter *.java | ForEach-Object { $_.FullName }
    $sourceList = Join-Path $Build "sources.txt"
    $sources | Set-Content -Path $sourceList -Encoding ASCII
    & $Javac -encoding UTF-8 -source 8 -target 8 -classpath $AndroidJar -Xlint:-options -d $classes "@$sourceList"
    if ($LASTEXITCODE -ne 0) { throw "javac failed" }

    Write-Host "[2/6] d8"
    $dexDir = Join-Path $Build "dex"
    if (([IO.Path]::GetFullPath($dexDir)) -ne "$Build\dex" -or ((Test-Path $dexDir) -and (Get-Item $dexDir).LinkType)) { throw "Invalid dex path" }
    if (Test-Path $dexDir) { Remove-Item -Recurse -Force -LiteralPath $dexDir }
    New-Item -ItemType Directory -Force -Path $dexDir | Out-Null
    $classFiles = Get-ChildItem $classes -Recurse -Filter *.class | ForEach-Object { $_.FullName }
    $classList = Join-Path $Build "classes.txt"
    $classFiles | Set-Content -Path $classList -Encoding ASCII
    $env:JAVA_HOME = $Jdk
    $env:Path = "$Jdk\bin;$env:Path"
    & cmd /c "`"$d8Bat`" --release --min-api 28 --lib `"$AndroidJar`" --output `"$dexDir`" `"@$classList`""
    if ($LASTEXITCODE -ne 0) { throw "d8 failed" }
}

Write-Host "[3/6] aapt2 compile"
$compiled = Join-Path $Build "res.zip"
& $aapt2 compile --dir (Join-Path $Root "android\res") -o $compiled
if ($LASTEXITCODE -ne 0) { throw "aapt2 compile failed" }

Write-Host "[4/6] aapt2 link"
$baseApk = Join-Path $Build "base.apk"
& $aapt2 link -o $baseApk -I $AndroidJar --manifest (Join-Path $Root "android\AndroidManifest.xml") --min-sdk-version 28 --target-sdk-version 36 --version-code 5 --version-name 0.5.0 $compiled
if ($LASTEXITCODE -ne 0) { throw "aapt2 link failed" }

Write-Host "[5/6] add dex + native lib"
Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem
$unsigned = Join-Path $Build "unsigned.apk"
Copy-Item $baseApk $unsigned -Force
$dexFile = Join-Path $Build "dex\classes.dex"
if (-not (Test-Path $dexFile)) { throw "Missing $dexFile" }
$zip = [System.IO.Compression.ZipFile]::Open($unsigned, [System.IO.Compression.ZipArchiveMode]::Update)
try {
    $e = $zip.CreateEntry("classes.dex", [System.IO.Compression.CompressionLevel]::Optimal)
    $es = $e.Open()
    $bytes = [System.IO.File]::ReadAllBytes($dexFile)
    $es.Write($bytes, 0, $bytes.Length)
    $es.Close()

    $e = $zip.CreateEntry("lib/arm64-v8a/libapp.so", [System.IO.Compression.CompressionLevel]::NoCompression)
    $es = $e.Open()
    $bytes = [System.IO.File]::ReadAllBytes($NativeLib)
    $es.Write($bytes, 0, $bytes.Length)
    $es.Close()
    [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $bridge, "lib/arm64-v8a/libengine.so", [System.IO.Compression.CompressionLevel]::NoCompression) | Out-Null
} finally {
    $zip.Dispose()
}

# On Windows aapt2 -A uses backslashes in nested asset paths.
python "$Root\scripts\pack-assets.py" $Build
if ($LASTEXITCODE -ne 0) { throw "Asset packaging failed" }
Write-Host "[6/6] zipalign + sign"
$aligned = Join-Path $Build "aligned.apk"
& $zipalign -f -P 16 4 $unsigned $aligned
if ($LASTEXITCODE -ne 0) { throw "zipalign failed" }

if (-not (Test-Path $KeyStore)) {
    New-Item -ItemType Directory -Force -Path (Split-Path $KeyStore) | Out-Null
    $keytool = Join-Path $Jdk "bin\keytool.exe"
    & $keytool -genkeypair -v -keystore $KeyStore -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
    if ($LASTEXITCODE -ne 0) { throw "keytool failed" }
}

New-Item -ItemType Directory -Force -Path (Split-Path $OutApk) | Out-Null
& cmd /c "`"$apksigner`" sign --ks `"$KeyStore`" --ks-pass pass:android --key-pass pass:android --ks-key-alias androiddebugkey --out `"$OutApk`" `"$aligned`""
if ($LASTEXITCODE -ne 0) { throw "apksigner failed" }

Write-Host "Built: $OutApk"
Get-Item $OutApk | Select-Object FullName, @{n='KB';e={[math]::Round($_.Length/1KB,1)}} | Format-Table -AutoSize | Out-String
