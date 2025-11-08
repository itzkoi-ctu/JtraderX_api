# 🚀 JTraderX – Enterprise Cryptocurrency Trading Platform (Backend)

**Java Spring Boot | MySQL | Stripe | JWT | 2FA | Cloudinary | CoinGecko | SMTP | AI Integration**


JTraderX is an enterprise-grade crypto trading platform backend engineered to support secure user onboarding, portfolio management, real-time trading, automated payments, and external market data integration.

Designed with financial-level robustness, the system follows a clean modular architecture and integrates seamlessly with modern frontend clients (React, Next.js, Flutter).

This repository hosts the server-side implementation, focusing on scalability, reliability, and hardened security for digital asset trading operations.

---

## Tech Stack
![Java](https://img.shields.io/badge/Java-17-blue)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-green)
![MySQL](https://img.shields.io/badge/Database-MySQL-orange)
![Security](https://img.shields.io/badge/Auth-JWT%20%2B%202FA-critical)
![Stripe](https://img.shields.io/badge/Payments-Stripe-blueviolet)
![Cloudinary](https://img.shields.io/badge/Media-Cloudinary-lightgrey)
![License](https://img.shields.io/badge/License-MIT-yellow)
### **Backend**
- Java 17  
- Spring Boot 3.x (Web, Security, Data JPA, Validation, Mail)  
- Hibernate ORM  
- Jackson JSON  
- ModelMapper  

### **Database**
- MySQL 8  
- Optimized relational schema  
- Future-ready for Flyway migrations  

### **External Integrations**
- **Stripe** - Payments & Checkout  
- **Cloudinary** - Avatar/Media Storage  
- **CoinGecko** - Market Data  
- **Gmail SMTP** - OTP & Notifications  
- **Gemini AI** - Function Calling Chatbot  

### **DevOps**
- Maven  
- Git & GitHub  
- Docker-Ready Structure  
- Environment-based configuration (.env + application.yml)

---

## Table of Contents

- [System Overview](#system-overview)
- [Core Features](#core-features)
- [Use Case Model](#use-case-model)
- [System Architecture](#system-architecture-high-level)
- [Backend Components](#backend-components)
- [External API Integrations](#external-api-integrations)
- [User Classes](#user-classes--characteristics)
- [Database Schema](#database-schema)
- [Environment Setup](#environment-setup)
- [Build & Run](#build--run)
- [Security](#security)
- [Project Structure](#project-structure)
- [Developer Role](#developer-role--contributions)
- [License](#license)

---

## System Overview

JTraderX is built as a next-generation trading ecosystem, focusing on:

- High-performance order execution  
- Secure authentication with 2FA and OTP  
- Portfolio & wallet management  
- Real-time market analytics  
- Seamless checkout/payment workflows  
- Integrated AI assistant (Gemini) for user support  
- Administrative tools for user management & security auditing  

The backend regulates user actions, orchestrates transactions, interacts with third-party services, and enforces enterprise-level safety controls.

---

## Core Features

### 1. User Account & Security  
- Secure registration/login/logout  
- JWT access & refresh token lifecycle  
- Email-based 2FA (OTP)  
- Password recovery with verification tokens  
- Update profile (email, password, phone, avatar)  
- Role-based access control (USER, ADMIN)  
- Activity and security audit logging  

### 2. Trading & Wallet  
- Real-time wallet overview  
- Buy/Sell order placement  
- Deposit & Withdraw flows  
- Credit transfer between wallets  
- Stripe checkout integration  
- Watchlist (favorite assets)  
- Portfolio performance tracking  

### 3. Market Data & Analytics  
- Real-time coin charts  
- Market movement summaries  
- Historical price tracking  
- Sorting/filtering by price, rank, percentage change  

### 4. Admin Panel  
- Manage user verification & 2FA  
- Review audit logs  
- Approve withdrawals  
- Modify roles, account status  
- System-level monitoring  

### 5. AI Chatbot Assistant (Gemini)  
- Platform usage guidance  
- Market summaries  
- Onboarding assistance  
- Step-by-step trade/deposit help  

---

## Use Case Model

![Use Case Diagram](assets/usecase.png)

---

## System Architecture (High Level)

```
┌─────────────────────────────────────────┐
│  Frontend (React/Next.js/Flutter)       │
│  REST API + JSON Communication          │
└──────────────┬──────────────────────────┘
               │
               ▼
┌──────────────────────────────────────────┐
│  Backend (Spring Boot)                   │
│  ├── Authentication & Authorization      │
│  ├── Wallet Management                   │
│  ├── Trading Engine                      │
│  ├── Payment Processing                  │
│  ├── Market Data Integration             │
│  ├── AI Assistant                        │
│  └── Admin Panel                         │
└──────────────┬───────────────────────────┘
               │
     ┌─────────┼─────────┐
     │         │         │
     ▼         ▼         ▼
┌─────────┐ ┌──────────┐ ┌──────────────┐
│  MySQL  │ │  Stripe  │ │  Cloudinary  │
└─────────┘ └──────────┘ └──────────────┘
     │         │         │
     └─────────┼─────────┘
               │
     ┌─────────┼─────────┐
     ▼         ▼         ▼
┌──────────┐ ┌─────────┐ ┌────────────┐
│CoinGecko │ │   SMTP  │ │ Gemini AI  │
└──────────┘ └─────────┘ └────────────┘
```

---

## Backend Components

### 1. Web Server  
Handles HTTP REST requests, authentication, validation, and business logic orchestration.

### 2. Database Layer  
MySQL relational schema covering users, assets, orders, wallet, audit logs, and verification.

### 3. Cloud Services  
- **Cloudinary** - Media upload & management  
- **Gmail SMTP** - Email notifications  
- **Stripe** - Payment processing  

### 4. Communication Protocol
- **Frontend → Backend**: REST API (JSON)  
- **Backend → External APIs**: Secure service-to-service calls  

---

## External API Integrations

### 1. CoinGecko API
- Real-time market prices  
- Historical chart data  
- Asset metadata & rankings  

### 2. Stripe API
- Checkout session creation  
- Payment intent processing  
- Webhook event handling  

### 3. Gmail SMTP
- OTP delivery  
- Security alerts  
- Transaction confirmations  

### 4. Gemini AI API
- Intelligent chatbot support  
- Market analysis & Q&A  
- User onboarding assistance  

---

## User Classes & Characteristics

### 1. Retail Traders
- Active crypto traders  
- Require real-time data & security  
- Portfolio management focus  

### 2. System Administrators
- Manage user accounts  
- Review security audit logs  
- Approve withdrawal requests  
- Monitor platform health  

### 3. Guest Visitors
- Browse market data  
- Limited feature access  
- Explore platform capabilities  

---

## Database Schema

![Database ERD](assets/db_final.png)

**Core Tables:**
- `users` - User accounts & credentials  
- `wallet` - User wallet balances  
- `orders` - Trading orders  
- `order_items` - Order line items  
- `transactions` - Transaction history  
- `verification_code` - Email verification  
- `two_factor_auth` - 2FA settings  
- `audit_log` - Security audit trail  
- `payment_order` - Stripe payment records  
- `watchlist` - User favorite assets  

---

## Environment Setup

### 1. Create `.env` file in project root (same level as `pom.xml`)

```properties
# Application
SPRING_APPLICATION_NAME=trading-platform
SERVER_PORT=8888

# Database
DB_URL=jdbc:mysql://localhost:3306/tradingplatform?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
DB_USERNAME=root
DB_PASSWORD=root

# Email (Gmail SMTP)
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=your_app_password

# Stripe
STRIPE_API_KEY=sk_test_your_stripe_key

# Razorpay (Optional)
RAZORPAY_API_KEY=your_razorpay_key
RAZORPAY_API_SECRET=your_razorpay_secret

# API Configuration
API_PREFIX=/api/v1
APP_USE_SECURE_COOKIE=false

# JWT Authentication
AUTH_ACCESS_EXP=2592000000
AUTH_REFRESH_EXP=2592000000
AUTH_JWT_SECRET=your_jwt_secret_key_here

# Gemini AI
GEMINI_API_KEY=your_gemini_api_key

# CoinGecko
COINGECKO_API_URL=https://api.coingecko.com/api/v3/coins/

# Cloudinary
CLOUDINARY_CLOUD_NAME=your_cloud_name
CLOUDINARY_API_KEY=your_cloudinary_key
CLOUDINARY_API_SECRET=your_cloudinary_secret
```

### 2. Update `application.yml` in `src/main/resources/`

```yaml
spring:
  config:
    import: optional:file:.env[.properties]

  application:
    name: ${SPRING_APPLICATION_NAME}

  datasource:
    url: ${DB_URL}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    driver-class-name: com.mysql.cj.jdbc.Driver

  jpa:
    hibernate:
      ddl-auto: update
    open-in-view: false
    show-sql: true

  mail:
    host: ${MAIL_HOST}
    port: ${MAIL_PORT}
    username: ${MAIL_USERNAME}
    password: ${MAIL_PASSWORD}
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: true

server:
  port: ${SERVER_PORT}

stripe:
  api:
    key: ${STRIPE_API_KEY}

razorpay:
  api:
    key: ${RAZORPAY_API_KEY}
    secret: ${RAZORPAY_API_SECRET}

api:
  prefix: ${API_PREFIX}

app:
  useSecureCookie: ${APP_USE_SECURE_COOKIE}

auth:
  token:
    accessExpirationInMils: ${AUTH_ACCESS_EXP}
    refreshExpirationInMils: ${AUTH_REFRESH_EXP}
    jwtSecret: ${AUTH_JWT_SECRET}

cloudinary:
  cloud_name: ${CLOUDINARY_CLOUD_NAME}
  api_key: ${CLOUDINARY_API_KEY}
  api_secret: ${CLOUDINARY_API_SECRET}
```

### 3. Create `.gitignore` entry

```gitignore
# Environment files
.env
.env.local
.env.production
```

---

## Build & Run

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- Active internet connection (for external APIs)

### Development Mode

```bash
# Install dependencies
mvn clean install

# Run application
mvn spring-boot:run
```

### Production Mode

```bash
# Build JAR
mvn clean package -DskipTests

# Run JAR
java -jar target/trading-platform-1.0.0.jar
```

### Access the API

```
Base URL: http://localhost:8888/api/v1
```

**Example Endpoints:**
- `POST /auth/register` - User registration
- `POST /auth/login` - User login
- `GET /coins` - Get market data
- `POST /wallet/deposit` - Deposit funds
- `POST /orders` - Place order

---

## Security

### Implemented Security Measures

**Authentication & Authorization:**
- JWT Access & Refresh Tokens - Stateless authentication  
- BCrypt Password Hashing - Secure password storage  
- 2FA (Email OTP) - Two-factor authentication  
- Role-based Authorization - USER/ADMIN permissions  

**Data Protection:**
- Input Validation & Sanitization - Prevent injection attacks  
- Suspicious Activity Detection - Fraud prevention  
- Audit Logging - Critical action tracking  
- CORS Configuration - Cross-origin security  
- Rate Limiting - API abuse prevention  

### Security Best Practices

⚠️ **Never commit `.env` file to Git**  
⚠️ **Use strong JWT secrets (min 256-bit)**  
⚠️ **Enable HTTPS in production**  
⚠️ **Regular dependency updates**  
⚠️ **Database backup strategy**  

---

## Project Structure

```
trading-platform/
├── src/
│   └── main/
│       ├── java/com/jtraderx/
│       │   ├── controller/       # REST API endpoints
│       │   ├── service/          # Business logic
│       │   ├── repository/       # Database access
│       │   ├── security/         # Auth & authorization
│       │   ├── dto/              # Data transfer objects
│       │   ├── config/           # Spring configurations
│       │   ├── model/            # Entity models
│       │   ├── exception/        # Exception handling
│       │   └── util/             # Helper utilities
│       └── resources/
│           ├── application.yml   # Main config file
│           └── static/           # Static resources
├── docs/                         # Documentation & diagrams
├── .env                          # Environment variables (gitignored)
├── .gitignore
├── pom.xml                       # Maven dependencies
└── README.md
```

---

## Developer Role & Contributions

### Backend Developer (Lead Contributor)

**Core Responsibilities:**

- Designed & optimized complete MySQL database schema  
- Implemented authentication system (JWT + Refresh Token + OTP)  
- Developed full trading engine (orders, matching, transactions)  
- Built wallet & credit transfer system  
- Integrated Stripe, Cloudinary, CoinGecko, Gmail SMTP  
- Created REST APIs consumed by frontend (React/Next.js/Flutter)  
- Engineered audit logging & admin security layers  
- Ensured performance, scalability, and service reliability  
- Documented architecture and API specifications  

---

## API Documentation

For detailed API documentation, visit:

```
http://localhost:8888/swagger-ui.html
```

*(Requires Swagger/OpenAPI dependency)*

---

## Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add AmazingFeature'`)
4. Push to branch (`git push origin feature/AmazingFeature`)
5. Open Pull Request

---

## License

This project is licensed under the **MIT License**.

---

## Contact

**Project Maintainer:** Long Nguyen  
**Email:** longnguyen0397042@gmail.com  
**GitHub:** [@izkoi-ctu](https://github.com/itzkoi-ctu)

---

## Acknowledgments

- Spring Boot Team
- CoinGecko API
- Stripe Payment Platform
- Cloudinary Media Management
- Google Gemini AI

---

**⭐ If you find this project helpful, please consider giving it a star!**