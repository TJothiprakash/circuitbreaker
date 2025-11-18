🚀 Distributed Circuit Breaker System (Spring Boot + Redis)

This repository implements a distributed Circuit Breaker system using Spring Boot, Redis Pub/Sub, and a Health Checker for continuous service monitoring.
The goal is to prevent cascading failures, ensure fault tolerance, and keep the system highly available.

📌 System Overview

This project is built as a monorepo and contains 3 major services:

1️⃣ Profile Service

Microservice running on Port 8081

Exposes /health endpoint

The Circuit Breaker monitors this service continuously.

2️⃣ Post Service

Microservice running on Port 8082

Also exposes /health

Monitored by Circuit Breaker.

3️⃣ Circuit Breaker Service

A dedicated service responsible for:

Continuously checking health of downstream services

Publishing OPEN/CLOSED circuit states to Redis

Acting as a control center to prevent cascading failures

🧠 How the Circuit Breaker Works
🔄 Step 1: Health Checker Runs Every 5 Seconds

HealthChecker tries calling:

http://localhost:{servicePort}/health


For each service in [profile-service, post-service].

🟢 If Service Responds
profile-service:CLOSED


Circuit closes

Traffic flows normally

🔴 If Service Fails or Times Out
profile-service:OPEN


Circuit breaker opens

Calls to service are blocked

User receives fallback response

Avoids cascading failures

📡 Redis Pub/Sub Integration

We use Redis Channel:

circuit-updates

🔸 Publisher (Circuit Breaker Service)

Publishes current state:

post-service:CLOSED
post-service:OPEN

🔸 Subscriber (Circuit Client)

Every microservice includes the CircuitClient library which:

Subscribes to channel

Updates in-memory circuit state immediately

Rejects calls if circuit is OPEN

Ensures zero-latency state sync across services

🔧 Technologies Used
Component	Technology
Circuit Breaker	Spring Boot
Microservices	Spring Boot
Pub/Sub Message Bus	Redis
Scheduling	Spring @Scheduled
REST Calls	RestTemplate
Logging	SLF4J
Architecture	Monorepo
🏗️ Architecture Diagram
┌────────────────────────┐
│ Circuit Breaker Service│
│  - Health Checker      │
│  - Redis Publisher     │
└────────────┬───────────┘
|
▼
┌────────────────┐
│ Redis Channel  │
│ circuit-update │
└───────┬────────┘
|
┌──────────────┴────────────────┬─────────────┐
▼                                ▼             ▼
┌────────────┐                 ┌────────────┐  ┌────────────┐
│ Profile     │                 │ Post        │  │ Any Future  │
│ Service     │                 │ Service     │  │ Service     │
│ CircuitClient│                │ CircuitClient│ │CircuitClient│
└────────────┘                 └────────────┘  └────────────┘

🧪 Testing the System
✔ Step 1: Start Redis
redis-server

✔ Step 2: Check channels
redis-cli
SUBSCRIBE circuit-updates


You will see messages like:

"post-service:CLOSED"
"profile-service:OPEN"

✔ Step 3: Stop a service

Kill profile-service → Circuit opens instantly:

profile-service:OPEN


Start it again → Circuit closes:

profile-service:CLOSED

🛡️ Fault Tolerance Features
✔ Cascade failure prevented

When one service fails → Redis notifies all → Circuit opens → No chain reaction.

✔ Fast user experience

User receives:

"The service is temporarily unavailable. Please try again."

✔ Auto recovery

Once service comes back, circuit closes automatically.

📈 Future Enhancements (Optional)

Add Retry Mechanism

Add Half-Open State

Add Metrics Dashboard

Add Service Auto-Restart (Self-Healing)

Integrate with Kubernetes Liveness/Readiness probes