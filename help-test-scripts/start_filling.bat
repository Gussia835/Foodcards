@echo off
chcp 65001 > nul

SET SQL_SCRIPT=scripts\fill_GRU_VISTA_TAB.sql
SET DB_PASSWORD=gru_password

docker ps --format "{{.Names}}" | findstr /C:"gru_db" >nul
if errorlevel 1 (
    echo [ERROR] Контейнер gru_db не запущен!
    echo Запустите: docker compose up -d oracle
    pause
    exit /b 1
)

if not exist "%~dp0%SQL_SCRIPT%" (
    echo [ERROR] Файл %SQL_SCRIPT% не найден!
    echo Ожидаемый путь: %~dp0%SQL_SCRIPT%
    pause
    exit /b 1
)


type "%~dp0%SQL_SCRIPT%" | docker exec -i gru_db sqlplus -S GRU/%DB_PASSWORD%@//localhost:1521/XEPDB1

if errorlevel 1 (
    echo [ERROR] Ошибка при выполнении скрипта в Oracle!
    pause
    exit /b 1
)

echo [SUCCESS] Данные GRU_VISTA_TAB успешно загружены!
pause
