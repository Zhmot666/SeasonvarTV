# Отладка приложения через ADB + JDWP (jdb)
# Использование: .\debug-adb.ps1 [IP:port]
# Пример: .\debug-adb.ps1 192.168.100.4:5555

param(
    [string]$Device = "192.168.100.4:5555",
    [int]$JdwpPort = 8700,
    [switch]$NoStart
)

$ErrorActionPreference = "Stop"
$adb = $env:ANDROID_HOME
if (-not $adb) { $adb = "$env:LOCALAPPDATA\Android\Sdk" }
$adb = Join-Path $adb "platform-tools\adb.exe"
if (-not (Test-Path $adb)) { Write-Error "ADB not found. Set ANDROID_HOME or install Android SDK." }

$pkg = "ru.seasonvar.tv"
$activity = "ru.seasonvar.tv/.ui.MainActivity"

# Подключение к устройству (если по сети)
if ($Device -match ":") {
    & $adb connect $Device 2>&1 | Out-Null
}

$adbArgs = @()
if ($Device) { $adbArgs = @("-s", $Device) }

# Запуск в режиме ожидания отладчика
if (-not $NoStart) {
    Write-Host "Starting app in debug mode (wait for debugger)..."
    & $adb @adbArgs shell am start -D -n $activity
    Start-Sleep -Seconds 2
}

# Получить PID процесса
$pidLine = & $adb @adbArgs shell pidof $pkg 2>$null
$pid = ($pidLine -split '\s+')[0]
if (-not $pid) {
    Write-Error "App process not found. Start the app first (without -NoStart) or check package name."
}

Write-Host "App PID: $pid"

# Убрать старый forward и создать новый
& $adb @adbArgs forward --remove tcp:$JdwpPort 2>$null
& $adb @adbArgs forward "tcp:$JdwpPort" "jdwp:$pid"
if ($LASTEXITCODE -ne 0) { Write-Error "adb forward failed." }

Write-Host "JDWP forward: localhost:$JdwpPort -> jdwp:$pid"
Write-Host ""
Write-Host "Attach debugger (jdb from JDK):"
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$sourcePath = Join-Path $scriptDir "app\src\main\java"
Write-Host "  jdb -attach localhost:$JdwpPort -sourcepath `"$sourcePath`""
Write-Host ""
Write-Host "Or in Android Studio: Run -> Attach to process -> ru.seasonvar.tv (device $Device)"
Write-Host ""
Write-Host "In jdb: type 'run' to resume the app."
