@echo off
chcp 65001 >nul

REM Проверяем, запущен ли контейнер postgres
docker ps --format "{{.Names}}" | findstr /C:"pom_db" >nul
if errorlevel 1 (
    echo [ERROR] Контейнер pom_db не запущен! Запустите: docker compose up -d postgres
    pause
    exit /b 1
)

echo [INFO] Подключение к базе данных...
docker exec -i pom_db psql -U pom -d pom_db -f scripts/fill-dispatcher-data.sql

if errorlevel 1 (
    echo [ERROR] Ошибка при выполнении скрипта!
    pause
    exit /b 1
)

echo [SUCCESS] Данные успешно загружены!
pause