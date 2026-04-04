# 🌟 SkillSwap: Time-Credit Skill Exchange Platform

[![Java 17+](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=java&logoColor=white)](https://www.oracle.com/java/)
[![JavaFX 21](https://img.shields.io/badge/JavaFX-21-blue?style=for-the-badge&logo=javafx&logoColor=white)](https://openjfx.io/)
[![PostgreSQL 16](https://img.shields.io/badge/PostgreSQL-16-336791?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Maven 3.9](https://img.shields.io/badge/Maven-3.9-C71A36?style=for-the-badge&logo=apache-maven&logoColor=white)](https://maven.apache.org/)

SkillSwap is a premium, high-performance **JavaFX Desktop Application** designed to redefine how communities exchange value. By replacing traditional currency with **Time Credits**, SkillSwap empowers people to trade their unique knowledge and skills in a fair, one-hour-for-one-hour ecosystem.

---

## 🚀 Vision: "1 Hour of Anyone's Time = 1 Hour of Everyone's Time"
SkillSwap is built on the philosophy of radical equality in skill exchange. Whether you are teaching Python programming or home-style cooking, the value of your time remains constant, fostering a collaborative and skill-rich community environment.

---

## 🛠️ Advanced Tech Stack

- **Core Engine**: Java 17 SE
- **UI/UX Framework**: **JavaFX 21** with CSS styling and 3D Dashboard rendering
- **Persistence Layer**: **PostgreSQL 16** (26-table normalized schema)
- **Database Driver**: JDBC (PostgreSQL 42.7.x)
- **Build & Dependency Management**: **Apache Maven**
- **Concurrency Model**: Multi-threaded daemon engine for:
  - Real-time Analytics Generation
  - Automated Session Reminders
  - Dynamic Trust Score Updating
  - Intellingent Matching Suggestions

---

## 🏗️ Architectural Overview
The project follows a rigorous **Separation of Concerns (SoC)** using a layered architecture:

- **View Layer (`com.skillswap.exchange.fx`)**: Pure JavaFX views using a custom design system with rich dark aesthetics and smooth micro-animations.
- **Service Layer (`com.skillswap.exchange.service`)**: Orchestrates business logic, validates inputs, and coordinates transaction security across multiple DAOs.
- **DAO Layer (`com.skillswap.exchange.dao`)**: Implements the Data Access Object pattern for safe, efficient PostgreSQL interaction.
- **Model Layer (`com.skillswap.exchange.models`)**: Strongly-typed domain entities with deep inheritance hierarchies (e.g., *Skill -> TechnicalSkill -> PracticalSkill*).
- **Utility Layer (`com.skillswap.exchange.util`)**: Core infrastructure for DB connection pooling, logging, and distance/trust calculations.

---

## 🌈 Key Features & Modules

### 1. ⚛️ 3D Interactive Dashboard
Experience a live visualization of your skills, wallet balance, and community impact. The dashboard uses JavaFX 3D APIs to create a truly immersive native experience.

### 2. 💳 Smart Time-Wallet
A secure credit-tracking system that ensures every hour earned is locked and verifiable. Supports:
- **Transaction History**: Comprehensive auditing with `balance_before` and `balance_after` tracking.
- **Overdraft Protection**: Configurable credit limits based on user Trust Score.
- **Multi-user Transfers**: Instant, peer-to-peer credit shifting.

### 3. 🧠 AI-Driven Skill Matching
The `MatchingService` utilizes a weighted algorithm to connect learners with providers based on:
- **Skill Proficiency Level**
- **Geographic Proximity (Haversine Formula)**
- **Historical Trust Scores**
- **Urgency & Availability**

### 4. ⭐ Transparent Trust System
Every individual in SkillSwap has a dynamic **Trust Score** influenced by:
- **Verified Reviews & Ratings**: Post-session feedback loops.
- **Endorsements**: Validated peer endorsements for specific skills.
- **Completion Rates**: Automated tracking of successful vs. cancelled sessions.
- **Dispute History**: Integrated mediator-led resolution tracking.

---

## 📊 Database Architecture
The PostgreSQL backend manages 26 tables in a highly relational schema, including:
- **Core**: `users`, `time_wallets`, `transactions`.
- **Offerings**: `skill_offerings`, `service_requests`.
- **Activity**: `bookings`, `sessions`, `reviews`.
- **Social**: `skill_circles`, `discussions`, `success_stories`.
- **Trust**: `user_trust_score`, `endorsements`, `badges`.

---

## ⚙️ Getting Started

### Prerequisites
- **JDK 17** or higher
- **PostgreSQL 16**
- **Maven 3.9+**

### 1. Database Initialization
```bash
# Initialize the PostgreSQL Database
psql -U postgres -c "CREATE DATABASE skillswap;"

# Load the comprehensive schema
psql -U postgres -d skillswap -f sql/schema.sql
```

### 2. Configuration
Configure `src/main/resources/config.properties` for your local environment:
```properties
db.url=jdbc:postgresql://localhost:5432/skillswap
db.username=your_username
db.password=your_password
```

### 3. Build and Execution
```bash
# Compile and package dependencies
mvn clean compile

# Launch the JavaFX Application
mvn javafx:run
```

---

## 📝 License
Copyright © 2026 SkillSwap Team. This project is for educational and community development purposes. All rights reserved.

---
*"Sharing skills, building time, enriching lives."*
