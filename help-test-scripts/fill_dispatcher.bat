@echo off
chcp 65001 >nul
setlocal

SET SQL_SCRIPT=scripts\fill-dispatcher.sql

docker ps --format "{{.Names}}" | findstr /C:"pom_db" >nul
if errorlevel 1 (
    echo [ERROR] Контейнер pom_db не запущен!
    echo Запустите: docker compose up -d postgres
    pause
    exit /b 1
)

if not exist "%~dp0%SQL_SCRIPT%" (
    echo [ERROR] Файл %SQL_SCRIPT% не найден!
    echo Ожидаемый путь: %~dp0%SQL_SCRIPT%
    pause
    exit /b 1
)

type "%~dp0%SQL_SCRIPT%" | docker exec -i pom_db psql -U pom -d pom_db

if errorlevel 1 (
    echo [ERROR] Ошибка при выполнении скрипта!
    pause
    exit /b 1
)

echo [SUCCESS] Данные успешно загружены!
pause