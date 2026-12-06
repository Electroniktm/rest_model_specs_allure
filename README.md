# Автотесты Book Club API: модели и спецификации на REST Assured

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/)
[![REST Assured](https://img.shields.io/badge/REST%20Assured-6.0.0-green.svg)](https://github.com/rest-assured/rest-assured)
[![json-schema-validator](https://img.shields.io/badge/json--schema--validator-6.0.0-blue.svg)](https://github.com/rest-assured/rest-assured/tree/master/json-schema-validator)
[![JUnit 5](https://img.shields.io/badge/JUnit%205-5.14-green.svg)](https://junit.org/junit5/)
[![Gradle](https://img.shields.io/badge/Gradle-9.9.3-blue.svg)](https://gradle.org/)
[![Allure Report](https://img.shields.io/badge/Allure%20Report-2.32.0-brightgreen.svg)](https://allurereport.org/)
[![Book Club](https://img.shields.io/badge/Book%20Club-API-lightgrey.svg)](https://book-club.qa.guru)

> API-автотесты учебного Book Club ([book-club.qa.guru](https://book-club.qa.guru)) на REST Assured 6 и JUnit 5: все тела запросов и ответов вынесены в **models (Java records)**, каждый запрос идёт через **спецификацию**, каждый ответ валидируется JSON Schema, а каждый тест и каждый запрос оформлены **шагами Allure**. Добавлены негативные тесты для авторизации, регистрации и logout, а также тесты обновления профиля (PUT — все поля, PATCH — частичное). Домашнее задание модуля 5 «Тестирование API, Бэкенда и БД» (QA.GURU | Java, 44 поток) по занятию «REST API. Настраиваем отчетность в Allure Report», основа — решение занятия «REST API. Модели. Спецификации».

---

## 📋 Содержание

- [Быстрый старт](#-быстрый-старт)
- [Задание и покрытие](#-задание-и-покрытие)
- [Тестируемый сервис](#-тестируемый-сервис)
- [Технологии](#-технологии)
- [Структура проекта](#-структура-проекта)
- [Запуск тестов](#%EF%B8%8F-запуск-тестов)
- [Отчёт Allure](#-отчёт-allure)
- [Конфигурация](#-конфигурация)
- [Лучшие практики](#-лучшие-практики)
- [Лицензия](#-лицензия)

---

## 🚀 Быстрый старт

Требуются JDK 17+ и установленный Gradle 9 (wrapper в репозиторий не входит).

```bash
git clone <репозиторий>
cd rest_model_specs_allure
gradle clean test
```

---

## 🧩 Задание и покрытие

| # | Пункт задания | Реализация |
|:-:|---|---|
| 1 | Негативные тесты для `LoginTests`, `RegistrationTests`, `LogoutTests` | 9 негативных тестов: неверный пароль, несуществующий пользователь, пустые поля, невалидный refresh-токен, повторный logout |
| 2 | Тесты `UpdateUserTests` (PUT — все поля обязательны, PATCH — не все) | 5 тестов: успешные PUT и PATCH, запросы без токена и с невалидным токеном, PUT без обязательных полей |
| 3 | Модели (records) и спецификации во все тесты | Все запросы/ответы — record-модели в `models/`, все вызовы — через `given(spec)` в API-клиентах, ответы проверяются response-spec с JSON Schema |
| 4 | Allure Listener для REST-assured и кастомные шаблоны запросов в отчёте | `CustomAllureListener` подключён к базовой спецификации, шаблоны `tpl/request.ftl` и `tpl/response.ftl` |
| 5 | `step()` внутри тестов для читаемого отчёта | В каждом тесте запрос и проверки — отдельные шаги, подготовка данных в `@BeforeEach` — тоже шаг |
| 6 | `@Step` на методах API-клиентов, `@DisplayName` на классах и тестах | Шаг клиента вложен в шаг теста, у каждого теста читаемое имя в отчёте |

22 активных теста в пяти классах:

| Класс | Тестов | Покрытие |
|---|:-:|---|
| [`LoginTests`](src/test/java/tests/LoginTests.java) | 5 | `POST /auth/token/`: успешный вход (200), неверный пароль (401), несуществующий пользователь (401), пустой username (400), пустой password (400) |
| [`LogoutTests`](src/test/java/tests/LogoutTests.java) | 4 | `POST /auth/logout/`: успешный выход (200), невалидный refresh-токен (401), пустой refresh (400), повторный logout — токен в блоке (401) |
| [`RegistrationTests`](src/test/java/tests/RegistrationTests.java) | 4 | `POST /users/register/`: успешная регистрация (201), существующий пользователь (400), пустой username (400), пустой password (400) |
| [`UpdateUserTests`](src/test/java/tests/UpdateUserTests.java) | 5 | `PUT/PATCH /users/me/`: успешная замена профиля (200), частичное обновление одним полем (200), без токена (401), невалидный токен (401), PUT без обязательных полей (400) |
| [`ClubsTests`](src/test/java/tests/ClubsTests.java) | 4 | `GET /clubs/`: структура ответа, пагинация (`count` ≥ размера страницы), обязательные поля клуба, поля пагинации |

Ещё 10 примеров из занятия (`tests/examples/`) помечены `@Disabled` и запускаются только вручную как учебные.

---

## 🌐 Тестируемый сервис

Учебный Book Club курса — [book-club.qa.guru](https://book-club.qa.guru), base path `/api/v1`.

| Метод | Путь | Auth | Что возвращает |
|------|------|------|------|
| POST | `/auth/token/` | не нужна | пару JWT-токенов (`access`, `refresh`) или ошибку |
| POST | `/auth/logout/` | не нужна | блок refresh-токена; повторный выход — `Token is blacklisted` |
| POST | `/users/register/` | не нужна | карточку пользователя (201) или ошибку валидации |
| PUT | `/users/me/` | Bearer access | полную замену профиля: обязательны `username`, `firstName`, `lastName`, `email` |
| PATCH | `/users/me/` | Bearer access | частичное обновление: достаточно одного поля |
| GET | `/clubs/` | не нужна | пагинированный список клубов |

---

## 🛠 Технологии

| Категория | Технология | Версия |
|------|------|---------|
| **Язык** | Java (records) | 21 |
| **HTTP-клиент** | REST Assured | 6.0.0 |
| **Валидация схем** | json-schema-validator | 6.0.0 |
| **Ассерты** | AssertJ | 3.27.7 |
| **Тестовый фреймворк** | JUnit Jupiter | 5.14.3 |
| **Отчётность** | Allure + кастомные шаблоны request/response | 2.32.0 |
| **Сборка** | Gradle | 9.9.3 |

---

## 📁 Структура проекта

```
rest_model_specs_allure/
├── build.gradle
└── src/test/
    ├── java/
    │   ├── allure/CustomAllureListener.java        # кастомные шаблоны логов запросов
    │   ├── api/                                    # API-клиенты (точки входа тестов)
    │   │   ├── ApiClient.java                      # общая точка доступа
    │   │   ├── AuthApiClient.java                  # /auth/token/, /auth/logout/
    │   │   ├── UsersApiClient.java                 # /users/register/, /users/me/
    │   │   └── ClubsApiClient.java                 # /clubs/
    │   ├── models/                                 # записи запросов/ответов
    │   │   ├── login/ logout/ registration/ clubs/
    │   │   └── updateuser/                         # PUT- и PATCH-тела, ответы, ошибки
    │   ├── specs/                                  # request/response спецификации
    │   │   ├── BaseSpec.java                       # общая спека: base path, JSON, логи
    │   │   ├── login/ logout/ registration/ clubs/
    │   │   └── updateuser/UpdateUserSpec.java      # спека с Bearer-заголовком + ответы
    │   └── tests/                                  # тесты + TestData + TestBase
    │       └── examples/                           # примеры занятия (@Disabled)
    └── resources/schemas/                          # JSON Schema (draft-07) на каждый ответ
```

---

## ▶️ Запуск тестов

```bash
gradle clean test                                       # все тесты
gradle test --tests "tests.UpdateUserTests"             # только обновление профиля
gradle test --tests "tests.LoginTests"                  # только авторизация
gradle allureReport                                     # статический отчёт в build/reports/allure-report/allureReport
gradle allureServe                                      # отчёт на локальном сервере, откроется в браузере
```

Тесты используют свежесгенерированных пользователей (`user_<timestamp>`) — повторный запуск не конфликтует с уже созданными аккаунтами.

---

## 📊 Отчёт Allure

`gradle clean test` складывает результаты в `build/allure-results`. Команда `gradle allureReport` собирает статический отчёт в `build/reports/allure-report/allureReport`, `gradle allureServe` поднимает его на локальном сервере и открывает в браузере.

| Уровень | Что видно в отчёте |
|---|---|
| Тест | читаемое имя из `@DisplayName` и шаги `step()` |
| Подготовка данных | шаг «Подготовка данных» в `@BeforeEach` с вложенными запросами |
| Запрос | шаг действия в тесте (`step()`) → вложенный шаг метода API-клиента (`@Step`) |
| Request и Response | вложения, отрендеренные кастомными шаблонами: метод и URL, статус-код, заголовки, подсвеченное тело ответа |

## 🔧 Конфигурация

- [`TestBase.java`](src/test/java/tests/TestBase.java) — `baseURI = https://book-club.qa.guru` и общий `ApiClient`.
- [`BaseSpec.java`](src/test/java/specs/BaseSpec.java) — базовая request-спецификация: `basePath /api/v1`, `ContentType.JSON`, логирование и Allure-фильтр с кастомными шаблонами (`tpl/request.ftl`, `tpl/response.ftl`).
- [`UpdateUserSpec.updateUserRequestSpec(token)`](src/test/java/specs/updateuser/UpdateUserSpec.java) — единственная request-спека с отличиями: добавляет `Authorization: Bearer <access>`. В остальных случаях тесты используют `baseRequestSpec` напрямую, без дублирования переменных.

---

## 📐 Лучшие практики

| Практика | Реализация |
|------|------|
| **Только records для моделей** | Все тела запросов и ответов — компактные record'ы в `models/`, никаких inline-JSON в тестах |
| **Спецификации во всех запросах** | Каждый вызов — `given(<request spec>)` + `.then().spec(<response spec>)` внутри API-клиента |
| **Отдельная request-спека только при отличиях** | Отдельные спеки создаются лишь там, где есть Bearer-заголовок; остальное — базовая спека |
| **JSON Schema на каждый ответ** | Строгие схемы draft-07 для успехов и всех ошибок (400 валидация, 401 detail/code) |
| **Свежие тестовые данные** | Регистрация уникального пользователя в `@BeforeEach` — тесты изолированы и переиспользуемы |
| **Разделение позитив/негатив методом клиента** | `login(...)` vs `loginWithValidationError(...)` — ожидаемый статус зашит в response-spec |
| **Шаги Allure** | В тестах `step()` через static import: запрос и проверки — разные шаги; методы API-клиентов помечены `@Step`, классы и тесты — `@DisplayName` |

---

## 📄 Лицензия

Этот проект создан в образовательных целях. Тестируемый сервис — учебный Book Club курса [QA.GURU](https://qa.guru/) (`book-club.qa.guru`).

---

<div align="center">

**Создано с ❤️ на REST Assured + JUnit 5**

[⬆ Наверх](#автотесты-book-club-api-модели-и-спецификации-на-rest-assured)

</div>
