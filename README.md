# PayWallet – Digital Wallet App

A digital wallet application built with Java and Spring Boot. Users create a wallet with their phone number, add money, send money to other wallets and see their transaction history in a web interface.

## Features
- Create a wallet and open it with a phone number
- Add money to a wallet
- Send money to another wallet by phone number
- Transfers are atomic: the debit, the credit and the history entries all succeed together or not at all
- Protection against overdrafts: insufficient balance is rejected, and optimistic locking blocks two simultaneous payments from overdrawing a wallet
- Transaction history with pagination
- Input validation and clean error messages
- Interactive frontend with an animated balance, pop-ups and toast notifications

## Tech stack
| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot, Spring Web, Spring Data JPA |
| Validation | Jakarta Bean Validation |
| Database | H2 (file based) |
| Build tool | Maven |
| Frontend | HTML, CSS, JavaScript (served by Spring Boot) |

## Screenshots
![Dashboard](screenshots/Dashboard.png)
![Login](screenshots/Login.png)

## Project structure
```
src/main/java/com/aarya/paywallet/
├── controller/   REST endpoints
├── service/      Business logic and transactions
├── repository/   Spring Data JPA repositories
├── model/        Wallet and transaction entities
├── dto/          Request objects with validation
└── exception/    Custom exceptions and global error handler
src/main/resources/static/   Frontend (index.html, style.css, app.js)
```

## API endpoints
| Method | Endpoint | Description |
|---|---|---|
| POST | /api/wallets | Create a wallet |
| GET | /api/wallets/lookup?phone= | Find a wallet by phone number |
| GET | /api/wallets/{id} | Get a wallet |
| POST | /api/wallets/{id}/add-money | Add money |
| POST | /api/wallets/{id}/transfer | Send money to another wallet |
| GET | /api/wallets/{id}/transactions?page=&size= | Transaction history |

## Run locally
Requirements: JDK 21 or newer.

```
git clone https://github.com/aarya-lonkar/paywallet.git
cd paywallet
mvnw spring-boot:run
```
Then open http://localhost:8080.

The H2 database is stored in a local `data` folder, so wallets are kept between restarts.

## What I learned
- Designing a layered Spring Boot application
- Using `@Transactional` to keep money transfers consistent
- Handling concurrent updates with optimistic locking (`@Version`)
- Validating requests and returning consistent error responses
- Connecting a plain JavaScript frontend to a Java REST API

## Known limitations and next steps
- There is no login: anyone who knows a phone number can open that wallet. Planned: PIN or OTP authentication with Spring Security.
- Switch from H2 to MySQL or PostgreSQL
- Idempotency keys so a repeated payment request is charged only once
- API documentation with Swagger and unit tests for the service layer

## Author
**Aarya Lonkar**: B.Tech Computer Engineering student
[GitHub](https://github.com/aarya-lonkar)
