# ЛР №1 — Как это работает

## Назначение

Первая лабораторная работа реализует базовое серверное приложение на **Spring Boot + Spring MVC** с прямым доступом к **PostgreSQL через JDBC (`JdbcTemplate`)**. Приложение разделено на 5 классических слоёв, реализует ООП-иерархию самолётов, схему из 4 связанных таблиц, полный CRUD REST API и приветственную страницу `Hello world`.

## Архитектура (5 слоёв)

Все классы находятся в пакете `com.pores.airline` (`lab1/src/main/java/com/pores/airline/`).

```mermaid
flowchart TD
    Client["Браузер / HTTP-клиент"]
    C["Controller layer<br/>HelloController, AirlineController,<br/>ManufacturerController, AircraftModelController,<br/>AircraftController, GlobalExceptionHandler"]
    V["View layer (DTO + шаблоны)<br/>*Request, *View, ErrorView, templates/hello.html"]
    S["Service layer<br/>AirlineService, ManufacturerService,<br/>AircraftModelService, AircraftService"]
    D["DAO layer (JDBC)<br/>AirlineDao, ManufacturerDao,<br/>AircraftModelDao, AircraftDao"]
    M["Domain layer<br/>Airline, Manufacturer, AircraftModel,<br/>Aircraft → Passenger / Cargo / Regional"]
    DB[("PostgreSQL 16<br/>(в тестах — H2 в режиме PG)")]

    Client --> C
    C <--> V
    C --> S
    S --> D
    D <--> DB
    S -.-> M
    D -.-> M
```

1. **Domain (`domain/`)** — предметные сущности без привязки к HTTP и SQL:
   - `Airline` — авиакомпания;
   - `Manufacturer` — производитель;
   - `AircraftModel` — модель самолёта и её лётно-технические характеристики;
   - `AircraftType` — enum (`PASSENGER`, `CARGO`, `REGIONAL`);
   - `AircraftStatus` — enum (`ACTIVE`, `MAINTENANCE`, `RETIRED`);
   - ООП-иерархия самолётов: абстрактный базовый класс `Aircraft` и три наследника:
     - `PassengerAircraft` (спецполе `businessSeats`),
     - `CargoAircraft` (спецполе `maxPalletCount`),
     - `RegionalAircraft` (спецполе `shortRunwayCapable`).
2. **DAO (`dao/`)** — работа с БД напрямую через `JdbcTemplate` и параметризованные SQL-запросы (защита от SQL-инъекций). Маппинг строк таблицы `aircrafts` в нужный подкласс (`PassengerAircraft`, `CargoAircraft`, `RegionalAircraft`) выполняется в `AircraftDao` по полю `aircraft_type`.
3. **Service (`service/`)** — бизнес-логика, проверка существования внешних ключей, проверка доменных ограничений, транзакции (`@Transactional`). Выбрасывает `ResourceNotFoundException` (404) и `BusinessValidationException` (400/409).
4. **Controller (`controller/`)** — REST-контроллеры (`@RestController`) и `HelloController` (`@Controller`), возвращающий Thymeleaf-страницу `templates/hello.html` на `/`. Все ошибки перехватывает `GlobalExceptionHandler` (`@RestControllerAdvice`) и возвращает единый JSON `ErrorView`.
5. **View (`view/` + `resources/templates/`)** — immutable DTO-записи (`*Request` для входа с валидацией, `*View` для ответа, `ErrorView` для ошибок) и HTML-шаблон `hello.html`.

## Схема базы данных (`lab1/src/main/resources/schema.sql`)

```mermaid
erDiagram
    airlines ||--o{ aircrafts : "владеет"
    manufacturers ||--o{ aircraft_models : "выпускает"
    aircraft_models ||--o{ aircrafts : "тип борта"

    airlines {
        BIGINT id PK
        VARCHAR name UK
        VARCHAR iata_code UK
        VARCHAR country
        INT founded_year
        VARCHAR hub_airport
    }
    manufacturers {
        BIGINT id PK
        VARCHAR name UK
        VARCHAR country
        INT founded_year
    }
    aircraft_models {
        BIGINT id PK
        BIGINT manufacturer_id FK
        VARCHAR model_name UK
        VARCHAR aircraft_type
        INT passenger_capacity
        DOUBLE cargo_capacity_tons
        INT flight_range_km
        DOUBLE fuel_consumption_lph
        INT cruise_speed_kmh
    }
    aircrafts {
        BIGINT id PK
        BIGINT airline_id FK
        BIGINT model_id FK
        VARCHAR registration_number UK
        INT manufacture_year
        VARCHAR status
        INT flight_hours
        INT business_seats
        INT max_pallet_count
        BOOLEAN short_runway_capable
    }
```

Ключевые особенности схемы:
- Все внешние ключи используют `ON DELETE RESTRICT`, поэтому нельзя удалить авиакомпанию, производителя или модель, пока на них ссылаются существующие записи.
- Наследование самолётов хранится по стратегии **Single Table Inheritance** в таблице `aircrafts`: общие поля обязательны, а специфические (`business_seats`, `max_pallet_count`, `short_runway_capable`) заполняются в зависимости от `aircraft_type` связанной модели.
- На уровне БД есть `CHECK`-ограничения (годы, неотрицательная вместимость и налёт, допустимые enum-значения).
- Скрипты `schema.sql` (`CREATE TABLE IF NOT EXISTS`) и `data.sql` (`WHERE NOT EXISTS`) идемпотентны: повторный перезапуск приложения не дублирует данные.

## Как проходит HTTP-запрос (пример `POST /api/aircrafts`)

1. Клиент отправляет JSON с `airlineId`, `modelId`, `registrationNumber`, `manufactureYear`, `status`, `flightHours` и спецполем подтипа.
2. `AircraftController` принимает `AircraftRequest`, проверяет аннотации валидации (`@Valid`). При ошибке `GlobalExceptionHandler` возвращает `400 Bad Request` с `ErrorView`.
3. `AircraftService` проверяет существование авиакомпании (`AirlineDao`) и модели (`AircraftModelDao`), определяет нужный подтип по `model.aircraftType` и формирует объект `PassengerAircraft` / `CargoAircraft` / `RegionalAircraft`.
4. `AircraftDao` выполняет параметризованный `INSERT INTO aircrafts ...` через `JdbcTemplate` и получает сгенерированный `id`.
5. Контроллер преобразует доменный объект в `AircraftView` и возвращает `201 Created` (либо `200 OK` для `GET`/`PUT`).

## Основные эндпоинты

- `GET /` — страница `Hello world` со списком доступных эндпоинтов (`templates/hello.html`).
- `GET/POST /api/airlines`, `GET/PUT/DELETE /api/airlines/{id}`
- `GET/POST /api/manufacturers`, `GET/PUT/DELETE /api/manufacturers/{id}`
- `GET/POST /api/models`, `GET/PUT/DELETE /api/models/{id}`
- `GET/POST /api/aircrafts`, `GET/PUT/DELETE /api/aircrafts/{id}`

## Запуск и проверка

```bash
cd lab1
docker compose up --build -d
```

В `lab1/docker-compose.yml` поднимаются 2 контейнера:
- `pores-lab1-postgres` (`postgres:16-alpine`) с `healthcheck` через `pg_isready` и именованным томом `pores_lab1_pgdata`;
- `pores-lab1-app` (собирается по `lab1/Dockerfile`), ждёт `condition: service_healthy` у БД и получает `DB_URL`, `DB_USER`, `DB_PASSWORD` через переменные окружения.

Проверка без Docker (на H2 в режиме PostgreSQL):
```bash
cd lab1
mvn test
```

Тест `AirlineApplicationTests` поднимает контекст Spring Boot и проверяет работу слоёв с `application-test.yml`.

## Типовые вопросы на защите

1. **Почему здесь 5 слоёв, а не обращение к БД прямо из контроллера?**
   Разделение ответственности (SoC): контроллер отвечает только за HTTP и DTO, сервис — за бизнес-правила и транзакции, DAO — за SQL. При смене СУБД или формата API переписывается только один слой.
2. **Почему используется `JdbcTemplate`, а не JPA/Hibernate?**
   По требованию ЛР №1 нужен прямой доступ через JDBC с явными SQL-запросами. `JdbcTemplate` убирает шаблонный код открытия/закрытия соединений и `ResultSet`, но оставляет полный контроль над SQL.
3. **Как реализована иерархия самолётов в БД?**
   Single Table Inheritance: одна таблица `aircrafts` содержит общие колонки и nullable-колонки для подклассов (`business_seats`, `max_pallet_count`, `short_runway_capable`). При чтении `AircraftDao` создаёт нужный наследник по `aircraft_type`.
4. **Как предотвращается SQL-инъекция?**
   Все значения передаются через позиционные плейсхолдеры `?` в `JdbcTemplate` (под капотом `PreparedStatement`), а не конкатенацией строк.
5. **Что произойдёт при попытке удалить авиакомпанию, у которой есть самолёты?**
   Сработает ограничение внешнего ключа `ON DELETE RESTRICT`, и `GlobalExceptionHandler` вернёт корректный HTTP-код ошибки с описанием в `ErrorView` вместо необработанного `500`.
