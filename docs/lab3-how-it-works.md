# ЛР №3 — Как это работает

## Назначение

Третья лабораторная работа построена на базе ЛР №2 и добавляет полноценную подсистему безопасности и пользовательский сценарий:
1. **Аутентификация** через **Spring Security 6** на серверных HTTP-сессиях (`JSESSIONID`) с хешированием паролей через **BCrypt**.
2. **Защита от CSRF** для SPA (`CookieCsrfTokenRepository` + `X-XSRF-TOKEN`).
3. **Ролевая модель доступа (RBAC)**: анонимный гость, `ROLE_USER` (личный кабинет и чартерные заявки), `ROLE_ADMIN` (полный CRUD, модерация заявок, список пользователей).
4. **Расширенная валидация** с возвратом ошибок по конкретным полям (`ErrorView.fieldErrors`).
5. **Новая сущность** — чартерные заявки (`charter_requests`), чтобы у обычного пользователя был собственный бизнес-сценарий.

## Расширение схемы БД (`lab3/backend/src/main/resources/schema.sql`)

К 4 таблицам из ЛР №1–№2 добавлены ещё 4:

- `roles` (`id`, `name`) — роли `ROLE_USER`, `ROLE_ADMIN` (заполняются в `data.sql`);
- `users` (`id`, `username`, `email`, `full_name`, `password_hash`, `enabled`, `created_at`) — учётные записи, пароль хранится только в виде BCrypt-хеша;
- `user_roles` (`user_id`, `role_id`) — связь многие-ко-многим между пользователями и ролями (`ON DELETE CASCADE` на пользователя, `ON DELETE RESTRICT` на роль);
- `charter_requests` (`id`, `user_id`, `aircraft_id`, `departure_date`, `passenger_count`, `cargo_tons`, `route_from`, `route_to`, `notes`, `status`, `created_at`) — заявки на чартер со статусами `PENDING`, `APPROVED`, `REJECTED`, `CANCELLED`.

При первом старте `SecurityDataInitializer` автоматически создаёт (если их ещё нет) двух демо-пользователей и 2 демо-заявки:
- **Администратор:** `admin` / `admin123` (`ROLE_ADMIN`, `ROLE_USER`)
- **Пользователь:** `user` / `user123` (`ROLE_USER`)

## Архитектура безопасности (`SecurityConfig.java`)

```mermaid
sequenceDiagram
    participant U as Браузер (React SPA)
    participant N as Nginx (/api/)
    participant S as Spring Security FilterChain
    participant A as AuthController / API
    participant DB as PostgreSQL

    U->>N: GET /api/auth/csrf (или любой GET)
    N->>S: запрос
    S-->>U: Set-Cookie: XSRF-TOKEN=<raw_token>

    U->>N: POST /api/auth/login + X-XSRF-TOKEN: <raw_token>
    N->>S: проверка CSRF-токена
    S->>A: AuthService.login()
    A->>DB: проверка username/email + BCrypt hash
    A-->>U: Set-Cookie: JSESSIONID=... (HttpOnly) + UserView

    U->>N: POST /api/charters + Cookie JSESSIONID + X-XSRF-TOKEN
    N->>S: проверка сессии + CSRF + роли
    S->>A: CharterRequestController.create()
    A->>DB: INSERT INTO charter_requests
    A-->>U: 201 Created (CharterRequestView)
```

Ключевые решения в `lab3/backend/src/main/java/com/pores/airline/security/SecurityConfig.java`:
- **Сессии:** `SessionCreationPolicy.IF_REQUIRED` и `HttpSessionSecurityContextRepository` — сервер хранит `SecurityContext` в HTTP-сессии, браузер получает cookie `JSESSIONID` (`HttpOnly`, недоступен из JS).
- **Пароли:** `BCryptPasswordEncoder` — каждый пароль получает случайную соль, в БД никогда не хранится открытый текст.
- **SPA CSRF:**
  - `CookieCsrfTokenRepository.withHttpOnlyFalse()` записывает cookie `XSRF-TOKEN` (с `path=/`), чтобы фронтенд мог прочитать её из `document.cookie`.
  - `CsrfCookieFilter` принудительно резолвит deferred CSRF-токен уже на `GET`-запросах, чтобы cookie сразу попала в браузер.
  - `SpaCsrfTokenRequestHandler` поддерживает стандартную схему Spring Security 6: сравнивает заголовок `X-XSRF-TOKEN` (raw-значение из cookie) через `plain`-обработчик и корректно обрабатывает отсутствие заголовка через `xor`.
- **Единый JSON при ошибках доступа:**
  - Неавторизованный доступ → `401 Unauthorized` (`ErrorView`);
  - Недостаточно прав → `403 Forbidden` (`ErrorView`).

## Матрица доступа (RBAC)

| Группа эндпоинтов | Аноним | `ROLE_USER` | `ROLE_ADMIN` |
| --- | :---: | :---: | :---: |
| `/`, `/hello`, `/api/auth/**` | ✅ | ✅ | ✅ |
| `GET` `/api/airlines`, `/api/manufacturers`, `/api/models`, `/api/aircrafts`, `/api/airlines/*/fleet/**` | ✅ | ✅ | ✅ |
| `GET /api/charters/my`, `POST /api/charters`, `POST /api/charters/*/cancel`, `GET /api/charters/{id}` | ❌ 401 | ✅ (свои) | ✅ |
| `GET /api/charters`, `PATCH /api/charters/*/status`, `DELETE /api/charters/{id}` | ❌ 401 | ❌ 403 | ✅ |
| `/api/admin/**` (`GET /api/admin/users`) | ❌ 401 | ❌ 403 | ✅ |
| `POST/PUT/PATCH/DELETE` на `/api/airlines/**`, `/api/manufacturers/**`, `/api/models/**`, `/api/aircrafts/**` | ❌ 401 | ❌ 403 | ✅ |

## Валидация и обработка ошибок

- Входных DTO проверяются аннотациями Jakarta Validation (`@Valid`, `@NotBlank`, `@Email`, `@Size`, `@Min`, `@Future` и т.д.).
- Для межполевых и бизнес-проверок (например, совпадение паролей, уникальность username/email, вместимость выбранного борта, статус борта `ACTIVE`) используется `FieldValidationException`.
- `GlobalExceptionHandler` формирует `ErrorView` с полем `fieldErrors` (список пар «поле — сообщение»), а фронтенд подсвечивает конкретные поля формы.

## Фронтенд ЛР №3 (`lab3/frontend/`)

- `src/api/client.ts` — все запросы идут с `credentials: 'include'`; для изменяющих методов (`POST`, `PUT`, `PATCH`, `DELETE`) автоматически читается cookie `XSRF-TOKEN` и добавляется заголовок `X-XSRF-TOKEN`.
- `src/auth/AuthContext.tsx` — хранит текущего пользователя (`GET /api/auth/me`), флаги `isAdmin`, функции `login`, `register`, `logout`.
- `src/auth/ProtectedRoute.tsx` — защищает маршруты: анонима отправляет на `/login`, пользователя без роли `ADMIN` на админских страницах — на `/403`.
- Новые страницы:
  - `LoginPage.tsx` — вход по логину или email;
  - `RegisterPage.tsx` — регистрация нового пользователя (автоматически получает `ROLE_USER`);
  - `CharterCabinetPage.tsx` — личный кабинет: создание заявки на чартер (только на `ACTIVE`-борты), просмотр истории своих заявок, отмена;
  - `AdminPanelPage.tsx` — управление всеми заявками (одобрение/отклонение/удаление) и просмотр списка пользователей;
  - `ForbiddenPage.tsx` — страница `403 Forbidden`.
- На `FleetDashboardPage.tsx` управляющие кнопки администратора скрыты от обычных пользователей и гостей.

## Запуск и проверка

```bash
cd lab3
docker compose up --build -d
```

Тесты и сборка:
```bash
cd lab3/backend && mvn test
cd lab3/frontend && npm ci && npm run build
```

## Типовые вопросы на защите

1. **Почему в `SecurityConfig` для `XSRF-TOKEN` стоит `withHttpOnlyFalse()`, а для `JSESSIONID` — `HttpOnly`?**
   `JSESSIONID` — это секретный идентификатор сессии, к нему нельзя давать доступ из JS (защита от кражи при XSS). `XSRF-TOKEN` браузер не подставляет сам в заголовок — фронтенд обязан прочитать его из cookie и явно отправить в `X-XSRF-TOKEN`.
2. **Что мешает злоумышленнику на другом сайте отправить CSRF-запрос?**
   Из-за политики Same-Origin злоумышленник не может прочитать cookie `XSRF-TOKEN` нашего домена, поэтому не сможет добавить совпадающий заголовок `X-XSRF-TOKEN` к запросу, и Spring Security отклонит запрос.
3. **Зачем нужен `SpaCsrfTokenRequestHandler`?**
   В Spring Security 6 по умолчанию токен в заголовке ожидается в XOR-маскированном виде (как в скрытом поле Thymeleaf). В SPA токен читается напрямую из cookie (raw-значение), поэтому обработчик определяет, пришёл ли токен в заголовке, и валидирует его корректно.
4. **Чем отличаются `401` и `403`?**
   `401 Unauthorized` — пользователь не аутентифицирован (нет валидной сессии). `403 Forbidden` — пользователь вошёл, но его ролей недостаточно для операции (например, `ROLE_USER` обращается к `/api/admin/users`).
5. **Как защищены пароли в БД?**
   `BCryptPasswordEncoder` генерирует уникальную соль на каждый пароль и хранит только хеш (`password_hash`). Даже при утечке таблицы `users` исходные пароли не восстанавливаются напрямую.
6. **Почему проверки прав есть и на фронтенде, и на бэкенде?**
   На фронтенде (`ProtectedRoute`, скрытие кнопок) это улучшение UX. Реальная безопасность обеспечивается только на бэкенде в `SecurityFilterChain`, потому что клиентские проверки можно обойти через `curl` или DevTools.
