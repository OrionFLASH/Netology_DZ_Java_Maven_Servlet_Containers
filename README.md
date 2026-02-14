# Servlet Containers — In-Memory CRUD

Учебный Maven-проект по занятию «2.1. Servlet Containers» (Нетология). Реализован In-Memory CRUD-сервер на сервлетах: рефакторинг кода (константы для HTTP-методов и путей, устранение дублирования), потокобезопасный репозиторий постов.

## Структура проекта

- **`src/main/java/ru/netology/servlets/`** — исходный код:
  - **`model/Post.java`** — модель поста (id, content).
  - **`repository/PostRepository.java`** — интерфейс репозитория.
  - **`repository/InMemoryPostRepository.java`** — потокобезопасная реализация (ConcurrentHashMap, AtomicLong).
  - **`servlet/PostsServlet.java`** — единый сервлет для списка, получения по id, сохранения и удаления.
- **`src/main/webapp/`** — веб-приложение:
  - **`WEB-INF/web.xml`** — маппинг сервлета на `/api/posts/*`.
  - **`index.html`** — стартовая страница с кнопкой загрузки списка постов.
- **`Docs/04_servlets/`** — исходное задание и материалы из репозитория Нетологии.

## Требования

- Java 11+
- Maven 3.6+

## Сборка и запуск

1. Установка зависимостей и сборка WAR:
   ```bash
   mvn clean package
   ```
2. Запуск встроенного Tomcat (порт 8080):
   ```bash
   mvn tomcat7:run
   ```
3. **Запуск через WebApp Runner** (удобно для облачных платформ, без установки Tomcat):
   После `mvn clean package` в `target/dependency/` скачивается `webapp-runner.jar`. Запуск:
   ```bash
   java -jar target/dependency/webapp-runner.jar target/crud.war
   ```
   По умолчанию приложение доступно на порту 8080. Порт можно задать: `--port 9090`.
4. В браузере:
   - Стартовая страница: [http://localhost:8080/](http://localhost:8080/)
   - Список постов (API): [http://localhost:8080/api/posts/](http://localhost:8080/api/posts/)

## API постов

| Действие      | Метод  | URL              | Параметры / тело                          |
|---------------|--------|------------------|-------------------------------------------|
| Список постов | GET    | `/api/posts/`    | —                                         |
| Пост по id    | GET    | `/api/posts/{id}`| —                                         |
| Создать пост  | POST   | `/api/posts/`    | `id=0`, `content=...`                     |
| Обновить пост | POST   | `/api/posts/`    | `id={id}`, `content=...`                   |
| Удалить пост  | DELETE | `/api/posts/{id}`| —                                         |

Логика `save`: при `id=0` создаётся новый пост с автоматическим id; при `id!=0` обновляется существующий (если не найден — сохраняется с указанным id). Ответы в формате JSON, кодировка UTF-8.

## Проверка работы

1. Запустить `mvn tomcat7:run`, открыть [http://localhost:8080/](http://localhost:8080/) и нажать «Загрузить список» — должен отобразиться пустой массив `[]`.
2. Создать пост (в консоли или через Postman):
   ```bash
   curl -X POST "http://localhost:8080/api/posts/" -d "id=0&content=Первый пост"
   ```
   Ожидается ответ с `id=1` и указанным content.
3. GET [http://localhost:8080/api/posts/](http://localhost:8080/api/posts/) — в списке один пост.
4. GET [http://localhost:8080/api/posts/1](http://localhost:8080/api/posts/1) — пост с id=1.
5. Обновить: `curl -X POST "http://localhost:8080/api/posts/" -d "id=1&content=Обновлённый текст"`.
6. DELETE [http://localhost:8080/api/posts/1](http://localhost:8080/api/posts/1) — удаление поста (204 No Content).

## Проведённые проверки

Проверка выполнена для сборки `mvn clean package` и запуска через WebApp Runner (`java -jar target/dependency/webapp-runner.jar target/crud.war`).

| Сценарий | Ожидание | Результат |
|----------|----------|-----------|
| GET `/api/posts/` (пустой список) | 200, `[]` | OK |
| POST создание поста (id=0, content) | 201, JSON с id=1 | OK |
| GET `/api/posts/` (список с одним постом) | 200, массив из одного поста | OK |
| GET `/api/posts/1` | 200, пост с id=1 | OK |
| POST обновление (id=1, новый content) | 200, обновлённый пост | OK |
| GET `/api/posts/1` после обновления | content изменён | OK |
| DELETE `/api/posts/1` | 204 No Content | OK |
| GET `/api/posts/` после удаления | 200, `[]` | OK |
| GET `/api/posts/999` (несуществующий id) | 404 | OK |
| GET `/` (главная страница) | 200, index.html | OK |

Сборка Maven и оба способа запуска (tomcat7:run и WebApp Runner) работают корректно.

## История изменений

- **1.0** — инициализация Maven-проекта, реализация CRUD на сервлетах, потокобезопасный репозиторий, рефакторинг (константы методов и путей, общие методы отправки JSON и ошибок). Добавлена документация и каталог `Docs/` с заданием.
- **1.1** — добавлена поддержка WebApp Runner: при `mvn package` в `target/dependency/` копируется `webapp-runner.jar`; приложение можно запускать командой `java -jar target/dependency/webapp-runner.jar target/crud.war`.
- **1.2** — проведено тестирование CRUD и главной страницы; в README добавлен раздел «Проведённые проверки» с таблицей сценариев и результатов.
