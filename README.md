# PORES — Лабораторные работы №1–№4 (Вариант 9: Авиакомпания)

Репозиторий содержит четыре лабораторные работы в отдельных каталогах, выполненные по **Варианту 9 (Авиакомпания)**:

> *Определить иерархию самолетов. Создать авиакомпанию. Посчитать общую вместимость и грузоподъемность. Провести сортировку самолетов компании по дальности полета. Найти самолет в компании, соответствующий заданному диапазону параметров потребления горючего.*

---

## Структура репозитория

```text
PORES/
├── lab1/              # ЛР №1: Spring Boot + MVC (5 слоёв) + PostgreSQL (JDBC) + Hello World + CRUD для 4 таблиц
├── lab2/              # ЛР №2 (на базе ЛР №1): бизнес-логика варианта 9 + отдельный SPA (React + TypeScript)
│   ├── docker-compose.yml
│   ├── backend/       # Spring Boot REST API (domain, dao, service, controller, view)
│   └── frontend/      # Отдельный React + TypeScript + Vite SPA
├── lab3/              # ЛР №3 (на базе ЛР №2): Spring Security (сессии + CSRF), RBAC, BCrypt, валидация, чартерные заявки
│   ├── docker-compose.yml
│   ├── backend/       # Spring Boot + Spring Security + JDBC + Jakarta Validation
│   └── frontend/      # React SPA: вход/регистрация, личный кабинет, админ-панель, страница 403
└── lab4/              # ЛР №4 (на базе ЛР №3): JUnit 5 + Mockito, MockMvc, Playwright E2E, Docker Compose (initdb.d), GitHub Actions CI
    ├── docker-compose.yml
    ├── backend/       # Unit-тесты Service-слоя (Mockito) + MockMvc интеграционные тесты
    └── frontend/      # React SPA + E2E-тесты Playwright (TypeScript)
```

## Архитектура (5 обязательных слоёв)

В обеих работах бэкенд разделён на 5 уровней (`com.pores.airline`):
1. **Domain layer (`domain/`)** — POJO-сущности (`Airline`, `Manufacturer`, `AircraftModel`) и ООП-иерархия самолётов: абстрактный `Aircraft` → `PassengerAircraft`, `CargoAircraft`, `RegionalAircraft`.
2. **DAO layer (`dao/`)** — прямой доступ к PostgreSQL через JDBC-драйвер (`JdbcTemplate` + SQL-запросы).
3. **Service layer (`service/`)** — бизнес-логика, транзакции (`@Transactional`), валидация ссылок и бизнес-правил.
4. **Controller layer (`controller/`)** — обработка HTTP-запросов, валидация входных данных, глобальный обработчик ошибок (`GlobalExceptionHandler`).
5. **View layer (`view/` + `templates/` в ЛР №1, отдельный React SPA в ЛР №2)** — DTO-модели представления, страница «Hello world» (ЛР №1) и многостраничный SPA-интерфейс (ЛР №2).

## Схема базы данных (PostgreSQL, 4 таблицы)

1. `airlines` — авиакомпании (`name`, `iata_code`, `country`, `founded_year`, `hub_airport`)
2. `manufacturers` — производители самолётов (`name`, `country`, `founded_year`)
3. `aircraft_models` — модели самолётов и лётно-технические характеристики (`manufacturer_id`, `model_name`, `aircraft_type`, `passenger_capacity`, `cargo_capacity_tons`, `flight_range_km`, `fuel_consumption_lph`, `cruise_speed_kmh`)
4. `aircrafts` — конкретные борты во флоте авиакомпаний (`airline_id`, `model_id`, `registration_number`, `manufacture_year`, `status`, `flight_hours`, спецатрибуты подтипов иерархии)

---

## Быстрый запуск

### Требования
- Java 21+ (проверено на OpenJDK 25)
- Apache Maven 3.9+
- Docker & Docker Compose (для PostgreSQL 16)
- Node.js 20+ и npm (для фронтенда ЛР №2)

### Запуск ЛР №1 (`lab1/`)

Полный запуск через Docker Compose (PostgreSQL + приложение):
```bash
cd lab1
docker compose up --build -d
```

- Страница «Hello world» и список эндпоинтов: `http://localhost:8080/`
- CRUD REST API: `/api/airlines`, `/api/manufacturers`, `/api/models`, `/api/aircrafts`
- Запуск тестов (без Docker, на H2 в режиме PostgreSQL): `mvn test`
- Остановка контейнеров: `docker compose down`

### Запуск ЛР №2 (`lab2/`)

Полный запуск через Docker Compose (PostgreSQL + backend + frontend SPA):
```bash
cd lab2
docker compose up --build -d
```

- Веб-интерфейс (React SPA через Nginx): `http://localhost:5173`
- Backend REST API: `http://localhost:8080/api/...`
- Остановка контейнеров: `docker compose down`

> Локальный запуск без контейнеров приложения: поднимите только БД (`docker compose up -d postgres`), затем выполните `cd backend && mvn spring-boot:run` и в отдельном терминале `cd frontend && npm install && npm run dev`.

**Бизнес-эндпоинты ЛР №2 (Вариант 9):**
- `GET /api/airlines/{id}/fleet/summary?activeOnly=false` — общая вместимость, грузоподъёмность и разбивка по иерархии
- `GET /api/airlines/{id}/fleet/sorted-by-range?direction=desc&activeOnly=false` — сортировка флота по дальности полёта
- `GET /api/airlines/{id}/fleet/search-fuel?minFuel=1800&maxFuel=3000&type=PASSENGER` — поиск самолётов в компании по диапазону расхода горючего
- `PATCH /api/aircrafts/{id}/status` — смена статуса борта (`ACTIVE` / `MAINTENANCE` / `RETIRED`) с контролем переходов
- `POST /api/aircrafts/{id}/transfer` — перевод борта в другую авиакомпанию в одной транзакции

**Тесты и сборка ЛР №2:**
```bash
cd lab2/backend && mvn test
cd lab2/frontend && npm run build
```

### Запуск ЛР №3 (`lab3/`)

Полный запуск через Docker Compose (PostgreSQL + backend + frontend SPA):
```bash
cd lab3
docker compose up --build -d
```

- Веб-интерфейс (React SPA через Nginx): `http://localhost:5173`
- Backend REST API: `http://localhost:8080/api/...`
- Остановка контейнеров: `docker compose down`

**Демо-пользователи (создаются автоматически при первом запуске, пароли хешируются через BCrypt):**
- Администратор (`ROLE_ADMIN`, `ROLE_USER`): `admin` / `admin123` (`admin@pores.local`)
- Пользователь (`ROLE_USER`): `user` / `user123` (`user@pores.local`)

**Новые эндпоинты ЛР №3:**
- `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/logout`, `GET /api/auth/me`, `GET /api/auth/csrf`
- `GET /api/charters/my`, `POST /api/charters`, `POST /api/charters/{id}/cancel` — для авторизованных пользователей (`USER`/`ADMIN`)
- `GET /api/charters`, `PATCH /api/charters/{id}/status`, `DELETE /api/charters/{id}`, `GET /api/admin/users` — только для `ADMIN`
- `POST/PUT/PATCH/DELETE` на `/api/airlines/**`, `/api/manufacturers/**`, `/api/models/**`, `/api/aircrafts/**` — только для `ADMIN`

**Тесты и сборка ЛР №3:**
```bash
cd lab3/backend && mvn test
cd lab3/frontend && npm install && npm run build
```

### Запуск ЛР №4 (`lab4/`)

Полный запуск через Docker Compose (PostgreSQL с автоинициализацией через `/docker-entrypoint-initdb.d/` + backend + frontend SPA):
```bash
cd lab4
docker compose up --build -d
```

- Веб-интерфейс (React SPA через Nginx): `http://localhost:5173`
- Backend REST API: `http://localhost:8080/api/...`
- Остановка контейнеров: `docker compose down`

**Тестирование ЛР №4:**
```bash
# Unit-тесты (JUnit 5 + Mockito) и интеграционные тесты (Spring MockMvc)
cd lab4/backend && mvn clean test

# Сборка фронтенда и E2E-тесты (Playwright, при запущенном стеке)
cd lab4/frontend
npm ci && npm run build
npx playwright install chromium
npm run test:e2e
```

**CI/CD (GitHub Actions):**
- Конвейер описан в [`.github/workflows/ci.yml`](.github/workflows/ci.yml) и автоматически запускает сборку и тесты `lab4` при каждом `push` в `main`/`master` и в `pull_request`.

## Документация для защиты (`docs/`)

Подробное описание работы каждой лабораторной (архитектура, схема БД, потоки запросов, тесты, запуск и типовые вопросы на защите):
- [Общий обзор (`docs/README.md`)](docs/README.md)
- [ЛР №1 — как это работает](docs/lab1-how-it-works.md)
- [ЛР №2 — как это работает](docs/lab2-how-it-works.md)
- [ЛР №3 — как это работает](docs/lab3-how-it-works.md)
- [ЛР №4 — как это работает](docs/lab4-how-it-works.md)
