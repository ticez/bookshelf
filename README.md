# 📚 BookShelf — сервис личной библиотеки

REST API для отслеживания прочитанных и желаемых к прочтению книг.

## Запуск

```bash
mvn spring-boot:run
```

Приложение запустится на http://localhost:8080

Swagger UI: http://localhost:8080/swagger-ui.html

## Использование

### 1. Регистрация

```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "ivan_petrov",
  "password": "password123",
  "email": "ivan@example.com"
}
```

### 2. Вход

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "ivan_petrov",
  "password": "password123"
}
```

Ответ содержит `token` — используйте его в заголовке `Authorization: Bearer <token>`.

### 3. Работа с книгами

```http
# Добавить книгу
POST /api/books
Authorization: Bearer <token>
{
  "title": "Мастер и Маргарита",
  "author": "Михаил Булгаков",
  "genre": "Роман",
  "year": 1967,
  "status": "WANT_TO_READ"
}

# Получить все книги
GET /api/books

# Фильтр по статусу
GET /api/books?status=READ

# Поиск по автору
GET /api/books/search?author=Булгаков

# Обновить книгу
PUT /api/books/{id}

# Удалить книгу
DELETE /api/books/{id}
```

## Тесты

```bash
mvn test
```
