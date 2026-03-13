# Energy Management System (EMS)
**Distributed Systems – Assignment 3**

## Overview

This project implements a **distributed Energy Management System (EMS)** using a **microservices architecture**, developed across Assignments **A1, A2, and A3**.

The system supports:
- Secure authentication and authorization (JWT)
- User and device management
- Asynchronous telemetry ingestion using RabbitMQ
- Load-balanced monitoring with multiple replicas
- Real-time overconsumption notifications
- Customer support chat via WebSockets
- Deployment using **Docker Swarm** and **Traefik**

---

## Architecture Summary

### Core Services
- **Authorization Service** – credentials, JWT issuance, ForwardAuth
- **User Management Service** – user profiles
- **Device Management Service** – devices and assignments
- **Monitoring Service** – aggregation and overconsumption detection
- **Load Balancer Service** – distributes telemetry to monitoring replicas
- **WebSocket Service** – real-time chat and notifications
- **Customer Support Service** – rule-based + AI-driven chat
- **Data Simulator** – generates energy telemetry

### Infrastructure
- **RabbitMQ** – asynchronous messaging
- **PostgreSQL** – database per service
- **Traefik** – reverse proxy and API gateway
- **Docker Swarm** – orchestration and replication

---

## Technologies Used

- Java 17, Spring Boot 3
- Spring Data JPA, Spring AMQP
- RabbitMQ, PostgreSQL 16
- WebSockets (STOMP + SockJS)
- Docker & Docker Swarm
- Traefik v3
- React + Vite

---

## Project Structure

```
A3/
├── authorization_microservice/
├── user_management_microservice/
├── device_management_microservice/
├── monitoring_microservice/
├── load_balancer_microservice/
├── websocket_microservice/
├── customer_support_microservice/
├── data_simulator_microservice/
└── deployments/
    ├── docker-compose.yml
    └── docker-stack.yml
```

---

## Deployment (Docker Swarm)

### 1. Build Images

From the project root:

```bash
docker build -t ems/authorization-service ./authorization_microservice
docker build -t ems/user-service ./user_management_microservice
docker build -t ems/device-service ./device_management_microservice
docker build -t ems/monitoring-service ./monitoring_microservice
docker build -t ems/load-balancer-service ./load_balancer_microservice
docker build -t ems/customer-support-service ./customer_support_microservice
docker build -t ems/websocket-service ./websocket_microservice
docker build -t ems/data-simulator ./data_simulator_microservice
```

### 2. Initialize Swarm

```bash
docker swarm init
```

### 3. Create Networks

```bash
docker network create --driver overlay backend_net
docker network create --driver overlay traefik_net
```

### 4. Deploy Stack

```bash
cd deployments
docker stack deploy -c docker-stack.yml ems
```

### 5. Verify

```bash
docker stack services ems
```

---

## Access

| Component | URL |
|---------|-----|
| Frontend | http://localhost:5173 |
| Traefik | http://localhost:8088 |
| API | http://localhost/api |
| RabbitMQ | http://localhost:15672 |
| WebSocket | ws://localhost/ws |

RabbitMQ credentials:
```
user: app
pass: app
```

---

## Notes on Swarm

- `depends_on` is not supported in Docker Swarm
- Container healthchecks were removed to avoid restart loops
- Services retry connections internally
- Images are built locally (single-node Swarm)

---

## Assignment Coverage

- **A1**: REST services, JWT, reverse proxy
- **A2**: RabbitMQ messaging, simulator, monitoring
- **A3**: WebSockets, chat, notifications, load balancing

---

## Author

**Mariana-Ionela Muntian**  
Distributed Systems – UTCN  
2025–2026
