# Документация для защиты ЛР №1–№4 (Вариант 9: «Авиакомпания»)

В этой папке собрано подробное описание устройства каждой лабораторной работы в репозитории `PORES`. Материалы предназначены для подготовки к защите: в каждом файле разобраны архитектура, схема БД, поток обработки запросов, ключевые классы, запуск и типовые вопросы преподавателя.

## Содержание

| Лабораторная | Файл | Что добавлено на этом этапе |
| --- | --- | --- |
| ЛР №1 | [lab1-how-it-works.md](lab1-how-it-works.md) | Базовый Spring Boot MVC-сервис (5 слоёв), ООП-иерархия самолётов, PostgreSQL + JDBC (`JdbcTemplate`), 4 таблицы, CRUD REST API, страница «Hello world», Docker Compose |
| ЛР №2 | [lab2-how-it-works.md](lab2-how-it-works.md) | Бизнес-логика варианта 9 (суммарная вместимость/грузоподъёмность, сортировка по дальности, поиск по расходу топлива, смена статуса и транзакционный перевод борта), отдельный SPA на React + TypeScript + Vite, проксирование через Nginx |
| ЛР №3 | [lab3-how-it-works.md](lab3-how-it-works.md) | Spring Security 6 (сессии `JSESSIONID` + BCrypt + SPA CSRF `X-XSRF-TOKEN`), RBAC (`ROLE_USER` / `ROLE_ADMIN`), валидация с `fieldErrors`, личный кабинет с чартерными заявками, админ-панель и страница 403 |
| ЛР №4 | [lab4-how-it-works.md](lab4-how-it-works.md) | Unit-тесты (JUnit 5 + Mockito), интеграционные тесты (Spring MockMvc + H2), E2E-тесты (Playwright TypeScript), автоинициализация PostgreSQL через `/docker-entrypoint-initdb.d/`, GitHub Actions CI |

> **Нужно максимально простое объяснение по коду?** Открой [code-walkthrough-for-beginners.md](code-walkthrough-for-beginners.md) — разбор ключевых классов, методов и аннотаций «для чайников».

## Эволюция проекта

```mermaid
flowchart LR
    L1["ЛР №1<br/>Spring Boot MVC<br/>5 слоёв + JDBC<br/>4 таблицы + CRUD"]
    L2["ЛР №2<br/>Бизнес-логика В9<br/>React + TS SPA<br/>Nginx proxy"]
    L3["ЛР №3<br/>Spring Security 6<br/>RBAC + BCrypt + CSRF<br/>Чартерные заявки"]
    L4["ЛР №4<br/>Mockito + MockMvc<br/>Playwright E2E<br/>initdb.d + CI/CD"]

    L1 --> L2 --> L3 --> L4
```

## Общая предметная область (Вариант 9)

> *Определить иерархию самолётов. Создать авиакомпанию. Посчитать общую вместимость и грузоподъёмность. Провести сортировку самолётов компании по дальности полёта. Найти самолёт в компании, соответствующий заданному диапазону параметров потребления горючего.*

Каждая лабораторная работа лежит в отдельном каталоге (`lab1/`, `lab2/`, `lab3/`, `lab4/`) и запускается самостоятельно одной командой `docker compose up --build -d` внутри своего каталога. По умолчанию все стеки используют порты:

- PostgreSQL: `5432`
- Backend REST API (в ЛР №1 — и веб-страница «Hello world»): `8080`
- Frontend SPA (Nginx, начиная с ЛР №2): `5173`

Если порты заняты на хосте, их можно переопределить переменными окружения:
`POSTGRES_PORT=25432 BACKEND_PORT=28080 FRONTEND_PORT=25173 docker compose up --build -d` (для ЛР №1 — `APP_PORT` вместо `BACKEND_PORT`).
