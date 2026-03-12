# Users REST API

A RESTful API for user management built with Java 17, Spring Boot 3.5.11, and Maven 3.9.

---

## Prerequisites

The following tools must be installed before running the application:

| Tool | Version |
|---|---|
| JDK | 17 |
| Maven | 3.6.3 or later |
| Docker (optional) | 27.x or later |

---

## Running the Application

### Option 1 — Maven

**1. Build the project**
```bash
mvn clean install -DskipTests
```

**2. Start the application**
```bash
mvn spring-boot:run
```

**3. Verify the application is running**
```
http://localhost:8080/swagger-ui/index.html
```

---

### Option 2 — Docker

**1. Build the image**
```bash
docker build -t usersapi:1.0 .
```

**2. Run the container**
```bash
docker run -p 8080:8080 usersapi:1.0
```

**3. Verify the application is running**
```
http://localhost:8080/swagger-ui/index.html
```

---

## Authentication

All endpoints except `/login` require a valid JWT token.

### Step 1 — Obtain a token

```http
POST http://localhost:8080/login
Content-Type: application/json

{
  "taxId": "AARR990101XXX",
  "password": "7c4a8d09ca3762af61e59520943dc26494f8941b"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "taxId": "AARR990101XXX",
  "name": "user1"
}
```

### Step 2 — Include the token in every request

```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

---

## API Endpoints

### GET /users
Returns all users. Accepts optional `sortedBy` or `filter` query parameters.

**Get all users (no parameters):**
```http
GET http://localhost:8080/users
Authorization: Bearer {{token}}
```

**Sort by attribute:**
```http
GET http://localhost:8080/users?sortedBy=name
Authorization: Bearer {{token}}
```

Accepted `sortedBy` values: `email`, `id`, `name`, `phone`, `tax_id`, `created_at`

**Filter users:**
```http
GET http://localhost:8080/users?filter=name+co+user
Authorization: Bearer {{token}}
```

Filter format: `attribute+operator+value`

| Operator | Description | Example |
|---|---|---|
| `co` | contains | `name+co+user` |
| `eq` | equals | `tax_id+eq+AARR990101XXX` |
| `sw` | starts with | `email+sw+user` |
| `ew` | ends with | `email+ew+mail.com` |

---

### POST /users
Creates a new user. Requires a valid RFC tax ID and AndresFormat phone number.

```http
POST http://localhost:8080/users
Authorization: Bearer {{token}}
Content-Type: application/json

{
  "email": "user4@mail.com",
  "name": "user4",
  "phone": "+1 5555555558",
  "password": "newpassword123",
  "taxId": "DDRR990101XXX",
  "addresses": [
    {
      "id": 1,
      "name": "workaddress",
      "street": "street No. 7",
      "countryCode": "US"
    }
  ]
}
```

**Validations applied:**
- `email` — valid email format required
- `phone` — exactly 10 digits, optional country code (AndresFormat)
- `taxId` — valid RFC format: `[A-Z&Ñ]{3,4}[0-9]{6}[A-Z0-9]{3}`
- `taxId` — must be unique across all users

---

### PATCH /users/{id}
Updates one or more attributes of an existing user by ID.

```http
PATCH http://localhost:8080/users/{id}
Authorization: Bearer {{token}}
Content-Type: application/json

{
  "name": "updatedName"
}
```

Accepted fields: `email`, `name`, `phone`, `password`, `tax_id`

---

### DELETE /users/{id}
Removes a user from the system by ID.

```http
DELETE http://localhost:8080/users/{id}
Authorization: Bearer {{token}}
```

---

## Default Users

The application initializes with the following 3 users available for testing:

| Name | Email | Tax ID | Password |
|---|---|---|---|
| user1 | user1@mail.com | AARR990101XXX | 7c4a8d09ca3762af61e59520943dc26494f8941b |
| user2 | user2@mail.com | BBRR990101XXX | 7c4a8d09ca3762af61e59520943dc26494f8941b |
| user3 | user3@mail.com | CCRR990101XXX | 7c4a8d09ca3762af61e59520943dc26494f8941b |

> Passwords are stored using AES256 encryption and are never exposed in API responses.

---

## Postman Collection

A Postman collection is included in the root of the project: `UsersAPI.postman_collection.json`

**Import steps:**
1. Open Postman
2. Click **Import** and select `UsersAPI.postman_collection.json`
3. Create an environment named `Users API Local` with the following variables:

| Variable | Value |
|---|---|
| `base_url` | `http://localhost:8080` |
| `token` | *(auto-filled after Login request)* |

4. Execute the **Login** request first to populate the token automatically
5. All subsequent requests will use the token via `{{token}}`

---

## Running Tests

```bash
mvn test
```

Expected output:
```
Tests run: 24, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```