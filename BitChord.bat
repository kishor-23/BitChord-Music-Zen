@echo off
setlocal

set "ROOT=%~dp0"
set "APP_EXE=%ROOT%desktopApp\build\compose\binaries\main\app\BitChord\BitChord.exe"

if not exist "%APP_EXE%" (
    echo Building BitChord desktop executable...
    if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" (
        set "PATH=%JAVA_HOME%\bin;%PATH%"
    )
    call "%ROOT%gradlew.bat" :desktopApp:createDistributable
    if errorlevel 1 (
        echo Failed to build BitChord.exe.
        pause
        exit /b 1
    )
)

start "" "%APP_EXE%" %*
endlocal
