# Разбор кода ЛР №1–№4 «для чайников»

Этот файл объясняет **человеческим языком**, как реально устроен код в репозитории — с отсылками к конкретным файлам, методам и аннотациям. Удобно прочитать перед защитой, если преподаватель откроет любой класс и спросит: *«А что здесь происходит? Зачем эта строчка?»*

---

## 0. Главная идея всего проекта (аналогия с рестораном)

Любой бэкенд на Spring Boot устроен как ресторан из 5 слоёв:

1. **Controller (`controller/`) — официант.** Стоит у входа, принимает HTTP-запрос от браузера, проверяет, что заказ не пустой (`@Valid`), отдаёт его повару (сервису) и приносит клиенту JSON-ответ. Сам ничего не считает и в базу не лезет.
2. **Service (`service/`) — повар (мозг).** Знает все правила бизнеса: *«нельзя отправить списанный самолёт»*, *«нельзя перевести борт в ту же компанию»*, *«нельзя посадить 500 человек в самолёт на 180 мест»*.
3. **DAO (`dao/`) — кладовщик.** Единственный, кто ходит на склад (в PostgreSQL) и пишет SQL-запросы. Не знает про HTTP и почти не думает про бизнес-правила.
4. **Domain (`domain/`) — продукты (модели данных).** Обычные Java-классы: `Airline`, `Aircraft`, `PassengerAircraft`, `CargoAircraft`, `RegionalAircraft`, `CharterRequest`.
5. **View (`view/`) — меню и чек (DTO).** Специальные маленькие классы для входа (`*Request`) и выхода (`*View`), чтобы не отдавать наружу лишнее (например, хеш пароля).

> **Золотая фраза для защиты:**  
> *«Все зависимости идут сверху вниз: Controller → Service → DAO → PostgreSQL. Это сделано, чтобы при изменении интерфейса или базы не переписывать весь проект».*

### Шпаргалка по Spring-аннотациям в нашем коде

- `@RestController` — «это официант, который возвращает данные (JSON), а не HTML-страницу».
- `@RequestMapping("/api/...")` — общий адрес (префикс), на который отвечает контроллер.
- `@GetMapping` / `@PostMapping` / `@PutMapping` / `@PatchMapping` / `@DeleteMapping` — какой тип HTTP-запроса ловит метод (`GET` — прочитать, `POST` — создать, `PUT` — обновить целиком, `PATCH` — поменять одно поле, `DELETE` — удалить).
- `@Service` — «это класс с бизнес-логикой, Spring сам создаст один его экземпляр и передаст куда нужно».
- `@Repository` — «это DAO-класс для работы с БД».
- `@Transactional` — «всё внутри метода выполняется как одно целое: если на середине произошла ошибка, все изменения в БД автоматически откатываются».
- `@Valid` — «перед входом в метод проверь поля объекта по правилам (`@NotBlank`, `@Min`, `@Email` и т.д.)».

---

## 1. ЛР №1: Как работают база, JDBC и наследование самолётов

### Как Java превращает строку из таблицы в нужный тип самолёта

Открой `lab1/src/main/java/com/pores/airline/dao/AircraftDao.java`.

В БД все самолёты лежат **в одной таблице `aircrafts`**. У пассажирского заполнено `business_seats`, у грузового — `max_pallet_count`, у регионального — `short_runway_capable`. Остальные спецполя — `NULL`.

Когда мы делаем `SELECT`, работает **`ROW_MAPPER`** (строки 49–87):
1. `BASE_SELECT` склеивает 4 таблицы через `JOIN` (`aircrafts` + `airlines` + `aircraft_models` + `manufacturers`), чтобы сразу получить и название компании, и имя модели, и характеристики.
2. `ROW_MAPPER` читает колонку `aircraft_type` (`PASSENGER`, `CARGO` или `REGIONAL`).
3. Через `switch (type)` он создаёт **конкретный подкласс**:
   - если `PASSENGER` → `new PassengerAircraft()` и ставит `businessSeats`;
   - если `CARGO` → `new CargoAircraft()` и ставит `maxPalletCount`;
   - если `REGIONAL` → `new RegionalAircraft()` и ставит `shortRunwayCapable`.
4. Дальше заполняет **общие поля** (`id`, `airlineId`, `registrationNumber`, `status`, `flightHours`, дальность, расход и т.д.) и возвращает объект.

> **Если спросят:** *«Зачем `rs.getObject("business_seats")` вместо `rs.getInt(...)`?»*  
> **Ответ:** `getInt` превращает `NULL` из базы в `0`, и мы потеряли бы разницу между «поля нет» и «0 мест». `getObject` честно возвращает `null`.

### Как работает `create(...)` и откуда берётся `id`

В `AircraftDao.create(...)` (строки 109–157):
- SQL пишется со знаками `?` вместо значений — это **`PreparedStatement`**. База сначала компилирует шаблон запроса, а потом подставляет данные как значения, поэтому **SQL-инъекция невозможна**.
- Если поле равно `null` (например, у грузового самолёта нет `businessSeats`), мы явно вызываем `ps.setNull(7, Types.INTEGER)`.
- Чтобы узнать, какой `id` сгенерировал PostgreSQL, используется **`KeyHolder` (`GeneratedKeyHolder`)**: после `INSERT` мы забираем `keyHolder.getKey()` и возвращаем свежую запись через `findById(...)`.

### Что делает `GlobalExceptionHandler`

Если сервис кинул `ResourceNotFoundException`, контроллер не падает с «белым экраном». `GlobalExceptionHandler` перехватывает ошибку и превращает её в аккуратный JSON `ErrorView` со статусом `404`.

---

## 2. ЛР №2: Как работает бизнес-логика и фронтенд

### Построчный разбор `AirlineFleetService.java`

Файл: `lab2/backend/src/main/java/com/pores/airline/service/AirlineFleetService.java`.

1. **`getFleetSummary(airlineId, activeOnly)`** — считает сводку по флоту:
   - `requireAirline(airlineId)` — проверяет, что такая авиакомпания вообще существует (иначе `404`).
   - `aircraftDao.findByAirlineId(airlineId, false)` — достаёт все самолёты компании.
   - Если `activeOnly == true`, оставляет только самолёты со статусом `ACTIVE` через Java Stream `.filter(...)`.
   - Считает:
     - `totalPassengerCapacity` — сумма вместимости (`.mapToInt(...).sum()`);
     - `totalCargoCapacity` — сумма грузоподъёмности, округлённая до 2 знаков (`round2`);
     - `avgRange` и `avgFuel` — среднее через `.average().orElse(0.0)` (`.orElse(0.0)` нужен, если у компании 0 самолётов);
     - `breakdown` — проходится по всем значениям enum `AircraftType` (`PASSENGER`, `CARGO`, `REGIONAL`) и для каждого считает количество, пассажиров и груз.
   - Упаковывает всё в `FleetSummaryView` и отдаёт контроллеру.

2. **`getFleetSortedByRange(airlineId, direction, activeOnly)`**:
   - Проверяет компанию.
   - `boolean ascending = !"desc".equalsIgnoreCase(direction);` — если передали `desc`, сортируем по убыванию, иначе по возрастанию.
   - Саму сортировку делает **база данных** в SQL (`ORDER BY m.flight_range_km ASC/DESC`).

3. **`findByFuelConsumptionRange(airlineId, minFuel, maxFuel, type)`**:
   - Проверяет «защиту от дурака»:
     - если `minFuel < 0` или `maxFuel < 0` → `BusinessValidationException` (400);
     - если `minFuel > maxFuel` → `BusinessValidationException` (400).
   - Вызывает `aircraftDao.findByAirlineIdAndFuelRange(...)` с условием `BETWEEN` (и опциональным фильтром по `aircraft_type`).

4. **`changeStatus(aircraftId, newStatus)`** (`@Transactional`):
   - Ищет борт (иначе `404`).
   - Бизнес-правило: **списанный (`RETIRED`) самолёт нельзя напрямую сделать `ACTIVE`**, сначала нужно отправить на техобслуживание (`MAINTENANCE`).
   - Обновляет статус и возвращает обновлённый борт.

5. **`transferToAirline(aircraftId, targetAirlineId)`** (`@Transactional`):
   - Проверяет, что существуют и борт, и целевая компания.
   - Запрещает перевод `RETIRED`-борта и перевод в ту же самую компанию, где борт уже числится.
   - Делает `UPDATE aircrafts SET airline_id = ? WHERE id = ?`.

### Как фронтенд (React) общается с бэкендом

```text
Браузер (localhost:5173)
  → делает fetch('/api/airlines/1/fleet/summary')
  → попадает в Nginx (контейнер frontend)
  → Nginx видит /api/ и пересылает запрос на http://backend:8080/api/...
  → Spring Boot отвечает JSON
  → React рисует карточки KPI и таблицу
```

- Зачем Nginx в контейнере `frontend`?
  1. Отдаёт собранные HTML/JS/CSS-файлы из папки `dist/`.
  2. Правило `try_files $uri $uri/ /index.html;` — чтобы при обновлении страницы (F5) на `/airlines` браузер не получал 404.
  3. Проксирует `/api/` на бэкенд, чтобы для браузера всё было на одном адресе (один origin).

---

## 3. ЛР №3: Как работают логин, сессии, CSRF, роли и заявки

Представь ночной клуб:
- **Аутентификация** — охранник проверяет паспорт (логин + пароль) и выдаёт **браслет на руку** (`JSESSIONID`).
- **Авторизация (RBAC)** — внутри проверяют цвет браслета: `USER` может в свой кабинет, а `ADMIN` — ещё и в служебные комнаты.
- **CSRF-токен (`XSRF-TOKEN`)** — контрольное слово на каждом бланке, чтобы чужой сайт не мог тайком отправить запрос от твоего имени.

### Как работает `SecurityConfig.java`

Файл: `lab3/backend/src/main/java/com/pores/airline/security/SecurityConfig.java`.

- `BCryptPasswordEncoder` — шифрует пароли необратимым хешем с солью. Даже если украсть БД, пароль `admin123` там не лежит — там строка вида `$2a$10$...`.
- `HttpSessionSecurityContextRepository` — хранит «кто сейчас вошёл» в серверной HTTP-сессии.
- `CookieCsrfTokenRepository.withHttpOnlyFalse()` — кладёт `XSRF-TOKEN` в обычную cookie, чтобы JavaScript на фронтенде мог её прочитать.
  - **`JSESSIONID`** при этом **`HttpOnly`** — JS его читать **не может**, чтобы при XSS-атаке сессию не украли.
- `CsrfCookieFilter` — заставляет Spring выдать cookie `XSRF-TOKEN` уже на первом `GET`-запросе.
- `SpaCsrfTokenRequestHandler` — учит Spring Security 6 принимать «сырое» значение из cookie, отправленное фронтендом в заголовке `X-XSRF-TOKEN`.
- `.authorizeHttpRequests(...)` — **список правил доступа сверху вниз**:
  1. `/api/auth/**` и `GET`-каталог открыты всем (`permitAll`).
  2. `/api/charters/my`, `POST /api/charters`, `POST /api/charters/*/cancel` — только вошедшим (`authenticated`).
  3. `/api/admin/**`, `GET /api/charters`, `PATCH /api/charters/*/status`, `DELETE /api/charters/*` и любые изменения (`POST`/`PUT`/`PATCH`/`DELETE`) авиакомпаний/самолётов/моделей/производителей — только `hasRole("ADMIN")`.
- Если не вошёл → возвращается **JSON `401 Unauthorized`**.
- Если вошёл, но прав не хватает → возвращается **JSON `403 Forbidden`**.

### Как работает `AuthController.java`

- `GET /api/auth/csrf` — нужен, чтобы фронтенд мог гарантированно получить cookie `XSRF-TOKEN` перед `POST`-запросом.
- `GET /api/auth/me` — возвращает текущего пользователя (или `204 No Content`, если гость).
- `POST /api/auth/register` — регистрирует нового пользователя (роль всегда `ROLE_USER`), сразу логинит его и сохраняет сессию через `saveSession(...)`.
- `POST /api/auth/login` — передаёт логин и пароль в `AuthenticationManager`. Тот сам ищет пользователя через `CustomUserDetailsService` и сверяет пароль через `BCryptPasswordEncoder`. При успехе `saveSession(...)` сохраняет сессию и браузер получает `Set-Cookie: JSESSIONID=...`.
- `POST /api/auth/logout` — вызывает `session.invalidate()` (уничтожает сессию на сервере) и очищает `SecurityContextHolder`.

### Как фронтенд отправляет CSRF-токен (`client.ts`)

Открой `lab3/frontend/src/api/client.ts` (строки 35–69):
- `readCookie('XSRF-TOKEN')` — ищет cookie в `document.cookie`.
- `ensureCsrfCookie()` — если cookie ещё нет, делает `GET /api/auth/csrf`.
- В функции `request(...)`:
  - для **изменяющих** методов (`POST`, `PUT`, `PATCH`, `DELETE`) автоматически добавляет заголовок `X-XSRF-TOKEN: <токен>`;
  - всегда передаёт `credentials: 'include'`, чтобы браузер отправлял и сохранял cookies (`JSESSIONID` и `XSRF-TOKEN`).
- Если сервер вернул ошибку с `fieldErrors`, клиент заворачивает её в `ApiError`, а форма подсвечивает конкретное поле.

### Как работает `CharterRequestService.java`

В `create(userId, request)` собирается карта `Map<String, String> fieldErrors`:
- Проверяет, что самолёт существует и имеет статус **`ACTIVE`** (не `MAINTENANCE` и не `RETIRED`).
- Проверяет, что дата вылета не в прошлом.
- Проверяет, что `routeFrom != routeTo` (вылет и прилёт — разные города).
- Проверяет, что указаны либо пассажиры, либо груз (`> 0`).
- Проверяет, что **не превышена** вместимость и грузоподъёмность выбранного борта.
- Если в `fieldErrors` накопилась хотя бы одна ошибка — кидает `FieldValidationException` (`400` со всеми ошибками сразу, чтобы пользователю не приходилось чинить по одному полю за раз).
- Если всё ок — сохраняет заявку со статусом `PENDING`.

В `findByIdForUser(id, currentUserId, isAdmin)`:
- Если ты не админ (`!isAdmin`) **и** заявка не твоя (`!req.getUserId().equals(currentUserId)`) → кидает `AccessDeniedException` (`403`).

---

## 4. ЛР №4: Как работают тесты, Docker initdb и CI

### Как устроен Unit-тест с Mockito

Открой `lab4/backend/src/test/java/com/pores/airline/service/CharterRequestServiceUnitTest.java`:

- `@ExtendWith(MockitoExtension.class)` — включаем Mockito (Spring и БД **не запускаются**, тест идёт за миллисекунды).
- `@Mock` — создаём «куклы-заглушки» для `CharterRequestDao` и `AircraftDao`. Они ничего не знают про PostgreSQL.
- `@InjectMocks` — создаём настоящий `CharterRequestService` и подсовываем ему кукол вместо настоящих DAO.
- Внутри теста всегда схема **Arrange → Act → Assert**:
  1. `when(aircraftDao.findById(1L)).thenReturn(Optional.of(...))` — учим куклу: *«когда спросят самолёт №1, отдай вот этот объект»*.
  2. `charterRequestService.create(2L, dto)` — вызываем **настоящий** тестируемый метод.
  3. `assertEquals(...)` / `assertThrows(...)` — проверяем результат.
  4. `verify(charterRequestDao, never()).create(...)` — проверяем, что при ошибке метод **не попытался** сохранить мусор в базу.

### Чем интеграционные тесты (`MockMvc`) отличаются от Unit-тестов

- В `AirlineFleetBusinessTests`, `Lab3SecurityAndValidationTests` и `AdminAndCharterIntegrationTests` **поднимается весь Spring Boot** и тестовая БД **H2 в памяти** (в режиме совместимости с PostgreSQL).
- `MockMvc` имитирует настоящие HTTP-запросы (`GET`, `POST`, `PATCH`, `DELETE`) со всеми фильтрами безопасности, CSRF, сериализацией JSON и реальным SQL.

### Как работает E2E-тест (`Playwright`)

Файл: `lab4/frontend/e2e/auth-charter.spec.ts`.
Playwright открывает **настоящий браузер Chromium** и делает всё как живой человек:
1. Открывает `/`, проверяет, что есть кнопка «Войти» и нет «Админ-панель».
2. Кликает «Войти», заполняет `#login-username` = `user`, `#login-password` = `user123`, нажимает кнопку входа.
3. Проверяет, что в шапке появилось `Иван Петров`.
4. Идёт в «Личный кабинет», создаёт заявку `MSQ → DXB`, убеждается, что строка появилась в таблице.
5. Нажимает «Отменить», чтобы не засорять базу.
6. Нажимает «Выйти (user)» и проверяет, что всё вернулось к гостевому виду.

### Зачем в `lab4/docker-compose.yml` `/docker-entrypoint-initdb.d/`

```yaml
- ./backend/src/main/resources/schema.sql:/docker-entrypoint-initdb.d/01-schema.sql:ro
- ./backend/src/main/resources/data.sql:/docker-entrypoint-initdb.d/02-data.sql:ro
```

- Когда контейнер PostgreSQL запускается **самый первый раз** с пустым томом, он автоматически выполняет все `.sql` из папки `/docker-entrypoint-initdb.d/` по алфавиту: сначала `01-schema.sql` (создаёт таблицы), потом `02-data.sql` (кладет начальные данные).
- `:ro` значит read-only — контейнер не может испортить наши файлы на хосте.
- Если база уже создана (том существует), эти скрипты повторно не гоняются.

### Как работает GitHub Actions (`.github/workflows/ci.yml`)

При каждом `git push` или Pull Request в `main`/`master` GitHub сам поднимает две виртуальные машины Ubuntu:
1. **`backend-test`** — ставит Java 21 и запускает `mvn -B clean test` в `lab4/backend`.
2. **`frontend-build`** — ставит Node 20, делает `npm ci` (строго по `package-lock.json`) и `npm run build` в `lab4/frontend`.

Если где-то сломается компиляция, TypeScript или любой из 22 тестов — на GitHub загорится красный крестик.
