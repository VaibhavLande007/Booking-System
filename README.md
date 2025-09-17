# Booking System API

A simple REST API for managing bookable resources like meeting rooms, equipment, and vehicles. Users can create reservations and admins can manage everything.

## What it does

- Users can login and book available resources
- Admins can create/edit resources and see all bookings
- Filter bookings by status, price range, and dates
- JWT authentication keeps sessions secure
- All data stored in MySQL database

## Technology Used

- Java 17 with Spring Boot
- Spring Security for authentication
- MySQL for database
- JWT tokens for user sessions
-Postman to Test API

## Getting Started

### What you need first

- Java 17 or newer
- Maven 3.6+
- MySQL 8.0+

### Setting up MySQL

Create a database in MySQL (or it will be created automatically):

```sql
CREATE DATABASE booking_system;
```

Note: The app will create the database automatically if it doesn't exist, so you can just make sure MySQL is running on port 3306.

### Environment Setup

The app is configured to work with these default settings:

```
DB_USERNAME=root
DB_PASSWORD=root
JWT_SECRET=bXktc3VwZXItc3Ryb25nLWp3LXNlY3JldC1rZXktMTIzNDU2Nzg5MA=
```

If your MySQL setup is different, update `src/main/resources/application.properties`

### Running the application

1. Clone this repository
2. Make sure MySQL is running on localhost:3306
3. Update database credentials in `src/main/resources/application.properties` if needed
4. Run: `mvn spring-boot:run`
5. API will be available at: http://localhost:8080


The app will automatically:
- Create the database if it doesn't exist
- Set up all tables
- Create test users and sample data

## Test Users

The app creates these users automatically:

| Username | Password | Role  | What they can do |
|----------|----------|-------|------------------|
| admin    | admin123 | ADMIN | Everything - create resources, see all bookings |
| user     | user123  | USER  | View resources, create own bookings |

## API Endpoints

### Login
`POST /auth/login` - Get your JWT token

### Resources
- `GET /resources` - See all available resources
- `POST /resources` - Create new resource (admin only)
- `PUT /resources/{id}` - Update resource (admin only)
- `DELETE /resources/{id}` - Remove resource (admin only)

### Bookings
- `GET /reservations` - Your bookings (or all if admin)
- `POST /reservations` - Create new booking
- `PUT /reservations/{id}` - Update your booking
- `DELETE /reservations/{id}` - Cancel booking

### Filtering Options

You can filter reservations with these parameters:
- `status` - PENDING, CONFIRMED, or CANCELLED
- `minPrice` & `maxPrice` - Price range
- `page` & `size` - For pagination
- `sort` - Sort by any field

Example: `/reservations?status=CONFIRMED&minPrice=100&page=0&size=10`

## How to use it

### 1. Login first
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "admin123"}'
```

You'll get back a token like this:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "admin",
  "role": "ADMIN"
}
```

### 2. Use the token for other requests
Add this header to all requests: `Authorization: Bearer YOUR_TOKEN_HERE`

### 3. Create a resource (admin only)
```bash
curl -X POST http://localhost:8080/resources \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Meeting Room A",
    "type": "ROOM",
    "description": "Conference room with projector",
    "capacity": 12,
    "active": true
  }'
```

### 4. Make a booking
```bash
curl -X POST http://localhost:8080/reservations \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "resourceId": 1,
    "status": "PENDING",
    "price": 150.00,
    "startTime": "2024-12-01T09:00:00Z",
    "endTime": "2024-12-01T17:00:00Z"
  }'
```

## Project Structure

```
src/main/java/com/vaibhav/booking_system/
├── controller/          # REST endpoints
├── service/            # Business logic
├── repository/         # Database access
├── entity/            # Database tables
├── dto/               # Request/response objects
├── security/          # JWT and authentication
├── config/            # App configuration
```

## Database Setup Details

The application.properties is already configured for local development:

```properties
# Database connection
spring.datasource.url=jdbc:mysql://localhost:3306/booking_system?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA settings
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

# JWT configuration
jwt.secret=bXktc3VwZXItc3Ryb25nLWp3LXNlY3JldC1rZXktMTIzNDU2Nzg5MA=
jwt.expiration=86400000

# Data initialization
spring.sql.init.mode=always
spring.sql.init.data-locations=classpath:data.sql
```

## Sample Data

The app comes with sample data that's automatically loaded:

**Sample Resources:**
- Conference Room A (capacity: 20)
- Company Van (capacity: 8)
- Laptop Dell XPS (capacity: 1)
- Meeting Room B (capacity: 6)


## Common Issues

**Database connection fails**
- Make sure MySQL is running on port 3306
- Check if username is 'root' and password is 'root'
- Or update the credentials in application.properties
- The database will be created automatically

**Token expired**
- Tokens last 24 hours by default
- Login again to get a new token

**Access denied**
- Make sure you're using the right user role
- Check your Authorization header format

