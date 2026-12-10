@echo off
setlocal
rem restore-launcher.bat - brings back the TV's original home screen.
rem Usage:  restore-launcher.bat 192.168.1.130 [uninstall]

if "%~1"=="" (echo Usage: restore-launcher.bat ^<TV_IP^> [uninstall] & exit /b 1)
set "IP=%~1"
echo %IP% | findstr ":" >nul && (set "DEV=%IP%") || (set "DEV=%IP%:5555")
adb connect %DEV% >nul

for %%p in (com.google.android.apps.tv.launcherx com.google.android.tungsten.setupwraith com.google.android.tvlauncher) do (
  adb -s %DEV% shell pm enable --user 0 %%p >nul 2>&1 && echo    enabled %%p
)
if /i "%~2"=="uninstall" adb -s %DEV% uninstall com.pedro.tvhome
adb -s %DEV% shell input keyevent KEYCODE_HOME
echo Done. If Home still opens TV Home, pick the original under Settings ^> Apps ^> Default apps ^> Home, or reboot:  adb -s %DEV% reboot
endlocal
