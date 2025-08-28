@echo off
echo Building OTP Listener APK...
echo.

REM Check if gradlew exists, if not generate it
if not exist "gradlew.bat" (
    echo Gradle wrapper not found. Generating wrapper...
    gradle wrapper
    if %ERRORLEVEL% NEQ 0 (
        echo Error: Failed to generate Gradle wrapper. Please ensure Gradle is installed.
        echo You can install Gradle from: https://gradle.org/install/
        pause
        exit /b 1
    )
    echo Gradle wrapper generated successfully.
    echo.
)

echo Cleaning previous build...
call gradlew.bat clean

echo Building debug APK...
call gradlew.bat assembleDebug

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ✓ Build successful!
    echo APK location: app\build\outputs\apk\debug\app-debug.apk
    echo.
    echo To install on device, run:
    echo gradlew.bat installDebug
) else (
    echo.
    echo ✗ Build failed!
    echo Please check the error messages above.
)

echo.
pause
