@echo off
cd /d "%~dp0"
where javaw >nul 2>nul
if errorlevel 1 (
    echo Java nao encontrado. Instale o Java 17 ou mais novo: https://adoptium.net
    pause
    exit /b 1
)
start "" javaw --enable-native-access=ALL-UNNAMED -jar ServiFacil.jar
