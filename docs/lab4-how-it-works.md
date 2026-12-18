# ЛР №4 — Как это работает

## Назначение

Четвёртая лабораторная работа построена на базе ЛР №3 и доводит проект до инженерной готовности:
1. **Автоматическое тестирование на трёх уровнях**:
   - **Unit-тесты** сервисного слоя (**JUnit 5 + Mockito**, без запуска Spring-контекста и БД);
   - **Интеграционные тесты** REST API и безопасности (**Spring MockMvc + H2** в режиме PostgreSQL);
   - **E2E-тесты** полного пользовательского сценария в браузере (**Playwright + TypeScript**).
2. **Контейнеризация с автоинициализацией БД**: `docker-compose.yml` монтирует `schema.sql` и `data.sql` в `/docker-entrypoint-initdb.d/` контейнера PostgreSQL, а `backend` и `frontend` собираются multi-stage Dockerfile.
3. **CI/CD в GitHub Actions** (`.github/workflows/ci.yml`): автоматический прогон сборки и тестов на каждый `push` / `pull_request` в `main`/`master`.

В интерфейсе фронтенда (заголовок вкладки `index.html` и шапка приложения `App.tsx`) отображается **ЛР №4**.

## Пирамида тестирования

```mermaid
flowchart TB
    E2E["E2E-тесты (Playwright, TypeScript)<br/>lab4/frontend/e2e/auth-charter.spec.ts<br/>1 сквозной сценарий в реальном Chromium"]
    INT["Интеграционные тесты (Spring MockMvc + H2)<br/>AirlineFleetBusinessTests<br/>Lab3SecurityAndValidationTests<br/>AdminAndCharterIntegrationTests"]
    UNIT["Unit-тесты (JUnit 5 + Mockito)<br/>AirlineFleetServiceUnitTest<br/>AuthServiceUnitTest<br/>CharterRequestServiceUnitTest"]

    UNIT --> INT --> E2E
```

### 1. Unit-тесты (`lab4/backend/src/test/java/com/pores/airline/service/`)

Работают максимально быстро, потому что зависимости (`DAO`, `PasswordEncoder`, `AuthenticationManager` и т.д.) заменены моками Mockito (`@ExtendWith(MockitoExtension.class)`):
- `AirlineFleetServiceUnitTest` — проверяет бизнес-логику Варианта 9: расчёт общей вместимости и грузоподъёмности (включая `activeOnly`), сортировку по дальности (`asc`/`desc`), поиск по диапазону расхода топлива и валидацию границ, переходы статусов борта и перевод между авиакомпаниями.
- `AuthServiceUnitTest` — проверяет регистрацию (уникальность username/email, хеширование пароля, назначение `ROLE_USER`) и сценарии входа.
- `CharterRequestServiceUnitTest` — проверяет создание чартерной заявки (запрет неактивного борта, проверка вместимости/грузоподъёмности), отмену своей заявки и запрет отмены чужой.

### 2. Интеграционные тесты (`lab4/backend/src/test/java/com/pores/airline/`)

Поднимают полный контекст Spring Boot с тестовой БД **H2 в режиме PostgreSQL** (`application-test.yml`) и выполняют HTTP-запросы через `MockMvc`:
- `AirlineFleetBusinessTests` — проверяет сквозную работу бизнес-эндпоинтов Варианта 9 и HTTP-ответы.
- `Lab3SecurityAndValidationTests` — проверяет аутентификацию, CSRF, 401/403, регистрацию и валидацию полей.
- `AdminAndCharterIntegrationTests` — проверяет полный цикл работы с чартерными заявками, модерацию администратором (`PATCH /api/charters/{id}/status`), удаление и доступ к `/api/admin/users`.

Запуск всех backend-тестов (22 теста):
```bash
cd lab4/backend && mvn -B clean test
```

### 3. E2E-тесты (`lab4/frontend/e2e/auth-charter.spec.ts`)

Настроены в `lab4/frontend/playwright.config.ts` (Chromium, `baseURL` по умолчанию `http://localhost:5173`, переопределяется переменной `E2E_BASE_URL`, при падении сохраняется скриншот, на ретрае — trace).

Сценарий `full user flow: home -> login -> charter request -> logout`:
1. Открывает главную страницу `/` и убеждается, что видны заголовок и ссылка «Войти», а «Админ-панель» скрыта.
2. Переходит на `/login` и входит под демо-пользователем `user` / `user123`.
3. Проверяет обновление шапки: отображается `Иван Петров`, кнопка `Выйти (user)`, а «Админ-панель» по-прежнему отсутствует.
4. Переходит в «Личный кабинет» (`/charters`), создаёт заявку `MSQ → DXB` на будущую дату и проверяет, что она появилась в таблице со статусом «Ожидает».
5. Убирает за собой тестовые данные: нажимает «Отменить» и проверяет сообщение «Заявка отменена».
6. Нажимает «Выйти (user)» и убеждается, что интерфейс вернулся в анонимное состояние.

Запуск E2E-тестов (при запущенном стеке `docker compose up -d`):
```bash
cd lab4/frontend
npm ci
npx playwright install chromium
npm run test:e2e
```

## Контейнеризация (`lab4/docker-compose.yml`)

В стеке 3 сервиса:
- `pores-lab4-postgres` (`postgres:16-alpine`):
  - именованный том `pores_lab4_pgdata`;
  - **автоинициализация БД**: монтирование SQL-файлов в режиме read-only (`:ro`):
    - `./backend/src/main/resources/schema.sql` → `/docker-entrypoint-initdb.d/01-schema.sql:ro`
    - `./backend/src/main/resources/data.sql` → `/docker-entrypoint-initdb.d/02-data.sql:ro`
  - `healthcheck` через `pg_isready`.
- `pores-lab4-backend`:
  - собирается по `lab4/backend/Dockerfile`, ждёт `condition: service_healthy` от `postgres`.
- `pores-lab4-frontend`:
  - собирается по `lab4/frontend/Dockerfile` (Node-сборка → Nginx), проксирует `/api/` на `backend:8080`.

Порядок имён `01-schema.sql`, `02-data.sql` критичен: официальный образ PostgreSQL выполняет скрипты из `/docker-entrypoint-initdb.d/` в алфавитном порядке при **первом** создании пустого тома данных.

## CI/CD (`.github/workflows/ci.yml`)

Workflow запускается на `push` и `pull_request` в ветки `main` и `master` и состоит из двух независимых джобов:
1. **`backend-test`** (Ubuntu, JDK 21 Temurin, кэш Maven):
   - выполняется в `lab4/backend`;
   - запускает `mvn -B clean test` (unit + MockMvc интеграционные тесты).
2. **`frontend-build`** (Ubuntu, Node.js 20, кэш npm):
   - выполняется в `lab4/frontend`;
   - запускает `npm ci` и `npm run build` (проверка TypeScript + продакшн-сборка Vite).

## Запуск и проверка

```bash
# Полный стек
cd lab4
docker compose up --build -d

# Backend: unit + integration тесты
cd lab4/backend && mvn -B clean test

# Frontend: сборка и E2E
cd lab4/frontend && npm ci && npm run build
```

Остановка контейнеров: `docker compose down` (добавьте `-v`, если нужно пересоздать том PostgreSQL и заново прогнать скрипты из `/docker-entrypoint-initdb.d/`).

## Типовые вопросы на защите

1. **Зачем разделять тесты на unit, integration и E2E?**
   Это пирамида тестирования: unit-тесты (Mockito) самые быстрые и точно локализуют ошибку в бизнес-логике; интеграционные (MockMvc) проверяют реальную стыковку Spring MVC, Security, JSON-сериализации и SQL; E2E (Playwright) проверяют глазами пользователя, что фронтенд, Nginx, бэкенд и БД работают вместе.
2. **Почему в unit-тестах используется Mockito, а не реальная БД?**
   Чтобы изолировать тестируемый сервис от инфраструктуры. Тест не зависит от Docker/PostgreSQL, выполняется за миллисекунды и позволяет легко смоделировать редкие ошибки и граничные случаи.
3. **Когда выполняются скрипты из `/docker-entrypoint-initdb.d/`?**
   Только при первом запуске контейнера с пустым каталогом данных (`/var/lib/postgresql/data`). Если том уже существует, PostgreSQL не перезапускает init-скрипты (чтобы не затереть данные).
4. **Почему скрипты названы `01-schema.sql` и `02-data.sql`?**
   Образ PostgreSQL выполняет их в лексикографическом порядке. Сначала должны создаться таблицы (`01`), и только потом — начальные данные (`02`).
5. **Что делает `npm ci` в CI вместо `npm install`?**
   `npm ci` ставит точные версии пакетов строго по `package-lock.json` и падает, если lock-файл расходится с `package.json`, что гарантирует воспроизводимость сборки.
6. **Зачем в E2E-тесте шаг отмены только что созданной заявки?**
   Чтобы тест был идемпотентным и не засорял базу лишними строками при повторных запусках.
