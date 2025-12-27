# Secret Santa Backend - Setup and API Documentation

## 🎅 Project Overview
A Spring Boot backend application for a Secret Santa gift exchange platform with PostgreSQL database.

## ✨ Features
- **User Authentication**: JWT-based authentication and authorization
- **User Profiles**: Personalized user profiles with profile pictures
- **Group Management**: Create and join groups using invite codes
- **Secret Santa Assignment**: Automated assignment algorithm ensuring everyone gets a unique recipient
- **Wishlist Management**: Users can create wishlists with pictures
- **Gift Management**: Users can list gifts they want to exchange
- **Gift Exchange System**: Propose and accept gift exchanges between users

## 🛠️ Technologies Used
- **Framework**: Spring Boot 3.2.1
- **Language**: Java 17
- **Database**: PostgreSQL
- **Security**: Spring Security + JWT
- **ORM**: Spring Data JPA / Hibernate
- **Build Tool**: Maven
- **File Upload**: MultipartFile support

## 📋 Prerequisites
1. **Java 17** or higher installed
2. **PostgreSQL** installed and running
3. **Maven** installed
4. **IDE** (IntelliJ IDEA, Eclipse, or VS Code)

## 🚀 Setup Instructions

### 1. PostgreSQL Database Setup

#### Option A: Create database manually
```sql
-- Open PostgreSQL command line or pgAdmin
CREATE DATABASE secretsanta;
```

#### Option B: Run the SQL script
```bash
# Navigate to database directory
cd database

# Run the init script
psql -U postgres -f init.sql
```

### 2. Configure Database Connection
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/secretsanta
spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD_HERE
```

### 3. Build and Run the Application

#### Using Maven Command Line:
```bash
# Clean and install dependencies
mvn clean install

# Run the application
mvn spring-boot:run
```

#### Using IDE:
- Open the project in your IDE
- Run the `SecretSantaApplication` main class

The application will start on **http://localhost:8080**

### 4. Create Upload Directory
The application needs a directory for file uploads:
```bash
# Windows
mkdir uploads

# Linux/Mac
mkdir -p uploads
```

## 📡 API Endpoints

### Authentication APIs

#### Register User
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "password123",
  "fullName": "John Doe",
  "phoneNumber": "1234567890",
  "address": "123 Main St"
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "usernameOrEmail": "johndoe",
  "password": "password123"
}
```

### User Profile APIs

#### Get Current User Profile
```http
GET /api/users/me
Authorization: Bearer {token}
```

#### Update Profile
```http
PUT /api/users/profile/{userId}
Authorization: Bearer {token}
Content-Type: application/json

{
  "fullName": "John Updated",
  "phoneNumber": "9876543210",
  "bio": "Secret Santa enthusiast!"
}
```

#### Upload Profile Picture
```http
POST /api/users/profile/upload-picture
Authorization: Bearer {token}
Content-Type: multipart/form-data

file: [binary file]
```

### Group Management APIs

#### Create Group
```http
POST /api/groups
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "Office Secret Santa 2025",
  "description": "Annual office gift exchange",
  "eventDate": "2025-12-25T00:00:00",
  "maxGiftValue": 50.00
}
```

#### Join Group
```http
POST /api/groups/join/{inviteCode}
Authorization: Bearer {token}
```

#### Get My Groups
```http
GET /api/groups
Authorization: Bearer {token}
```

#### Get Group Details
```http
GET /api/groups/{groupId}
Authorization: Bearer {token}
```

### Secret Santa Assignment APIs

#### Create Assignments (Admin Only)
```http
POST /api/assignments/group/{groupId}/create
Authorization: Bearer {token}
```

#### Get My Assignment
```http
GET /api/assignments/group/{groupId}/my-assignment
Authorization: Bearer {token}
```

#### Get All Assignments (Admin Only)
```http
GET /api/assignments/group/{groupId}/all
Authorization: Bearer {token}
```

### Wishlist APIs

#### Add Wishlist Item
```http
POST /api/wishlist
Authorization: Bearer {token}
Content-Type: application/json

{
  "userId": 1,
  "groupId": 1,
  "title": "Bluetooth Headphones",
  "description": "Noise-cancelling preferred",
  "category": "Electronics",
  "estimatedPrice": 45.99,
  "priority": 5,
  "imageUrl": "/uploads/image.jpg"
}
```

#### Upload Wishlist Image
```http
POST /api/wishlist/upload-image
Authorization: Bearer {token}
Content-Type: multipart/form-data

file: [binary file]
```

#### Get User's Wishlist
```http
GET /api/wishlist/user/{userId}
Authorization: Bearer {token}
```

#### Get User's Wishlist for Specific Group
```http
GET /api/wishlist/user/{userId}/group/{groupId}
Authorization: Bearer {token}
```

### Gift APIs

#### Add Gift
```http
POST /api/gifts
Authorization: Bearer {token}
Content-Type: application/json

{
  "userId": 1,
  "groupId": 1,
  "title": "Vintage Book",
  "description": "Classic literature collection",
  "category": "Books",
  "estimatedValue": 30.00,
  "condition": "Like New",
  "imageUrl": "/uploads/image.jpg"
}
```

#### Get Available Gifts in Group
```http
GET /api/gifts/group/{groupId}/available
Authorization: Bearer {token}
```

### Gift Exchange APIs

#### Propose Exchange
```http
POST /api/exchanges/propose?groupId=1&receiverId=2&proposedGiftId=5&desiredWishlistItemId=3&message=Would love to exchange!
Authorization: Bearer {token}
```

#### Respond to Exchange
```http
POST /api/exchanges/{exchangeId}/respond?accept=true
Authorization: Bearer {token}
```

#### Get Pending Exchanges
```http
GET /api/exchanges/pending
Authorization: Bearer {token}
```

#### Get My Proposed Exchanges
```http
GET /api/exchanges/proposed
Authorization: Bearer {token}
```

## 🔒 Security
- All endpoints except `/api/auth/**` require JWT authentication
- Add the JWT token in the Authorization header: `Bearer {your-token}`
- Tokens expire after 24 hours (configurable in application.properties)

## 📁 Project Structure
```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/secretsanta/
│   │   │   ├── config/          # Configuration classes
│   │   │   ├── controller/      # REST Controllers
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   ├── entity/          # JPA Entities
│   │   │   ├── repository/      # Spring Data Repositories
│   │   │   ├── security/        # Security & JWT classes
│   │   │   ├── service/         # Business logic
│   │   │   └── SecretSantaApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/                    # Test classes
├── database/
│   └── init.sql                 # Database initialization script
├── uploads/                     # File upload directory
└── pom.xml                      # Maven configuration
```

## 🎯 Key Features Explained

### Secret Santa Assignment Algorithm
- Uses a circular shuffle algorithm
- Ensures each member gets exactly one person to gift
- No one is assigned to themselves
- All assignments created simultaneously
- Admin-only operation

### Gift Exchange System
- Users can propose exchanges between their gifts and others' wishlist items
- Recipient can accept or reject proposals
- Supports mutual agreement before exchange
- Tracks exchange status (PENDING, ACCEPTED, REJECTED, COMPLETED)

## 🐛 Troubleshooting

### Database Connection Issues
- Ensure PostgreSQL is running: `pg_ctl status`
- Verify database exists: `psql -U postgres -l`
- Check credentials in application.properties

### Port Already in Use
- Change port in application.properties: `server.port=8081`

### File Upload Issues
- Ensure uploads directory exists and has write permissions
- Check `file.upload-dir` property in application.properties

## 🧪 Testing the API
Use tools like:
- **Postman**: Import the endpoints and test
- **cURL**: Command-line testing
- **Thunder Client** (VS Code extension)

### Example cURL Request:
```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123",
    "fullName": "Test User"
  }'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "usernameOrEmail": "testuser",
    "password": "password123"
  }'
```

## 📝 Next Steps
1. **Frontend Development**: Create React/Angular/Vue frontend
2. **Email Notifications**: Add email service for invites and assignments
3. **Real-time Updates**: Implement WebSocket for live notifications
4. **Admin Dashboard**: Create admin panel for monitoring
5. **Testing**: Add comprehensive unit and integration tests

## 📄 License
This project is for educational purposes.

## 👥 Contributing
Feel free to submit issues and enhancement requests!

---
**Happy Secret Santa Gift Exchanging! 🎁🎅**
