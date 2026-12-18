# ЛР №2 — Как это работает

## Назначение

Вторая лабораторная работа расширяет ЛР №1 двумя ключевыми частями:
1. **Бизнес-логика Варианта 9** на бэкенде (`AirlineFleetService` + `AirlineFleetController`).
2. **Отдельный фронтенд-SPA** на **React + TypeScript + Vite**, который общается с бэкендом по REST API и в Docker-сборке отдаётся через **Nginx** (с reverse-proxy `/api/` → `backend:8080`).

Структура папок:
- `lab2/backend/` — Spring Boot REST API (та же 5-слойная архитектура + новый сервис/контроллер/DTO);
- `lab2/frontend/` — самостоятельный SPA-проект;
- `lab2/docker-compose.yml` — оркестрация `postgres`, `backend`, `frontend`.

## Архитектура взаимодействия

```mermaid
flowchart LR
    Browser["Браузер<br/>http://localhost:5173"]
    Nginx["Nginx (контейнер frontend)<br/>статика dist/ + proxy /api/"]
    Backend["Spring Boot (контейнер backend)<br/>port 8080"]
    DB[("PostgreSQL 16<br/>port 5432")]

    Browser -->|"GET / (SPA HTML/JS/CSS)"| Nginx
    Browser -->|"GET/POST/PATCH/DELETE /api/..."| Nginx
    Nginx -->|"proxy_pass http://backend:8080/api/"| Backend
    Backend -->|"JDBC (JdbcTemplate)"| DB
```

Почему используется Nginx reverse-proxy:
- Для браузера и SPA, и REST API находятся на одном origin (`http://localhost:5173`), поэтому нет проблем с CORS в продакшн/Docker-режиме.
- Для SPA-маршрутов React Router настроено правило `try_files $uri $uri/ /index.html;`, чтобы при прямом переходе или F5 на `/airlines` или `/aircrafts` сервер отдавал `index.html`, а роутинг выполнял клиент.

## Бизнес-логика Варианта 9 (Backend)

Реализована в `lab2/backend/src/main/java/com/pores/airline/service/AirlineFleetService.java` и вынесена в `AirlineFleetController.java` (`/api/...`).

| Эндпоинт | Что делает |
| --- | --- |
| `GET /api/airlines/{id}/fleet/summary?activeOnly=false` | Считает общую пассажировместимость, общую грузоподъёмность, количество бортов, среднюю дальность и расход, а также разбивку по типам иерархии (`PASSENGER`, `CARGO`, `REGIONAL`). При `activeOnly=true` учитываются только борты со статусом `ACTIVE`. |
| `GET /api/airlines/{id}/fleet/sorted-by-range?direction=desc&activeOnly=false` | Возвращает флот авиакомпании, отсортированный по дальности полёта (`flight_range_km`) по возрастанию (`asc`) или убыванию (`desc`). |
| `GET /api/airlines/{id}/fleet/search-fuel?minFuel=1800&maxFuel=3000&type=PASSENGER` | Ищет самолёты авиакомпании с расходом горючего в заданном диапазоне `[minFuel, maxFuel]` и (опционально) заданного типа `AircraftType`. Проверяет, что `minFuel <= maxFuel` и значения неотрицательны. |
| `PATCH /api/aircrafts/{id}/status` | Меняет статус борта (`ACTIVE` / `MAINTENANCE` / `RETIRED`) с контролем допустимых переходов (например, списанный борт `RETIRED` нельзя вернуть в `ACTIVE`). |
| `POST /api/aircrafts/{id}/transfer` | Переводит конкретный борт в другую авиакомпанию в одной транзакции (`@Transactional`): проверяет существование борта и целевой авиакомпании, а также запрет перевода в ту же самую компанию. |

Все новые операции возвращают либо типизированные View DTO (`FleetSummaryView`, `AircraftTypeBreakdownView`, `AircraftView`), либо унифицированный `ErrorView` при нарушении бизнес-правил.

## Устройство фронтенда (`lab2/frontend/`)

- **Стек:** React, TypeScript, Vite, React Router.
- **API-клиент:** `src/api/client.ts` — единая точка вызова `fetch('/api/...')`, преобразование ошибок сервера в понятные исключения для UI.
- **Типы:** `src/types.ts` — TypeScript-интерфейсы, повторяющие структуру View DTO бэкенда.
- **Страницы (`src/pages/`):**
  - `FleetDashboardPage.tsx` — главная страница: выбор авиакомпании, KPI-карточки (общая вместимость, грузоподъёмность, число бортов, средняя дальность/расход), переключатель «только ACTIVE», таблица с сортировкой по дальности, форма поиска по диапазону расхода топлива;
  - `AirlinesPage.tsx` — CRUD авиакомпаний;
  - `AircraftsPage.tsx` — CRUD бортов (динамически показывает спецполя в зависимости от типа модели), смена статуса и перевод борта в другую авиакомпанию;
  - `ModelsPage.tsx` — CRUD моделей самолётов;
  - `ManufacturersPage.tsx` — CRUD производителей.

## Запуск и проверка

Одной командой через Docker Compose:
```bash
cd lab2
docker compose up --build -d
```

- Фронтенд (Nginx + React SPA): `http://localhost:5173`
- Бэкенд напрямую: `http://localhost:8080/api/airlines`
- Остановка: `docker compose down`

Локально (если нужно отлаживать код с hot-reload):
```bash
cd lab2
docker compose up -d postgres
cd backend && mvn spring-boot:run
# в другом терминале:
cd lab2/frontend && npm install && npm run dev
```

Тесты и сборка:
```bash
cd lab2/backend && mvn test
cd lab2/frontend && npm run build
```

## Типовые вопросы на защите

1. **Зачем выносить бизнес-операции в отдельный `AirlineFleetService`?**
   Чтобы не смешивать простой CRUD над одной таблицей (`AircraftService`, `AirlineService`) с агрегациями и многошаговыми операциями над флотом (сводка, фильтрация, перевод борта).
2. **Почему у `transfer` стоит `@Transactional`?**
   Чтобы вся проверка и обновление выполнялись атомарно: при любой ошибке транзакция откатывается и состояние БД остаётся согласованным.
3. **Зачем нужен `nginx.conf` в контейнере фронтенда?**
   Он делает две вещи: отдаёт собранную статику из `dist/` (с fallback на `/index.html` для клиентских маршрутов React Router) и проксирует запросы `/api/` на контейнер `backend:8080` по внутренней сети Docker.
4. **Как фронтенд узнаёт о бизнес-ошибках (например, `minFuel > maxFuel`)?**
   Бэкенд возвращает `400 Bad Request` с JSON `ErrorView`, а `api/client.ts` парсит сообщение об ошибке и передаёт его компоненту страницы для отображения пользователю.
5. **Можно ли посчитать сводку только по действующим самолётам?**
   Да, эндпоинт `/api/airlines/{id}/fleet/summary` принимает параметр `activeOnly=true`, и тогда борты в `MAINTENANCE` и `RETIRED` исключаются из расчёта.
