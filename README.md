# 🛒 E-Commerce Backend Application (Spring Boot)

A **secure, scalable, and role-based E-Commerce backend application** built using **Spring Boot**, **Spring Security (JWT)**, **Spring Data JPA**, and **MySQL**.  
This project demonstrates **real-world backend architecture**, including authentication, authorization, product management, cart, orders, pagination, search, and payment gateway integration (Razorpay – Test Mode).

---

## 🚀 Features Overview

### 🔐 Authentication & Authorization
- JWT-based authentication
- Role-based access control (`ROLE_USER`, `ROLE_ADMIN`)
- Secure password storage using BCrypt
- Stateless session management

### 👤 User Features
- User registration & login
- View products (paginated)
- Search products by name/category
- View product profile (product detail page)
- Add items to cart
- Update cart item quantity
- Remove items from cart
- View cart with total amount
- Place orders
- View order history
- Cancel orders (demo logic)

### 🛠 Admin Features
- Admin account setup via API (one-time)
- Add new products
- Update product details
- Delete products
- View all products
- View all orders placed by users

### 💳 Payment Integration
- Razorpay **Test Mode** integration
- Backend order creation
- Ready for frontend checkout integration

---

## 🧱 Tech Stack

| Layer | Technology |
|-----|-----------|
Backend | Spring Boot |
Security | Spring Security + JWT |
Database | MySQL |
ORM | Spring Data JPA (Hibernate) |
Build Tool | Maven |
Java Version | Java 21 |
Payment | Razorpay (Test Mode) |
API Docs | Swagger / OpenAPI |

---

## 📁 Project Structure

com.Ecomerce.demo
│
├── Controller
│ ├── AuthController
│ ├── UserController
│ ├── AdminController
│ ├── AdminSetupController
│ └── PaymentController
│
├── Service
│ ├── UserService / UserServiceImpl
│ ├── AdminService / AdminServiceImpl
│
├── Security
│ ├── JwtUtil
│ ├── JwtAuthenticationFilter
│ ├── AuthService / AuthServiceImpl
│ └── SecurityConfig
│
├── Repository
│ ├── UserRepository
│ ├── ProductRepository
│ ├── CartRepository
│ ├── CartItemRepository
│ └── OrderRepository
│
├── Entity
│ ├── User
│ ├── Product
│ ├── Cart
│ ├── CartItem
│ ├── Order
│ ├── OrderItem
│ └── Role
│
└── Dto
├── Request & Response DTOs




---

## 🔑 Roles & Access Control

| Role | Access |
|----|------|
USER | Product browsing, cart, orders, payment |
ADMIN | Product & order management |
PUBLIC | Login, register, Swagger |

Role enforcement is done using:
```java
@PreAuthorize("hasRole('USER')")
@PreAuthorize("hasRole('ADMIN')")


🔐 Authentication Flow (JWT)

User/Admin logs in using email & password

Server validates credentials

JWT token is generated with:

Email

Role

Token is sent in response

Client sends token in header:

Authorization: Bearer <JWT_TOKEN>


JWT filter validates token for each request

🧪 Default Credentials
👑 Admin (One-time setup)
POST /api/admin-setup/create


Admin login:

Email    : admin@ecom.com
Password : admin123
Role     : ROLE_ADMIN

👤 User

Users are created dynamically via:

POST /api/auth/register

📌 API Endpoints
🔐 Auth APIs
POST /api/auth/register
POST /api/auth/login

👤 User APIs
GET    /api/user/products?page=0&size=10
GET    /api/user/products/search?keyword=phone
GET    /api/user/products/{id}

POST   /api/user/cart/add
PUT    /api/user/cart/update
DELETE /api/user/cart/remove/{productId}
GET    /api/user/cart

POST   /api/user/orders/place
GET    /api/user/orders
PUT    /api/user/orders/{orderId}/cancel

🛠 Admin APIs
POST   /api/admin/products
PUT    /api/admin/products/{id}
DELETE /api/admin/products/{id}
GET    /api/admin/products
GET    /api/admin/orders

💳 Payment API
POST /api/user/payment/create

🔍 Product Search & Pagination

Pagination implemented using PageRequest

Search using JPA LIKE queries

Optimized for frontend debounce search

Example:

GET /api/user/products/search?keyword=iphone&page=0&size=5

🧾 Product Profile (Detail Page)

Each product has a unique ID:

GET /api/user/products/{productId}


Used for product detail page in frontend.

💳 Razorpay Integration (Test Mode)

Razorpay order created from backend

Test credentials used

Ready for frontend checkout integration

⚠️ Note:
Payment verification and webhooks are intentionally skipped for demo simplicity.

🛠 Configuration (application.properties)
spring.datasource.url=jdbc:mysql://localhost:3306/Ecom
spring.datasource.username=root
spring.datasource.password=********

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

razorpay.key.id=rzp_test_********
razorpay.key.secret=********

📄 Swagger API Documentation

After running the application:

http://localhost:8080/swagger-ui/index.html

🧠 Key Learning Outcomes

Clean layered architecture

JWT security with role-based access

Pagination & search optimization

Cart & order domain modeling

Secure password handling

Real-world REST API design

Payment gateway integration (test)

🎯 Future Enhancements

Product image upload

Order status lifecycle

Wishlist feature

Address management

Payment verification & webhooks

Elasticsearch-based search

👨‍💻 Author

Alok Singh
MCA Student | Java Backend Developer
