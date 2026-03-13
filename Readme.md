# 🍔 Online Food Ordering System

A production-ready RESTful backend for a food ordering platform built with **Spring Boot 3**, **MySQL**, and **JWT authentication**. Supports three user roles — Customer, Owner, and Admin — with full ownership-based access control.

![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen?style=flat-square&logo=springboot)
![MySQL](https://img.shields.io/badge/MySQL-8.x-blue?style=flat-square&logo=mysql)
![JWT](https://img.shields.io/badge/JWT-Auth-purple?style=flat-square&logo=jsonwebtokens)
![Maven](https://img.shields.io/badge/Maven-3.8+-red?style=flat-square&logo=apachemaven)

---

## 📖 Overview

A full-featured backend for a Zomato/Swiggy-style app supporting:
- 🔐 JWT authentication with refresh tokens
- 👥 Role-based access (CUSTOMER / OWNER / ADMIN)
- 🏪 Restaurant discovery and management
- 🍕 Menu item management with soft delete
- 📦 Order placement and status tracking
- 🛡️ Ownership verification at the service layer

---

## 🛠 Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| Java | 17 | Programming language |
| Spring Boot | 3.x | Application framework |
| Spring Security | 6.x | Authentication & authorization |
| Spring Data JPA | 3.x | Database ORM |
| MySQL | 8.x | Relational database |
| JWT (jjwt) | 0.11+ | Access token generation |
| Lombok | Latest | Boilerplate reduction |
| Maven | 3.8+ | Build tool |

---

## 📋 Requirements

Make sure the following are installed:

- **JDK 17+** — [Download](https://adoptium.net/)
- **Maven 3.8+** — [Download](https://maven.apache.org/download.cgi)
- **MySQL 8.0+** — [Download](https://dev.mysql.com/downloads/)
- **IntelliJ IDEA** (recommended) or any Java IDE
- **Postman** or any API testing tool

Verify your installations:
```bash
java -version    # Should show 17+
mvn -version     # Should show 3.8+
mysql --version  # Should show 8.0+
```

---

## ⚙️ Setup

### 1. Clone the Repository
```bash
git clone https://github.com/yourusername/OnlineFoodOrderingSystem.git
cd OnlineFoodOrderingSystem
```

### 2. Configure MySQL
```sql
mysql -u root -p
CREATE DATABASE orderingsystem;
EXIT;
```

### 3. Configure application.properties
Copy the example file and fill in your values:
```bash
cp src/main/resources/application.properties.example src/main/resources/application.properties
```

Then edit `application.properties`:
```properties
spring.application.name=OrderingSystem
server.port=8081

spring.datasource.url=jdbc:mysql://localhost:3306/orderingsystem?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect

app.jwt.secret=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970
app.jwt.expiration=604800000
```

### 4. Build and Run
```bash
mvn clean install
mvn spring-boot:run
```
> Server starts at **http://localhost:8081**

### 5. Create Admin User
Admin cannot be created via signup. Insert directly into MySQL:
```sql
INSERT INTO app_user (username, password, role)
VALUES ('admin', '$2a$10$YOUR_BCRYPT_HASH', 'ADMIN');
```
> Generate a BCrypt hash at [bcrypt-generator.com](https://bcrypt-generator.com)

---

## 🔐 Authentication Flow

### Signup
```http
POST /auth/signup
Content-Type: application/json

{
  "username": "john",
  "password": "secret123",
  "role": "CUSTOMER"
}
```
> Role must be `CUSTOMER` or `OWNER`. `ADMIN` is assigned manually in DB.

### Login
```http
POST /auth/login
Content-Type: application/json

{
  "username": "john",
  "password": "secret123"
}
```
Response:
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "550e8400-e29b-41d4-a716...",
  "username": "john",
  "role": "ROLE_CUSTOMER"
}
```

### Using the Token
Add to every protected request:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

### Refresh Token
```http
POST /auth/refresh
Content-Type: application/json

{ "refreshToken": "550e8400-e29b-41d4-a716..." }
```

### Logout
```http
POST /auth/logout
Authorization: Bearer eyJ...
```

---

## 🔌 API Endpoints

### Auth — Public
| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/signup` | Register new user |
| POST | `/auth/login` | Login and get tokens |
| POST | `/auth/refresh` | Refresh access token |
| POST | `/auth/logout` | Logout |

### Restaurants
| Method | Endpoint | Description | Role |
|---|---|---|---|
| GET | `/api/restaurants` | Get all restaurants | Public |
| GET | `/api/restaurants/{id}` | Get by ID | Public |
| GET | `/api/restaurants/search?name=` | Search by name | Public |
| GET | `/api/restaurants/category/{cat}` | Filter by category | Public |
| POST | `/api/restaurants` | Create restaurant | OWNER / ADMIN |
| PUT | `/api/restaurants/{id}` | Update restaurant | OWNER / ADMIN |
| PATCH | `/api/restaurants/{id}/status` | Toggle open/closed | OWNER / ADMIN |
| DELETE | `/api/restaurants/{id}` | Delete restaurant | OWNER / ADMIN |

### Menu Items
| Method | Endpoint | Description | Role |
|---|---|---|---|
| GET | `/api/menu-items/{id}` | Get item by ID | Public |
| GET | `/api/menu-items/restaurant/{id}` | Get restaurant menu | Public |
| GET | `/api/order-items/trending` | Top 5 trending dishes | Public |
| POST | `/api/menu-items/restaurant/{id}` | Add menu item | OWNER / ADMIN |
| PUT | `/api/menu-items/{id}` | Update menu item | OWNER / ADMIN |
| DELETE | `/api/menu-items/{id}` | Deactivate menu item | OWNER / ADMIN |

### Orders
| Method | Endpoint | Description | Role |
|---|---|---|---|
| POST | `/api/orders` | Place a new order | CUSTOMER |
| GET | `/api/orders/my-orders` | Own order history | CUSTOMER |
| GET | `/api/orders/{id}` | Get order details | CUSTOMER |
| GET | `/api/orders/restaurant/{id}` | Get restaurant orders | OWNER / ADMIN |
| PATCH | `/api/orders/{id}/status` | Update order status | OWNER / ADMIN |
| DELETE | `/api/orders/{id}` | Cancel order | CUSTOMER / ADMIN |

---

## 👥 Role Permissions

| Action | CUSTOMER | OWNER | ADMIN |
|---|---|---|---|
| Browse restaurants & menus | ✅ | ✅ | ✅ |
| Place orders | ✅ | ❌ | ❌ |
| View own orders | ✅ | ❌ | ✅ |
| Cancel orders | ✅ | ❌ | ✅ |
| Create / update restaurant | ❌ | ✅ own only | ✅ any |
| Add / update menu items | ❌ | ✅ own only | ✅ any |
| Update order status | ❌ | ✅ own restaurant | ✅ any |
| Delete restaurant | ❌ | ✅ own only | ✅ any |

> **Ownership** is enforced in the service layer — an OWNER can only modify their own restaurant, not others.

---

## 📁 Project Structure

```
src/main/java/com/OnlineFoodOrderingSystem/OrderingSystem/
├── controller/          # REST controllers
├── service/             # Service interfaces
│   └── services/        # Service implementations
├── entity/              # JPA entities
│   └── EnumType/        # Enums (StatusType)
├── DTO/                 # Data Transfer Objects
│   ├── auth/            # Login, Signup, Response DTOs
│   ├── menu/            # Menu item DTOs
│   ├── order/           # Order DTOs
│   └── restaurant/      # Restaurant DTOs
├── repository/          # JPA repositories
├── security/            # JWT, Auth, Filters
└── exception/           # Global exception handler
```

---

## 🗄️ Database Schema

```
app_user        — id, username, password, role, email
restaurants     — id, name, address, phone, category, imageUrl, isOpen, rating, owner_id
menu_items      — id, name, price, description, isActive, restaurant_id
orders          — id, status, totalAmount, createdAt, user_id, restaurant_id
order_items     — id, quantity, priceAtPurchase, order_id, menu_item_id
refresh_tokens  — id, token, expiryDate, user_id
```

---

## 🚀 Future Improvements

- [ ] Email verification on signup
- [ ] Password reset via email
- [ ] Push notifications for order updates
- [ ] Payment gateway integration (Razorpay / Stripe)
- [ ] Delivery agent role and tracking
- [ ] Restaurant rating system
- [ ] Pagination for large datasets

---

## 📄 License

This project is open source and available under the [VIT License](LICENSE).

---

> Built with ❤️ using Spring Boot 3 + MySQL + JWT
