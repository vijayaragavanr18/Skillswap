# SkillSwap — Time-Based Skill Exchange Platform (JavaFX Edition)

## 📋 Overview
SkillSwap is a high-performance **JavaFX Desktop Application** that enables users to exchange skills using **time credits** instead of money. The core philosophy: *"1 hour of anyone's time = 1 hour of everyone's time."* 

This version has been migrated from a console/web-based structure into a pure, native desktop experience with a modern 3D-accelerated Dashboard.

## 🛠️ Tech Stack
- **Language**: Java 17 (JDK)
- **UI Framework**: **JavaFX 21** (with 3D Dashboard)
- **Build System**: **Apache Maven**
- **Database**: **PostgreSQL 16** with JDBC
- **Architecture**: DAO Pattern, Service Layer, Singleton, Native 3D Rendering
- **Concurrency**: Multithreaded background tasks (reminders, analytics, matching)

## 📦 Project Structure
```
src/main/java/com/skillswap/exchange/
├── fx/            → JavaFX Controllers, Views, and 3D Dashboard
├── dao/           → Data Access Objects (JDBC Implementations)
├── service/       → Business Logic Layer (SQL Aligned)
├── models/        → Domain Entities (User, Skill, Session, etc.)
├── util/          → DB Connection, Valdiation, Logging
├── threads/       → Background Service Threads
└── resources/     → config.properties, assets, and FXML
```

## 🚀 Setup Instructions

### Prerequisites
- **Java 17 or higher**
- **PostgreSQL 14 or higher**
- **Maven** (optional, a temporary version is bundled if not in path)

### 1. Database Setup
```bash
# Create the database
psql -U postgres -c "CREATE DATABASE skillswap;"

# Run the schema script (located in sql/)
psql -U postgres -d skillswap -f sql/schema.sql
```

### 2. Configuration
Edit `src/main/resources/config.properties` with your PostgreSQL credentials:
```properties
db.url=jdbc:postgresql://localhost:5432/skillswap
db.username=vijay
db.password=vijay18
```

### 3. Build & Run
The project uses the `javafx-maven-plugin` for seamless execution:
```bash
# Clean and compile
mvn clean compile

# Launch the Application
mvn javafx:run
```

## 🎯 Key Features
- **3D Dashboard**: Real-time visualization of your skill exchange activity.
- **Time Wallet**: Managed credit system for seamless value exchange.
- **Skill Discovery**: Advanced matching algorithms for finding the right mentors.
- **Community Hub**: Success stories, skill circles, and discussion forums.
- **Trust Score**: Native trust calculation based on real user interactions.

## 📊 Database Schema
The system utilizes a comprehensive **26-table schema** in PostgreSQL, fully synchronized with the DAO layer for persistent storage and auditing.

## 📝 License
Educational project - All rights reserved.
