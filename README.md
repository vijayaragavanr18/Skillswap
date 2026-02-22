# SkillSwap - Time-Based Skill Exchange Platform

## 📋 Overview
SkillSwap is a Java console application that enables users to exchange skills using **time credits** instead of money. The core philosophy: *"1 hour of anyone's time = 1 hour of everyone's time."*

## 🛠️ Tech Stack
- **Language**: Java SE (no frameworks)
- **Database**: PostgreSQL with JDBC
- **Architecture**: DAO Pattern, Singleton, Service Layer
- **Concurrency**: Multithreaded background tasks

## 📦 Package Structure
```
com.skillswap.exchange/
├── models/        → Domain model classes (User, Skill, Session, etc.)
├── dao/           → Data Access Objects (interfaces + implementations)
├── service/       → Business logic services
├── util/          → Utility classes (DB connection, calculators, logging)
├── enums/         → Enums with business logic
├── exceptions/    → Custom exception classes
├── interfaces/    → Java interfaces for OOP contracts
├── threads/       → Background thread classes
└── main/          → Application entry point with console menu
```

## 🚀 Setup Instructions

### Prerequisites
- Java 17+ (JDK)
- PostgreSQL 14+
- PostgreSQL JDBC Driver (postgresql-42.x.x.jar)

### 1. Database Setup
```bash
# Create the database
psql -U postgres -c "CREATE DATABASE skillswap_db;"

# Run the schema script
psql -U postgres -d skillswap_db -f sql/schema.sql
```

### 2. Configuration
Edit `config.properties` with your PostgreSQL credentials:
```properties
db.url=jdbc:postgresql://localhost:5432/skillswap_db
db.username=postgres
db.password=your_password
```

### 3. Compile & Run
```bash
# Compile (ensure PostgreSQL JDBC driver is in lib/)
javac -cp "lib/*" -d out $(find src -name "*.java")

# Run
java -cp "out:lib/*" com.skillswap.exchange.main.SkillSwapApp
```

## 🎯 Features
- **User Management**: Register, login, profile management
- **Skill Offerings**: Create and browse skill offerings
- **Service Requests**: Post and match learning/service requests
- **Booking System**: Conflict-free session booking with synchronized methods
- **Time Wallet**: Earn and spend time credits with transaction management
- **Trust System**: Trust scores based on ratings, endorsements, completion rate
- **Matching Algorithm**: Intelligent provider-request matching
- **Community**: Skill circles, events, discussions
- **Dispute Resolution**: Mediated dispute handling
- **Background Threads**: Reminders, expiry checks, analytics

## 📊 Database Schema
26 tables including: users, time_wallets, skills, user_skills, skill_offerings,
availability_slots, service_requests, bookings, sessions, transactions, reviews,
endorsements, badges, user_badges, trust_scores, disputes, skill_circles,
circle_members, community_events, event_participants, discussions, success_stories,
notifications, user_analytics, skill_analytics, system_settings.

## 🧪 OOP Concepts Demonstrated
1. **Inheritance** - 4-level hierarchies (User, Skill, Transaction, Exchange)
2. **Polymorphism** - Method overriding & overloading
3. **Abstraction** - Abstract classes & interfaces
4. **Encapsulation** - Private fields with validated getters/setters
5. **Interfaces** - Multiple implementation (Exchangeable, Bookable, Ratable, etc.)
6. **Collections** - HashMap, TreeMap, HashSet, ArrayList, LinkedList, PriorityQueue, TreeSet, Stack, LinkedHashMap
7. **Multithreading** - 5 daemon threads with synchronized methods
8. **Exception Handling** - 8+ custom exceptions, try-with-resources
9. **Enums** - With constructors, fields, and business logic methods
10. **Design Patterns** - Singleton (DBConnection), DAO, Template Method

## 📝 License
Educational project - All rights reserved.
