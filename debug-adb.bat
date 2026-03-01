@echo off
REM Отладка через ADB: запуск приложения в режиме -D, проброс JDWP, подсказка для jdb
REM Использование: debug-adb.bat [IP:port]
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0debug-adb.ps1" %*
