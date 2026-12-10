@echo off
rem build.bat - builds the APK on your own PC (optional: GitHub Actions can build it for you instead).
rem Needs once:  winget install EclipseAdoptium.Temurin.17.JDK
rem              plus the Android SDK (easiest: install Android Studio once, or the command-line tools)
rem              and ANDROID_HOME set, e.g.  setx ANDROID_HOME "%LOCALAPPDATA%\Android\Sdk"
cd /d "%~dp0"
call gradlew.bat assembleDebug || (echo Build failed. & exit /b 1)
copy /y "app\build\outputs\apk\debug\app-debug.apk" "app-debug.apk" >nul
echo Built app-debug.apk. Now run:  deploy.bat ^<TV_IP^>
