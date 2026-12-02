# App-Dispatcher Service
App-Dispatcher — это централизованный REST-сервис маршрутизации и управления доступом к источникам данных. Написан на Quarkus (Java 21) и собран как GraalVM Native Image. Сервис выступает единой точкой входа для получения JDBC-URL по списку счетов, обеспечивая валидацию прав доступа, аудит запросов и группировку ответов по типам подключения.

## Технологический стек

| Компонент | Технология | Назначение |
| :--- | :--- | :--- |
| Runtime | Quarkus 3.x + Java 21 | Основной фреймворк и язык |
| Native Build | GraalVM Mandrel / UBI9 | Компиляция в нативный бинарник |
| Database | PostgreSQL 15 + Hibernate Panache | Хранение конфигурации, прав и транзакций |
| Security | Jasypt + BCrypt | Шифрование паролей и хеширование учетных записей |
| Validation | Hibernate Validator | Валидация входящих DTO (Jakarta Bean Validation) |
| Build Tool | Gradle 8.5 | Сборка, тесты, управление зависимостями |
| Observability | Micrometer + Prometheus | Метрики производительности |
| Containerization | Docker Compose v2 | Оркестрация локального окружения |

## Спецификация API
POST /api/dispatcher/get-datasource-by-account
Получение информации о подключении к БД для списка счетов.

Заголовки
| Key | Value | Описание |
| Authorization | Basic {Base64(login:pass)} | Учетные данные сервиса |

### Request Body

```json
{
  "data": {
    "systemId": "APP_CHANGER",
    "requestId": "550e8400-e29b-41d4-a716-446655440000",
    "accounts": [
      "4276000000000001",
      "4276000000000002"
    ]
  }
}
```

### Response Body (Success)
```json
{
  "requestId": "550e8400-e29b-41d4-a716-446655440000",
  "systemId": "APP_DISPATCHER",
  "status": "SUCCESS",
  "data": {
    "datasource": [
      {
        "jdbc_url": "jdbc:postgresql://pom_db:5432/pom_db",
        "account": ["4276000000000001", "4276000000000002"]
      },
      {
        "jdbc_url": null,
        "account": ["4276000000000003"]
      }
    ]
  }
}
```

### Response Body (Error)
```json
{
"requestId": "550e8400-e29b-41d4-a716-446655440000",
"systemId": "APP_DISPATCHER",
"status": "ERROR",
"error": {
"code": "ACCESS_DENIED",
"message": "Service does not have permission to access data"
}
}
```

## Алгоритм работы эндпоинта

Прием запроса: Получение REST POST запроса на /get-datasource-by-account.
Валидация: Проверка параметров через Jakarta Bean Validation (@Valid). При ошибке возвращается 400 Bad Request с описанием недостающих/невалидных полей.
Аудит (Start): Создание записи в транзакционной таблице со статусом NEW.
Авторизация: Проверка наличия и валидности прав у сервиса (Basic Auth + таблица разрешений).
Если доступ запрещен: Возврат ошибки 403 Forbidden, обновление статуса транзакции на ACCESS_DENIED.
Поиск datasource: Формирование запроса к ACC_APP_DISPATCHER.account_ref_database_info по списку счетов из DTO.
Группировка ответа: Агрегация результатов по уникальным jdbc_url. Счета без найденного URL группируются в отдельный блок с jdbc_url: null.
Формирование ответа: Сборка финального JSON согласно спецификации.
Аудит (End): Обновление записи в транзакционной таблице: сохранение resp_data, status=SUCCESS, upd_ts.

## Запуск через Docker

Файл .env в корне проекта
### Структура переменных окружения (.env)
```
POSTGRES_PASSWORD=postgres
DISPATCHER_LOGIN=changer_user
JASYPT_ENCRYPTOR_PASSWORD=password
QUARKUS_DATASOURCE_JDBC_URL=jdbc:postgresql://pom_db:5432/pom_db
```

## Команды запуска

### Запуск Dispatcher с Postgres:
```bash
docker compose up -d app-dispatcher postgres
```

### Пересборка Native Image:
```bash
docker compose build app-dispatcher
```

## Тестирование

| Команда | Описание |
| :--- | :--- |
| `./gradlew test` | Unit-тесты валидации, авторизации и маппинга |
| `./gradlew integrationTest` | E2E тесты REST-эндопинта с реальной БД |
| `./gradlew check` | Полный прогон всех тестов |

## Взаимодействие с App-Changer
App-Dispatcher является критической зависимостью для App-Changer.

- Changer вызывает этот эндпоинт на этапе Processing Stream.
- Ответ Dispatcher'а определяет, в какую именно БД (Oracle/Postgres) будет направлена транзакция.
- Если Dispatcher недоступен или возвращает ошибку, Changer фиксирует это в своей транзакционной таблице и переходит к обработке следующего пакета, не блокируя весь поток.