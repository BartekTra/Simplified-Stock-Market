# Stock Market Simulator

A simplified stock market simulation built with **Spring Boot 4.0.6** (Java 21), deployed as a highly available service behind an Nginx load balancer with a shared PostgreSQL database.

## Architecture

```
   PostgreSQL (Shared Database) ->
   App 1 + App 2 ->
   Nginx (acts as load balancer) ->
   localhost:XXXX
```

Two identical Spring Boot instances run behind Nginx. If one instance is killed with POST /chaos, 
Docker automatically restarts it while Nginx routes traffic to the surviving instance.

## Prerequisites

Docker (with Docker Compose)

No other dependencies are required. The application is built inside Docker.

## Quick Start

### Linux / macOS

```bash
./start.sh 8080
```

### Windows

```cmd
start.bat 8080
```

Replace `8080` with any port you want the application to be available on.

The application will be accessible at `http://localhost:<PORT>`.

### Manual Start

```bash
PORT=8080 docker compose up --build -d
```

### Stop

```bash
docker compose down -v
```

## API Reference

### Bank Operations

#### GET /stocks
Returns the current state of the bank (available stocks).

```bash
curl http://localhost:8080/stocks
```
```json
{"stocks": [{"name": "AAPL", "quantity": 100}, {"name": "GOOG", "quantity": 50}]}
```

#### POST /stocks
Sets the state of the bank. Replaces all stock quantities.

```bash
curl -X POST http://localhost:8080/stocks \
  -H "Content-Type: application/json" \
  -d '{"stocks": [{"name": "AAPL", "quantity": 100}, {"name": "GOOG", "quantity": 50}]}'
```

### Wallet Operations

#### POST /wallets/{wallet_id}/stocks/{stock_name}
Buy or sell a single unit of stock. Creates the wallet implicitly if it doesn't exist.

```bash
# Buy
curl -X POST http://localhost:8080/wallets/alice/stocks/AAPL \
  -H "Content-Type: application/json" \
  -d '{"type": "buy" | "sell"}'

```
returns status code:

200 if -> trade executed successfully

400 if -> insufficient stock (bank has 0 on buy or wallet has 0 on sell)

404 if -> stock doesn't exist in the bank

#### GET /wallets/{wallet_id}
Returns the current state of a wallet.

```bash
curl http://localhost:8080/wallets/alice
```
```json
{"id": "alice", "stocks": [{"name": "AAPL", "quantity": 5}]}
```

#### GET /wallets/{wallet_id}/stocks/{stock_name}
Returns the quantity of a specific stock in a wallet (single integer).

```bash
curl http://localhost:8080/wallets/alice/stocks/AAPL
```
```
5
```

### Audit Log

#### GET /log
Returns the full audit log of successful wallet operations, in order of occurrence.

```bash
curl http://localhost:8080/log
```
```json
{"log": [{"type": "buy", "wallet_id": "alice", "stock_name": "AAPL"}, {"type": "sell", "wallet_id": "bob", "stock_name": "GOOG"}]}
```

### Chaos Testing

#### POST /chaos
Kills the instance serving this request. Docker restarts it automatically; the other instance continues serving requests.

```bash
curl -X POST http://localhost:8080/chaos
```

## Technology Stack

Language -> Java 21

Framework -> Spring Boot 4.0.6

Database -> PostgreSQL 17

ORM -> Spring Data JPA + Hibernate

Migrations -> Flyway

Load Balancer -> Nginx

Containerization -> Docker + Docker Compose

Build -> Maven

## Concurrency & Data Integrity

The application runs as 2 instances against a shared database. Race conditions are prevented through:

- Pessimistic write locks (`SELECT ... FOR UPDATE`) on bank stock rows during all trade operations
- Pessimistic write locks on wallet stock rows during sell operations (prevents double-spend)
- REPEATABLE_READ transaction isolation on trade operations
- SERIALIZABLE transaction isolation on bank state reset (`POST /stocks`)
- Consistent lock ordering (bank → wallet) to prevent deadlocks
- Atomic transactions — audit log entries are written within the same transaction as quantity changes
- Database CHECK constraints — `bank_stocks.quantity >= 0` as a safety net

## Platform Support

The Docker images used (eclipse-temurin, postgres:alpine, nginx:alpine) all support:

linux/amd64 (Intel/AMD x64)

linux/arm64 (Apple Silicon, ARM servers)

Works on Linux, macOS and Windows (with Docker Desktop).
