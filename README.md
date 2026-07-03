# Auction Platform Backend

A real-time Auction Platform Backend built using **Spring Boot, Spring Data JPA, Hibernate, PostgreSQL, and Spring WebSocket**. The application allows users to create auctions, place live bids, automatically determine the highest bidder, broadcast bid updates in real time, and maintain complete bid history while ensuring thread-safe bid processing.

---

# Features

## User Management

* Register Users
* View Registered Users

## Auction Management

* Create Auctions
* Start Auction
* End Auction
* Live Auction Status

## Live Bidding

* Place Bids
* Highest Bid Tracking
* Automatic Current Price Update
* Real-Time Bid Broadcasting

## Winner Selection

* Automatic Highest Bidder Selection
* Winning Amount
* Winner Tracking

## Bid History

* Complete Bid History
* Bid Timestamp
* Bid Amount
* Bidder Information

---

# Tech Stack

## Backend

* Java 17
* Spring Boot 3
* Spring Data JPA
* Hibernate

## Real-Time Communication

* Spring WebSocket
* STOMP
* SimpMessagingTemplate

## Database

* PostgreSQL

## Concurrency

* `synchronized`
* `@Transactional`

## Utilities

* Lombok
* Validation

## Build Tool

* Maven

---

# Project Structure

```text
src/main/java/com/auction
│
├── controller
│   ├── UserController.java
│   ├── AuctionController.java
│   └── BidController.java
│
├── dto
│   ├── UserRequest.java
│   ├── AuctionRequest.java
│   └── BidRequest.java
│
├── entity
│   ├── User.java
│   ├── Auction.java
│   ├── Bid.java
│   └── AuctionStatus.java
│
├── repository
│   ├── UserRepository.java
│   ├── AuctionRepository.java
│   └── BidRepository.java
│
├── service
│   ├── UserService.java
│   ├── AuctionService.java
│   └── BidService.java
│
├── config
│   └── WebSocketConfig.java
│
└── AuctionPlatformApplication.java
```

---

# Database Design

## users

| Column | Type             |
| ------ | ---------------- |
| id     | BIGINT           |
| name   | VARCHAR          |
| email  | VARCHAR (Unique) |

---

## auctions

| Column         | Type          |
| -------------- | ------------- |
| id             | BIGINT        |
| title          | VARCHAR       |
| description    | VARCHAR(2000) |
| starting_price | NUMERIC       |
| current_price  | NUMERIC       |
| status         | VARCHAR       |
| start_time     | TIMESTAMP     |
| end_time       | TIMESTAMP     |
| winner_id      | BIGINT        |

---

## bids

| Column     | Type      |
| ---------- | --------- |
| id         | BIGINT    |
| amount     | NUMERIC   |
| bid_time   | TIMESTAMP |
| auction_id | BIGINT    |
| user_id    | BIGINT    |

---

# Entity Relationship

```text
User
 │
 └──────── Bid
               │
Auction ───────┘
      │
      └──────── Winner (User)
```

---

# Auction Status

```text
CREATED

LIVE

ENDED
```

---

# API Endpoints

## User APIs

### Create User

```http
POST /api/users
```

Request

```json
{
  "name":"Aman",
  "email":"aman@gmail.com"
}
```

---

### Get All Users

```http
GET /api/users
```

---

## Auction APIs

### Create Auction

```http
POST /api/auctions
```

Request

```json
{
  "title":"iPhone 16 Pro",
  "description":"256 GB Titanium",
  "startingPrice":80000
}
```

---

### Start Auction

```http
PUT /api/auctions/{id}/start
```

Example

```http
PUT /api/auctions/1/start
```

---

### End Auction

```http
PUT /api/auctions/{id}/end
```

Example

```http
PUT /api/auctions/1/end
```

---

### Get All Auctions

```http
GET /api/auctions
```

---

## Bid APIs

### Place Bid

```http
POST /api/bids
```

Request

```json
{
  "userId":2,
  "auctionId":1,
  "amount":85000
}
```

---

### Get Bid History

```http
GET /api/bids/{auctionId}
```

Example

```http
GET /api/bids/1
```

---

# Business Workflow

```text
Register Users
       │
Create Auction
       │
Auction Created
       │
Start Auction
       │
Status = LIVE
       │
Users Place Bids
       │
Current Price Updated
       │
Winner Updated
       │
Broadcast Bid
       │
End Auction
       │
Winner Declared
```

---

# Real-Time Architecture

```text
REST Client
      │
      ▼
BidController
      │
      ▼
BidService
      │
      ▼
PostgreSQL
      │
      ▼
SimpMessagingTemplate
      │
      ▼
WebSocket Broker
      │
      ▼
Subscribed Clients
```

---

# WebSocket Configuration

## Endpoint

```text
/ws-auction
```

---

## Subscribe Topic

```text
/topic/auction/{auctionId}
```

Example

```text
/topic/auction/1
```

---

## Broadcast Logic

Whenever a new highest bid is placed:

```java
messagingTemplate.convertAndSend(
        "/topic/auction/" + auction.getId(),
        savedBid);
```

All subscribed clients instantly receive the latest bid.

---

# Concurrency Handling

The bidding service uses:

```java
@Transactional
public synchronized Bid placeBid(...)
```

This ensures:

* Only one thread processes a bid at a time.
* Race conditions are avoided.
* Highest bid remains consistent.
* Winner is updated correctly.

---

# Concurrency Workflow

```text
User A
   │
   ▼
Place Bid
   │
   ▼
Lock Method
   │
Update Highest Bid
   │
Save Database
   │
Broadcast
   │
Unlock
   │
──────────────
User B Executes
```

---

# Winner Selection Logic

```text
Current Price = ₹80,000

↓

Bid = ₹81,000

↓

Current Price Updated

↓

Winner = Aman

↓

Next Bid = ₹83,000

↓

Winner = Rahul
```

---

# PostgreSQL Configuration

## Create Database

```sql
CREATE DATABASE auction_platform;
```

---

## application.properties

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/auction_platform
spring.datasource.username=postgres
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

server.port=8080
```

---

# Running the Application

## Build

### Windows

```powershell
.\mvnw.cmd clean install
```

### Linux/macOS

```bash
./mvnw clean install
```

---

## Run

### Windows

```powershell
.\mvnw.cmd spring-boot:run
```

### Linux/macOS

```bash
./mvnw spring-boot:run
```

---

# WebSocket Testing

Connect using a STOMP-compatible client.

Endpoint:

```text
ws://localhost:8080/ws-auction
```

Subscribe:

```text
/topic/auction/1
```

Place bids using the REST API.

Every successful bid is automatically broadcast to all connected WebSocket clients.

---

# Sample PostgreSQL Data

## User

```sql
INSERT INTO users(name,email)
VALUES
('Aman','aman@gmail.com'),
('Rahul','rahul@gmail.com');
```

---

## Auction

```sql
INSERT INTO auctions(
title,
description,
starting_price,
current_price,
status
)
VALUES
(
'iPhone 16 Pro',
'256 GB Titanium',
80000,
80000,
'LIVE'
);
```

---

## Bid

```sql
INSERT INTO bids(
amount,
bid_time,
auction_id,
user_id
)
VALUES
(
81000,
NOW(),
1,
1
);
```

---

# Verification Queries

```sql
SELECT * FROM users;

SELECT * FROM auctions;

SELECT * FROM bids;
```

---

# Suggested GitHub Screenshots

```text
01-create-user.png
02-create-auction.png
03-start-auction.png
04-place-first-bid.png
05-place-second-bid.png
06-bid-history.png
07-end-auction.png
08-users-table.png
09-auctions-table.png
10-bids-table.png
11-websocket-connection.png
12-live-bid-broadcast.png
13-concurrency-test.png
```

---

# Skills Demonstrated

* Spring Boot REST APIs
* PostgreSQL
* Spring Data JPA
* Hibernate ORM
* Spring WebSocket
* STOMP Messaging
* SimpMessagingTemplate
* Real-Time Broadcasting
* Concurrency Handling
* `synchronized`
* `@Transactional`
* DTO Pattern
* Repository Pattern
* Service Layer Architecture
* Event-Driven Backend Design
* Maven

---

# What I Learned

* Real-Time Communication with WebSocket
* STOMP Messaging Protocol
* Live Event Broadcasting
* Auction Lifecycle Management
* Highest Bid Tracking
* Automatic Winner Selection
* Thread-Safe Programming
* Race Condition Prevention
* Enterprise REST Architecture
* Event-Driven System Design

---

# Future Enhancements

* JWT Authentication & Authorization
* Auction Countdown Timer
* Automatic Auction Closing Scheduler
* Reserve Price Support
* Bid Increment Rules
* Notifications via Email/SMS
* Redis Pub/Sub for Distributed Broadcasting
* Optimistic Locking with `@Version`
* Swagger/OpenAPI Documentation
* Docker & Kubernetes Deployment

---

# Author

**Aman**

**Java Backend Developer**

Spring Boot | PostgreSQL | Hibernate | Spring WebSocket | STOMP | Concurrency | Real-Time Systems | REST APIs | Event-Driven Architecture
