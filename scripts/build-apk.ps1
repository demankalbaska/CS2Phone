#requires -Version 5.1
<#
.SYNOPSIS
    Build CS2Phone APK without Gradle: aapt2 -> javac -> d8 -> zipalign -> apksigner.

.DESCRIPTION
    Needs JDK 17 (JAVA_HOME or javac on PATH) and Android SDK build-tools 35.0.0
    plus platform android-35 (android.jar). The SDK is looked up in
    ANDROID_HOME, ANDROID_SDK_ROOT, %LOCALAPPDATA%\Android\Sdk and C:\Android\sdk.

    Output: dist\CS2Phone-<Version>.apk (debug-signed, installable on the phone).

.EXAMPLE
    .\scripts\build-apk.ps1
    .\scripts\build-apk.ps1 -Version 1.0.1
#>
param(
    [string]$Version = "1.1.1",
    [int]$VersionCode = 3,
    [string]$BuildToolsVersion = "35.0.0",
    [string]$Platform = "android-35"
)

# Native SDK tools (aapt2, keytool, apksigner) write progress to stderr; PowerShell 5.1
# turns native stderr into a terminating error under "Stop", so every tool call is
# checked through $LASTEXITCODE instead.
$ErrorActionPreference = "Continue"

$root = Split-Path -Parent $PSScriptRoot
$build = Join-Path $root "build"
$dist = Join-Path $root "dist"
$gen = Join-Path $build "gen"
$classes = Join-Path $build "classes"
$dex = Join-Path $build "dex"
$manifest = Join-Path $root "app\src\main\AndroidManifest.xml"
$resDir = Join-Path $root "app\src\main\res"
$assetsDir = Join-Path $root "config"
$srcDir = Join-Path $root "app\src\main\java\com\cs2phone\app"
$mergeDex = Join-Path $PSScriptRoot "merge_dex.py"

function Fail([string]$Message) {
    Write-Host "ERROR: $Message" -ForegroundColor Red
    exit 1
}

# ------------------------------------------------------------------ toolchain lookup

function Resolve-SdkRoot {
    $candidates = @()
    if ($env:ANDROID_HOME) { $candidates += $env:ANDROID_HOME }
    if ($env:ANDROID_SDK_ROOT) { $candidates += $env:ANDROID_SDK_ROOT }
    if ($env:LOCALAPPDATA) { $candidates += (Join-Path $env:LOCALAPPDATA "Android\Sdk") }
    $candidates += "C:\Android\sdk"
    $candidates += (Join-Path $root ".android-sdk")
    foreach ($c in $candidates) {
        if ($c -and (Test-Path -LiteralPath (Join-Path $c "build-tools"))) {
            return (Resolve-Path -LiteralPath $c).Path
        }
    }
    Fail "Android SDK not found. Set ANDROID_HOME or install build-tools/platforms under C:\Android\sdk."
}

$sdk = Resolve-SdkRoot

$btRoot = Join-Path $sdk "build-tools"
$bt = Join-Path $btRoot $BuildToolsVersion
if (-not (Test-Path -LiteralPath (Join-Path $bt "aapt2.exe"))) {
    $found = Get-ChildItem -LiteralPath $btRoot -Directory -ErrorAction SilentlyContinue |
        Where-Object { Test-Path -LiteralPath (Join-Path $_.FullName "aapt2.exe") } |
        Sort-Object Name -Descending | Select-Object -First 1
    if (-not $found) { Fail "aapt2.exe not found under $btRoot. Install build-tools;35.0.0." }
    $bt = $found.FullName
}
foreach ($tool in @("aapt2.exe", "zipalign.exe", "apksigner.bat", "d8.bat")) {
    if (-not (Test-Path -LiteralPath (Join-Path $bt $tool))) { Fail "Missing $tool in $bt" }
}

$platformJar = Join-Path $sdk "platforms\$Platform\android.jar"
if (-not (Test-Path -LiteralPath $platformJar)) {
    $foundPlatform = Get-ChildItem -LiteralPath (Join-Path $sdk "platforms") -Directory -ErrorAction SilentlyContinue |
        Where-Object { Test-Path -LiteralPath (Join-Path $_.FullName "android.jar") } |
        Sort-Object Name -Descending | Select-Object -First 1
    if (-not $foundPlatform) { Fail "android.jar not found under $sdk\platforms. Install platforms;android-35." }
    $platformJar = Join-Path $foundPlatform.FullName "android.jar"
}

$javac = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME "bin\javac.exe" } else { $null }
if (-not $javac -or -not (Test-Path -LiteralPath $javac)) {
    $cmd = Get-Command javac.exe -ErrorAction SilentlyContinue
    if (-not $cmd) { Fail "javac not found. Install JDK 17 and set JAVA_HOME or add its bin to PATH." }
    $javac = $cmd.Source
}
$keytool = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME "bin\keytool.exe" } else { $null }
if (-not $keytool -or -not (Test-Path -LiteralPath $keytool)) {
    $cmd = Get-Command keytool.exe -ErrorAction SilentlyContinue
    if (-not $cmd) { Fail "keytool not found. Install JDK 17." }
    $keytool = $cmd.Source
}
$javaCmd = Get-Command java.exe -ErrorAction SilentlyContinue
if (-not $javaCmd -and $env:JAVA_HOME) {
    $candidate = Join-Path $env:JAVA_HOME "bin\java.exe"
    if (Test-Path -LiteralPath $candidate) { $env:PATH = (Join-Path $env:JAVA_HOME "bin") + ";" + $env:PATH }
}

$python = Get-Command python.exe -ErrorAction SilentlyContinue
if (-not $python) { $python = Get-Command py.exe -ErrorAction SilentlyContinue }
if (-not $python) { Fail "Python 3 not found on PATH (needed for scripts\merge_dex.py)." }

Write-Host "SDK:        $sdk"
Write-Host "Build-tools:$bt"
Write-Host "Platform:   $platformJar"
Write-Host "javac:      $javac"

# ------------------------------------------------------------------ clean intermediates

foreach ($dir in @($build, $dist)) {
    if (Test-Path -LiteralPath $dir) { Remove-Item -LiteralPath $dir -Recurse -Force }
}
New-Item -ItemType Directory -Force -Path $gen, $classes, $dex, $dist | Out-Null

# ------------------------------------------------------------------ aapt2 compile

$resZip = Join-Path $build "res.zip"
& (Join-Path $bt "aapt2.exe") compile --dir $resDir -o $resZip
if ($LASTEXITCODE -ne 0) { Fail "aapt2 compile failed ($LASTEXITCODE)" }

# ------------------------------------------------------------------ aapt2 link

$baseApk = Join-Path $build "base.apk"
& (Join-Path $bt "aapt2.exe") link `
    -I $platformJar `
    --manifest $manifest `
    -A $assetsDir `
    --java $gen `
    --min-sdk-version 29 `
    --target-sdk-version 35 `
    --version-code $VersionCode `
    --version-name $Version `
    --auto-add-overlay `
    -o $baseApk `
    $resZip
if ($LASTEXITCODE -ne 0) { Fail "aapt2 link failed ($LASTEXITCODE)" }

$rJava = Get-ChildItem -LiteralPath $gen -Recurse -Filter "R.java" | Select-Object -First 1
if (-not $rJava) { Fail "aapt2 did not generate R.java under $gen" }

# ------------------------------------------------------------------ javac

$sources = @($rJava.FullName) + @(Get-ChildItem -LiteralPath $srcDir -Filter "*.java" | ForEach-Object { $_.FullName })
& $javac --release 11 -Xlint:-options -encoding UTF-8 -classpath $platformJar -d $classes @sources
if ($LASTEXITCODE -ne 0) { Fail "javac failed ($LASTEXITCODE)" }

# ------------------------------------------------------------------ d8

$classFiles = @(Get-ChildItem -LiteralPath $classes -Recurse -Filter "*.class" | ForEach-Object { $_.FullName })
if ($classFiles.Count -eq 0) { Fail "javac produced no .class files" }
& (Join-Path $bt "d8.bat") --release --min-api 29 --lib $platformJar --output $dex @classFiles
if ($LASTEXITCODE -ne 0) { Fail "d8 failed ($LASTEXITCODE)" }
if (-not (Test-Path -LiteralPath (Join-Path $dex "classes.dex"))) { Fail "d8 did not produce classes.dex" }

# ------------------------------------------------------------------ merge dex into APK

$unsigned = Join-Path $build "unsigned.apk"
& $python.Source $mergeDex $baseApk $dex $unsigned
if ($LASTEXITCODE -ne 0) { Fail "merge_dex.py failed ($LASTEXITCODE)" }

# ------------------------------------------------------------------ zipalign

$aligned = Join-Path $build "aligned.apk"
& (Join-Path $bt "zipalign.exe") -f -p 4 $unsigned $aligned
if ($LASTEXITCODE -ne 0) { Fail "zipalign failed ($LASTEXITCODE)" }

# ------------------------------------------------------------------ sign (debug keystore, generated once)

$keystore = Join-Path $root "keystore\debug.keystore"
if (-not (Test-Path -LiteralPath $keystore)) {
    New-Item -ItemType Directory -Force -Path (Split-Path -Parent $keystore) | Out-Null
    & $keytool -genkeypair -keystore $keystore -alias androiddebugkey `
        -storepass android -keypass android -keyalg RSA -keysize 2048 -validity 10000 `
        -dname "CN=Android Debug,O=Android,C=US"
    if ($LASTEXITCODE -ne 0) { Fail "keytool failed ($LASTEXITCODE)" }
}

$outApk = Join-Path $dist "CS2Phone-$Version.apk"
& (Join-Path $bt "apksigner.bat") sign `
    --ks $keystore --ks-key-alias androiddebugkey `
    --ks-pass pass:android --key-pass pass:android `
    --out $outApk $aligned
if ($LASTEXITCODE -ne 0) { Fail "apksigner sign failed ($LASTEXITCODE)" }

& (Join-Path $bt "apksigner.bat") verify --verbose $outApk
if ($LASTEXITCODE -ne 0) { Fail "apksigner verify failed ($LASTEXITCODE)" }

# ------------------------------------------------------------------ report

$badging = & (Join-Path $bt "aapt2.exe") dump badging $outApk
if ($LASTEXITCODE -ne 0) { Fail "aapt2 dump badging failed ($LASTEXITCODE)" }
$badging | Select-Object -First 3

$size = [math]::Round((Get-Item -LiteralPath $outApk).Length / 1024, 1)
Write-Host ""
Write-Host "APK: $outApk ($size KB)"
