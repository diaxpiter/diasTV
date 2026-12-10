@echo off
setlocal EnableDelayedExpansion
rem deploy.bat - installs TV Home on the TV and makes it the home screen.
rem Usage:  deploy.bat 192.168.1.130 [path\to\app-debug.apk]
rem If no APK path is given it looks for app-debug.apk next to this file, then in the Gradle build folder.

if "%~1"=="" (echo Usage: deploy.bat ^<TV_IP^> [apk] & exit /b 1)
set "IP=%~1"
echo %IP% | findstr ":" >nul && (set "DEV=%IP%") || (set "DEV=%IP%:5555")

set "APK=%~2"
if "%APK%"=="" if exist "%~dp0app-debug.apk" set "APK=%~dp0app-debug.apk"
if "%APK%"=="" if exist "%~dp0app\build\outputs\apk\debug\app-debug.apk" set "APK=%~dp0app\build\outputs\apk\debug\app-debug.apk"
if "%APK%"=="" (echo No APK found. Download it from GitHub Actions and put app-debug.apk next to this file. & exit /b 1)

set "LOG=%USERPROFILE%\tv-tune-backup\disabled.txt"
if not exist "%USERPROFILE%\tv-tune-backup" mkdir "%USERPROFILE%\tv-tune-backup"
if not exist "%LOG%" type nul > "%LOG%"

where adb >nul 2>&1 || (echo adb not found. Run: winget install Google.PlatformTools & exit /b 1)
adb connect %DEV% >nul
set "STATE="
for /f %%s in ('adb -s %DEV% get-state 2^>nul') do set "STATE=%%s"
if not "%STATE%"=="device" (echo Can't reach the TV at %DEV%. Is USB debugging on? & exit /b 1)

echo ^>^> Installing %APK%
adb -s %DEV% install -r "%APK%" || (echo Install failed. & exit /b 1)

echo ^>^> Setting TV Home as the home app
adb -s %DEV% shell cmd package set-home-activity com.pedro.tvhome/.MainActivity

rem Google TV ignores the home setting, so its own home screen has to be switched off.
adb -s %DEV% exec-out pm list packages > "%TEMP%\tvpk.txt"
for %%p in (com.google.android.apps.tv.launcherx com.google.android.tungsten.setupwraith com.google.android.tvlauncher) do (
  findstr /r /c:"^package:%%p\>" "%TEMP%\tvpk.txt" >nul && (
    adb -s %DEV% shell pm disable-user --user 0 %%p >nul 2>&1
    findstr /x /c:"%%p" "%LOG%" >nul || echo %%p>> "%LOG%"
    echo    disabled stock launcher %%p
  )
)

adb -s %DEV% shell input keyevent KEYCODE_HOME
echo.
echo Done. Press Home on the remote: you should see TV Home.
echo To undo:  restore-launcher.bat %IP%
endlocal
