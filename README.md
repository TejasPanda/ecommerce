# E-Commerce Backend

A RESTful backend for an e-commerce platform built using **Spring Boot 4.1**, following a layered architecture and modern Spring Boot practices.

The project includes JWT-based authentication, role-based authorization, product management, user management, category management, reviews, dynamic product search, and automatic API documentation using Swagger/OpenAPI.

---

# Features

## Authentication
- JWT Authentication
- BCrypt password hashing
- User registration
- User login
- Role-based authorization (ADMIN / CUSTOMER)

## Product Management
- Create, update and delete products (Admin)
- View products
- Product search with:
    - Pagination
    - Name search
    - Category filter
    - Price range filter
    - Rating range filter
    - Stock availability filter
    - Sorting by:
        - Price
        - Rating
        - Number of Reviews

## User Management
- Customer registration
- Admin user management
- Update own profile
- Billing & shipping addresses
- Contact information management

## Category Management
- View categories
- Create, update and delete categories (Admin)

## Review Management
- Create reviews
- Update own reviews
- Delete reviews (Admin)
- One review per customer per product
- Automatic product rating recalculation

## Validation & Error Handling
- Jakarta Bean Validation
- Custom EAN-13 SKU validation
- Global exception handling
- Standardized API error responses

## Database
- MySQL
- Flyway database migrations
- jOOQ DSL

## Documentation
- Swagger / OpenAPI

## Testing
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
- Swagger / OpenAPI
- Maven
- Lombok
- JUnit 5
- Mockito
- AssertJ

---

# Project Structure

```
src
├── controller
├── service
│   └── impl
├── repository
├── mapper
├── dto
│   ├── request
│   └── response
├── validation
├── security
├── config
├── exception
├── generated
├── resources
│   └── db
│       └── migration
```

---

# Security

| Endpoint | Access |
|----------|--------|
| Authentication | Public |
| View Products | Public |
| View Categories | Public |
| View Reviews | Public |
| Update Own Profile | Customer / Admin |
| Create Review | Customer /Admin |
| Update Own Review | Customer |
| User Management | Admin |
| Product Management | Admin |
| Category Management | Admin |
| Delete Reviews | Admin |

---

# API Documentation

After starting the application:

### Swagger UI

```
http://localhost:8081/swagger-ui/index.html
```

### OpenAPI Specification

```
http://localhost:8081/v3/api-docs
```

---

# Prerequisites

- Java 21
- Maven
- MySQL

---

# Running the Project

## Clone the repository

```bash
git clone https://github.com/TejasPanda/ecommerce.git
```

## Create the database

```sql
CREATE DATABASE ecommerce_db;
```

## Configure the database

Update `application.properties`

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce_db
spring.datasource.username=root
spring.datasource.password=your_password
```

If the database schema is modified, regenerate the jOOQ classes before building the project.

## Run the application

Windows

```bash
mvnw.cmd spring-boot:run
```

Linux / macOS

```bash
./mvnw spring-boot:run
```

Flyway migrations execute automatically during startup.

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

Use the returned JWT token for protected endpoints.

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

# Assignment Highlights

- Layered Architecture
- Spring Security with JWT Authentication
- Role-Based Authorization
- jOOQ DSL
- Flyway Migrations
- Bean Validation
- Custom EAN-13 SKU Validation
- Dynamic Product Search
- Pagination & Sorting
- Swagger / OpenAPI Documentation
- Unit Testing

---

# Author

**Tejas Kumar Panda**
