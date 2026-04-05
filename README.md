# Finance Dashboard Backend

A production-ready financial management backend built with Java 17 and Spring Boot 3.4.0. Designed using Clean Architecture for scalability, security, and high-precision financial operations.

---

## 🚀 Features

* **JWT Authentication** – Stateless authentication using a secure 256-bit secret key.
* **Role-Based Access Control (RBAC)** – Supports ADMIN, ANALYST, and VIEWER roles.
* **Financial Analytics** – Real-time income vs expense tracking and monthly trends.
* **PostgreSQL Integration** – Reliable storage with soft delete support for history.
* **Swagger UI** – Interactive API documentation for easy testing.

---

## 🏗️ Architecture

Follows a layered architecture with clear separation of concerns:

* **Controller Layer** – Handles REST APIs and request routing
* **Service Layer** – Contains business logic and validations
* **Repository Layer** – Manages database operations using Spring Data JPA
* **Entity/DTO Layer** – Defines domain models and data transfer objects

---

## 🛠️ Tech Stack

* **Java 17**
* **Spring Boot 3.4.0**
* **Spring Security + JWT (JJWT)**
* **PostgreSQL + Hibernate**
* **Gradle**
* **Lombok & MapStruct**

---

## 🔐 Security Flow

1. User logs in via `/api/auth/login` and receives a JWT
2. Each request is intercepted and validated using a custom filter
3. Token is verified and user context is set in Spring Security
4. Users can only access their own financial data

---

## 📊 Backend Logic

* Heavy calculations handled on the server side
* Database-level filtering for better performance
* Aggregations optimized for dashboards (charts, trends, summaries)
* Uses `BigDecimal` for precise financial calculations

---

## 🚦 Getting Started

### Prerequisites

* Java 17+
* PostgreSQL (running on port 5432)

### Setup

1. Clone the repository
2. Create a database named `dashboard`
3. Update database credentials in `application.yml`

### Run the App


./gradlew bootRun


### API Docs

Swagger UI available at:


http://localhost:8080/swagger-ui.html





