# E-Commerce site

A RESTful backend for an e-commerce platform built using Spring Boot following a layered architecture.

The project implements JWT-based authentication, role-based authorization, product management, user management, reviews, product search, and automatic API documentation using Swagger/OpenAPI.

---

## Features

### Authentication
- JWT Authentication
- BCrypt password hashing
- User registration
- User login
- Role-based authorization (ADMIN / CUSTOMER)

### Product Management
- Create, update and delete products (Admin)
- View products
- Product search with:
    - Pagination
    - Name search
    - Category filter
    - Price range filter
    - Rating range filter
    - Stock availability filter
    - Sorting by price, rating and review count

### User Management
- Customer registration
- Admin user management
- Update own profile
- Billing address
- Shipping address
- Contact information management

### Category Management
- View categories
- Create, update and delete categories (Admin)

### Reviews
- Create reviews
- Update own reviews
- Delete reviews (Admin)
- One review per customer per product
- Automatic product rating recalculation

### Validation & Error Handling
- Bean Validation
- Custom validation
- Global exception handling
- Standardized error responses

### Database
- MySQL
- Flyway migrations
- jOOQ DSL

### Documentation
- Swagger / OpenAPI

### Testing
- JUnit 5
- Mockito
- AssertJ

---

# Tech Stack

- Java 21
- Spring Boot 4.1.0
- Spring Security
- JWT (jjwt)
- MySQL
- jOOQ
- Flyway
- Swagger/OpenAPI
- Maven
- JUnit 5
- Mockito
- Lombok

---

# Project Structure

```
src
├── controller
├── service
│   └── impl
├── repository
├── dto
│   ├── request
│   └── response
├── mapper
├── entity
├── config
├── exception
├── security
├── validation
└── resources
    └── db
        └── migration
```

---

# Security

| Endpoint | Access |
|-----------|--------|
| Authentication | Public |
| View Products | Public |
| View Categories | Public |
| View Reviews | Public |
| Update Own Profile | Customer / Admin |
| Create Review | Customer / Admin |
| Update Own Review | Customer |
| User Management | Admin |
| Product Management | Admin |
| Category Management | Admin |
| Delete Reviews | Admin |

---

# API Documentation

Swagger UI

```
http://localhost:8081/swagger-ui/index.html
```

OpenAPI JSON

```
http://localhost:8081/v3/api-docs
```

---

# Running the Project

## 1. Clone the repository

```bash
git clone <repository-url>
```

## 2. Create the database

```sql
CREATE DATABASE ecommerce_db;
```

## 3. Configure the database

Update `application.properties`

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce_db
spring.datasource.username=root
spring.datasource.password=your_password
```

## 4. Run the application

```bash
./mvnw spring-boot:run
```

Flyway migrations will execute automatically during startup.

---

# Authentication

## Register

```
POST /api/v1/auth/register
```

## Login

```
POST /api/v1/auth/login
```

Use the returned JWT token in protected requests.

```
Authorization: Bearer <JWT_TOKEN>
```

---

# Seeded Admin Account

If the seed migration is enabled:

**Email**

```
admin@meckeys.com
```

**Password**

```
Admin@123
```

---

# Running Tests

```bash
./mvnw test
```

Current test suite:

- AuthService
- UserService
- ProductService
- ReviewService

```
Tests Run : 28
Failures  : 0
Errors    : 0
Skipped   : 0
```

---

# Author

**Tejas Kumar Panda**