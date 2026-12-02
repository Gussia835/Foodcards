-- Очищаем таблицы перед заполнением
TRUNCATE TABLE ACC_APP_DISPATCHER.APP_DISPATCHER_PERMISSION RESTART IDENTITY CASCADE;
TRUNCATE TABLE ACC_APP_DISPATCHER.ACCOUNT_REF_DATABASE_INFO RESTART IDENTITY CASCADE;
TRUNCATE TABLE ACC_APP_DISPATCHER.APP_DISPATCHER_TRANS RESTART IDENTITY CASCADE;

-- Заполняем пользователей (Permissions)
INSERT INTO ACC_APP_DISPATCHER.APP_DISPATCHER_PERMISSION (ID, LOGIN, PASS_BCRYPT, PERMISSION, INS_TS, UPD_TS)
VALUES
    ('a1b2c3d4-e5f6-7890-abcd-ef1234567890', 'changer_user', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 1, NOW(), NOW()),
    ('b2c3d4e5-f6a7-8901-bcde-f12345678901', 'blocked_service', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 0, NOW(), NOW()),
    ('c3d4e5f6-a7b8-9012-cdef-123456789012', 'test_admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 1, NOW(), NOW());

-- 2. Заполняем Account Ref Info
INSERT INTO ACC_APP_DISPATCHER.ACCOUNT_REF_DATABASE_INFO (ID, ACCOUNT, JDBC_URL, JDBC_TYPE, STATUS, INS_TS, UPD_TS)
SELECT
    gen_random_uuid(),
    -- Первые 20: счета вида 4276XXXXXXXXXXXXX (совпадают с Oracle паттерном)
    -- Остальные: уникальные счета для проверки "не найдено"
    CASE
        WHEN i <= 20 THEN LPAD((4276000000000000 + i)::TEXT, 16, '0')
        ELSE LPAD((5000000000000000 + i)::TEXT, 16, '0')
    END AS account,
    CASE
        WHEN i % 3 = 0 THEN 'jdbc:postgresql://pom_db:5432/pom_db'
        WHEN i % 3 = 1 THEN 'jdbc:oracle:thin:@gru_db:1521/XEPDB1'
        ELSE NULL -- Тестовый случай: нет JDBC URL
    END AS jdbc_url,
    CASE
        WHEN i % 3 = 0 THEN 'POSTGRES'
        WHEN i % 3 = 1 THEN 'ORACLE'
        ELSE 'UNKNOWN'
    END AS jdbc_type,
    CASE
        WHEN i % 10 = 0 THEN 'BLOCK' -- Каждый 10-й заблокирован
        ELSE 'ACTIVE'
    END AS status,
    NOW(),
    NOW()
FROM generate_series(1, 100) AS i;

-- Проверка результата
SELECT
    COUNT(*) AS total_records,
    COUNT(CASE WHEN STATUS = 'ACTIVE' THEN 1 END) AS active_count,
    COUNT(CASE WHEN JDBC_URL IS NULL THEN 1 END) AS no_url_count,
    COUNT(CASE WHEN ACCOUNT LIKE '4276%' THEN 1 END) AS matched_with_gru_count
FROM ACC_APP_DISPATCHER.ACCOUNT_REF_DATABASE_INFO;