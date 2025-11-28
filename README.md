
# Bank Cards Management API

REST API для системы управления банковскими картами.

Позволяет:
- Регистрировать и аутентифицировать пользователей (JWT)
- Управлять пользователями и их ролями (ADMIN)
- Создавать, блокировать, активировать и удалять банковские карты
- Просматривать карты (админ — все, пользователь — только свои)
- Делать переводы между своими картами
- Работать с пагинацией и фильтрацией по статусу карты
- Просматривать и тестировать API через Swagger UI / OpenAPI

---

## Стек технологий

- **Java**: 17+
- **Spring Boot**: 3.x
- **Spring Security** + **JWT**
- **Spring Data JPA**
- **PostgreSQL**
- **Liquibase** (миграции)
- **Docker Compose** (dev-окружение)
- **Swagger / OpenAPI** (документация)
- **Maven**
- **JUnit 5**, **Mockito** (юнит-тесты)

---

## Функциональные требования и реализация

### Аутентификация и авторизация

- Используется **Spring Security + JWT**
- Роли:
  - `USER`
  - `ADMIN`
- Аутентификация через логин/пароль, выдаётся **Bearer токен**.
- JWT добавляется в заголовок:
  ```http
  Authorization: Bearer <token>


**Контроллер:**

* `AuthController` (`/api/auth`)

  * `POST /api/auth/register` — регистрация пользователя (по умолчанию роль USER)
  * `POST /api/auth/login` — логин, возвращает JWT-токен

---

### Возможности администратора (ROLE_ADMIN)

Администратор может:

* Создавать карты
* Блокировать / активировать карты
* Удалять карты
* Смотреть все карты (с пагинацией и фильтрацией)
* Управлять пользователями (например, менять роль)

**Основные эндпоинты:**

* `CardController` (`/api/cards`)

  * `POST /api/cards`
    Создать карту для пользователя (по `userId` в теле запроса)
  * `POST /api/cards/{id}/block`
    Заблокировать карту
  * `POST /api/cards/{id}/activate`
    Активировать карту
  * `DELETE /api/cards/{id}`
    Удалить карту
  * `GET /api/cards`
    Получить **все карты** с пагинацией и фильтром по статусу:

    * `status` (опционально): `ACTIVE`, `BLOCKED`, `EXPIRED`
    * `page`, `size`

* (опционально, если включено) `AdminUserController` (`/api/admin/users`)

  * `GET /api/admin/users` — список пользователей
  * `PATCH /api/admin/users/{id}/role` — смена роли пользователя (`USER` / `ADMIN`)

---

### Возможности пользователя (ROLE_USER)

Пользователь может:

* Просматривать **свои** карты (с пагинацией и фильтрацией по статусу)
* Запрашивать блокировку своей карты
* Делать переводы между своими картами
* Смотреть баланс

**Эндпоинты `CardController`:**

* `GET /api/cards/my`
  Получить **карты текущего пользователя** (по JWT):

  * Параметры:

    * `status` (опционально): `ACTIVE`, `BLOCKED`, `EXPIRED`
    * `page`, `size`

* `POST /api/cards/transfer`
  Перевод между собственными картами:

  ```json
  {
    "fromCardId": 1,
    "toCardId": 2,
    "amount": 100.00
  }
  ```

* `POST /api/cards/{id}/request-block`
  Пользователь запрашивает блокировку своей карты.
  (Реализация может либо сразу блокировать карту, либо отмечать флаг для последующей обработки админом.)

---

## Модель карты и безопасность

### Атрибуты карты

Сущность `Card`:

* `cardNumberEncrypted` — **зашифрованный номер карты**
* `last4` — последние 4 цифры
* `owner` — владелец (`User`)
* `expiryDate` — срок действия
* `status` — `ACTIVE`, `BLOCKED`, `EXPIRED`
* `balance` — баланс

### Маскирование и шифрование

* Номер карты **никогда не возвращается полностью**.
* Для ответов используется `CardResponse`:

  ```java
  public record CardResponse(
      Long id,
      String maskedNumber,
      BigDecimal balance,
      CardStatus status,
      LocalDate expiryDate
  ) {
      public static CardResponse from(Card card) {
          return new CardResponse(
              card.getId(),
              CardMaskUtil.mask(card.getLast4()),
              card.getBalance(),
              card.getStatus(),
              card.getExpiryDate()
          );
      }
  }
  ```
* Маска отображается как: `**** **** **** 1234`.
* Полный номер шифруется с помощью `CardEncryptionUtil` и хранится в поле `cardNumberEncrypted`.

---

## Структура проекта

Основные пакеты:

* `config` — конфигурации:

  * `SecurityConfig` — Spring Security, JWT-фильтр, CORS
  * `SwaggerConfig` — Swagger / OpenAPI
* `security` — JWT, `JwtTokenProvider`, `JwtAuthenticationFilter`, `CustomUserDetailsService`
* `controller` — REST-контроллеры (`AuthController`, `CardController`, возможно Admin контроллер)
* `service` и `service.impl` — бизнес-логика (`CardService`, `UserService`)
* `repository` — Spring Data JPA репозитории (`UserRepository`, `CardRepository`, `CardTransferRepository`)
* `entity` — сущности JPA (`User`, `Card`, `CardTransfer`, `Role`, `CardStatus`)
* `dto` — DTO для запросов/ответов (`AuthRequest`, `AuthResponse`, `CreateCardRequest`, `TransferRequest`, `CardResponse`)
* `exception` — собственные исключения (`NotFoundException`, `BusinessException`) и глобальный обработчик
* `util` — утилиты (`CardMaskUtil`, `CardEncryptionUtil` и т.п.)

Ресурсы:

* `src/main/resources/application.yml` — настройки приложения
* `src/main/resources/db/migration` — миграции **Liquibase**
* `docs/openapi.yaml` — экспортированная OpenAPI-спецификация
* `docker-compose.yml` — контейнер с PostgreSQL для dev

---

## База данных и Liquibase

Используется **PostgreSQL**.

### Миграции

Миграции расположены в:

```text
src/main/resources/db/migration
```

Примеры:

* `00-initial-users-roles.yaml` — создание таблиц пользователей/ролей, базовые данные
* `01-create-cards.yaml` — таблица с картами
* `02-create-card-transfers.yaml` — таблица переводов между картами

Liquibase запускается автоматически при старте приложения.
Таблица `databasechangelog` в БД хранит историю применённых миграций.

---

## Запуск проекта

### 1. Предварительные требования

* Java 17+
* Maven
* Docker + Docker Compose
* PostgreSQL (если не через Docker)

### 2. Запуск PostgreSQL через Docker

В корне проекта:

```bash
docker compose up -d db
```

По умолчанию в `docker-compose.yml` настроен контейнер с:

* порт: `5432`
* база: `bank`
* пользователь: `bank_user`
* пароль: `bank_password`

### 3. Настройки приложения

Файл `src/main/resources/application.yml`:

```yaml
server:
  port: 8081

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/bank
    username: bank_user
    password: bank_password
  jpa:
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        format_sql: true
        show_sql: false
  liquibase:
    change-log: classpath:db/migration/db.changelog-master.yaml

jwt:
  secret: "super_secret_jwt_key_that_is_long_enough_1234567890"
  expiration-ms: 3600000

springdoc:
  api-docs:
    enabled: true
    path: /v3/api-docs
  swagger-ui:
    enabled: true
    path: /swagger-ui.html
```

При необходимости эти параметры можно переопределить через переменные окружения / профили.

### 4. Сборка и запуск

```bash
mvn clean package
mvn spring-boot:run
```

Или через IDE (IntelliJ IDEA): запустить `BankcardsApplication`.

Приложение стартует на:

```text
http://localhost:8081
```

---

## Документация API (Swagger / OpenAPI)

После запуска приложения:

* **Swagger UI**:
  [http://localhost:8081/swagger-ui/index.html](http://localhost:8081/swagger-ui/index.html)
* **JSON OpenAPI**:
  [http://localhost:8081/v3/api-docs](http://localhost:8081/v3/api-docs)
* **YAML OpenAPI**:
  [http://localhost:8081/v3/api-docs.yaml](http://localhost:8081/v3/api-docs.yaml)

Экспортированная схема сохранена в репозитории:

```text
docs/openapi.yaml
```

---

## Примеры запросов (Postman / curl)

### 1. Регистрация пользователя

```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "user1",
  "password": "password123"
}
```

### 2. Логин и получение JWT

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "user1",
  "password": "password123"
}
```

Ответ:

```json
{
  "token": "<JWT_TOKEN>"
}
```

### 3. Преобразование пользователя в ADMIN (через SQL)

Для локальной разработки можно временно выдать пользователю роль `ADMIN` напрямую в БД:

```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'user1';
```

После этого при логине токен будет содержать роль ADMIN.

---

### 4. Создание карты (ADMIN)

```http
POST /api/cards
Authorization: Bearer <ADMIN_TOKEN>
Content-Type: application/json

{
  "userId": 1,
  "number": "4111111111111111",
  "expiryDate": "2027-12-31",
  "balance": 1000.00
}
```

### 5. Получить все карты (ADMIN)

```http
GET /api/cards?status=ACTIVE&page=0&size=10
Authorization: Bearer <ADMIN_TOKEN>
```

### 6. Посмотреть свои карты (USER)

```http
GET /api/cards/my?status=ACTIVE&page=0&size=10
Authorization: Bearer <USER_TOKEN>
```

### 7. Перевод между своими картами (USER)

```http
POST /api/cards/transfer
Authorization: Bearer <USER_TOKEN>
Content-Type: application/json

{
  "fromCardId": 1,
  "toCardId": 2,
  "amount": 100.00
}
```

### 8. Запрос на блокировку карты (USER)

```http
POST /api/cards/1/request-block
Authorization: Bearer <USER_TOKEN>
```

---

## Тестирование

Юнит-тесты находятся в:

```text
src/test/java/com/example/bankcards/...
```

Тестируется в первую очередь бизнес-логика переводов между картами:

* корректное списание/зачисление средств
* проверки на достаточность баланса
* принадлежность карт пользователю
* статусы карт (`ACTIVE` и т.д.)

Запуск всех тестов:

```bash
mvn test
```

---

## Обработка ошибок и валидация

* Используется `@Valid` для DTO (`CreateCardRequest`, `TransferRequest` и т.д.)
* Пользовательские исключения:

  * `NotFoundException` — сущность не найдена
  * `BusinessException` — бизнес-ошибки (недостаточно средств, карта не принадлежит пользователю и т.п.)
* Глобальный обработчик ошибок (ControllerAdvice) возвращает структурированный JSON:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "timestamp": "2025-11-28T19:39:22.941051"
}
```

---

## Развертывание

Для dev-окружения:

* БД поднимается через `docker-compose.yml`
* Приложение запускается как обычный Spring Boot сервис (jar / через IDE)

Для продакшена можно:

* собрать jar: `mvn clean package`
* запустить: `java -jar target/bank-rest-0.0.1-SNAPSHOT.jar`
* или добавить отдельный сервис в `docker-compose.yml` для самого приложения.

---

## Лицензия

* Проект выполнен как учебное тестовое задание для демонстрации навыков Java / Spring Boot / Security / JPA / Liquibase / Docker / Swagger.


