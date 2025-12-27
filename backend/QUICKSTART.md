# Secret Santa Backend - Quick Start Guide

## Prerequisites
- Java 17+
- PostgreSQL installed
- Maven

## Setup Steps

### 1. Setup PostgreSQL Database
```bash
# Login to PostgreSQL
psql -U postgres

# Create database
CREATE DATABASE secretsanta;

# Exit
\q
```

### 2. Configure Application
Edit `src/main/resources/application.properties` and update:
```properties
spring.datasource.password=YOUR_POSTGRES_PASSWORD
```

### 3. Create Uploads Directory
```bash
mkdir uploads
```

### 4. Run Application
```bash
mvn clean install
mvn spring-boot:run
```

The application will start at: **http://localhost:8080**

## Quick Test
```bash
# Register a user
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"john","email":"john@test.com","password":"pass123","fullName":"John Doe"}'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"usernameOrEmail":"john","password":"pass123"}'
```

## API Documentation
See [README.md](README.md) for complete API documentation.

## Key Endpoints
- `/api/auth/register` - Register new user
- `/api/auth/login` - User login
- `/api/groups` - Create/join groups
- `/api/assignments/group/{id}/create` - Create Secret Santa assignments
- `/api/wishlist` - Manage wishlist
- `/api/gifts` - Manage gifts
- `/api/exchanges` - Gift exchange proposals

## Workflow
1. Users register and login
2. Admin creates a group (receives invite code)
3. Members join using invite code
4. Members add wishlist items and gifts
5. Admin creates Secret Santa assignments
6. Members can see their assigned person
7. Members propose gift exchanges
8. Recipients accept/reject exchanges
