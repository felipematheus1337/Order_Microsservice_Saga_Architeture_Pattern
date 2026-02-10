# Order Microservice – Saga Orchestration Pattern

## 📌 Overview
This project demonstrates a **Saga Orchestration Pattern** implementation for a distributed **Order Management System**.  
The main goal is to show how to coordinate multiple microservices using **Kafka-based asynchronous communication**, ensuring **data consistency** across services without relying on distributed transactions.

The solution is designed with **real-world enterprise architecture practices** in mind, focusing on scalability, fault tolerance, and clear separation of responsibilities.

---

## 🧰 Technologies

The stack below represents the core technologies used in this project:

![Technologies](assets/arquitetura.png)

### Tech Stack
- **Java** – Primary language
- **Spring Boot** – Microservices framework
- **Apache Kafka** – Event-driven communication
- **MongoDB** – Order persistence
- **PostgreSQL** – Service-specific relational databases
- **Docker & Docker Compose** – Containerization and local orchestration

---

## 🏗 Architecture

This project follows the **Saga Orchestration** approach, where a dedicated **Orchestrator Service** controls the entire business flow and coordinates all participants.

![Saga Architecture](assets/fluxo.png)

### Key Components

- **Order Service**
  - Entry point of the saga
  - Persists the order
  - Starts and ends the saga lifecycle

- **Saga Orchestrator**
  - Central brain of the saga
  - Publishes commands to participant services
  - Listens to success and failure events
  - Decides the next step or triggers compensations

- **Product Validation Service**
  - Validates product availability and business rules

- **Payment Service**
  - Handles payment authorization and confirmation

- **Inventory Service**
  - Manages stock reservation and rollback

Each service owns its **own database**, following the **Database per Service** pattern.

---

## 🔄 Saga Flow

1. Order Service creates a new order
2. Saga Orchestrator starts the saga
3. Product validation is requested
4. Payment is processed
5. Inventory is reserved
6. If all steps succeed → Saga completes successfully
7. If any step fails → Compensation events are triggered

### Event Types
- **Start / End Events**
- **Success Events**
- **Failure / Compensation Events**

---

## 🚀 Project Status

⚠️ **Development has not started yet**  
This repository currently represents the **architecture design and technical proposal**.

The next steps will include:
- Kafka topic definitions
- Saga event contracts
- Orchestrator state machine
- Compensation logic implementation
- Observability and tracing

---

## 🎯 Goals

- Demonstrate a clean **Saga Orchestration** implementation
- Showcase event-driven microservices with Kafka
- Apply enterprise-grade architectural patterns
- Serve as a reference project for distributed systems design

---

## 📂 Repository Structure (planned)

```
order-service/
orchestrator-service/
payment-service/
product-validation-service/
inventory-service/
docker-compose.yml
```

---

## 📄 License

This project is intended for **educational and portfolio purposes**.

---

💡 *Designed and maintained by Felipe Matheus*