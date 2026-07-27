# E-Commerce Backend

A RESTful e-commerce backend built using **Spring Boot 4.1**, following a layered architecture and modern Spring Boot best practices.

The project provides JWT-based authentication, role-based authorization, product management, category management, user management, review management, dynamic product search, Flyway database migrations, jOOQ integration, and automatic API documentation using Swagger/OpenAPI.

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
- Dynamic product search with:
  - Pagination
  - Name search
  - Category filter
  - Price range filter
  - Rating range filter
  - Stock availability filter
  - Sorting by:
    - Price
    - Rating
    - Number of reviews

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
- Automatic jOOQ code generation during Maven build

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
- MySQL 8
- Flyway
- jOOQ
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
├── resources
│   └── db
│       └── migration
└── test
```

---

# Security

| Endpoint | Access |
|----------|--------|
| Authentication | Public |
| View Products | Public |
| View Categories | Public |
| View Reviews | Public |
| Update Own Profile | CUSTOMER / ADMIN |
| Create Review | CUSTOMER / ADMIN |
| Update Own Review | CUSTOMER |
| User Management | ADMIN |
| Product Management | ADMIN |
| Category Management | ADMIN |
| Delete Reviews | ADMIN |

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
- Maven 3.9+
- MySQL 8+

---

# Running the Project

## 1. Clone the repository

```bash
git clone https://github.com/TejasPanda/ecommerce.git
cd ecommerce
```

---

## 2. Create the database

```sql
CREATE DATABASE ecommerce_db;
```

---

## 3. Configure the database

Update:

```
src/main/resources/application.properties
```

Example:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce_db
spring.datasource.username=root
spring.datasource.password=your_password
```

---

## 4. Build the project

### Windows

```bash
mvnw.cmd clean install
```

### Linux / macOS

```bash
./mvnw clean install
```

During the Maven build:

- Database configuration is loaded from `application.properties`
- Flyway executes all database migrations
- jOOQ generates Java classes from the migrated schema
- The project is compiled
- Unit tests are executed
- The executable JAR is created

---

## 5. Run the application

### Windows

```bash
mvnw.cmd spring-boot:run
```

### Linux / macOS

```bash
./mvnw spring-boot:run
```

The application starts on:

```
http://localhost:8081
```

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

After running the Flyway migrations:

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

Windows

```bash
mvnw.cmd test
```

Linux / macOS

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
- Spring Security
- JWT Authentication
- Role-Based Authorization
- jOOQ DSL
- Flyway Database Migrations
- Automatic jOOQ Code Generation
- Bean Validation
- Custom EAN-13 SKU Validation
- Dynamic Product Search
- Pagination & Sorting
- Swagger / OpenAPI
- Unit Testing

---

# Notes

- The database schema is managed using **Flyway**.
- jOOQ generated classes are created automatically during the Maven build.
- Running `mvn clean install` on a fresh database automatically:
  1. Executes Flyway migrations.
  2. Generates jOOQ classes.
  3. Compiles the project.
  4. Runs all tests.
  5. Produces the executable JAR.

---

# Author

**Tejas Kumar Panda**
