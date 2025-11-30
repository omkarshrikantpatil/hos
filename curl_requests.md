# Auth API

## Register User
curl -X POST http://localhost:8081/auth/register \
-H "Content-Type: application/json" \
-d '{
    "fullName": "John Doe",
    "email": "john@hospital.com",
    "password": "password123",
    "phone": "1234567890",
    "role": ["admin"],
    "department": "IT"
}'

## Login
curl -X POST http://localhost:8081/auth/login \
-H "Content-Type: application/json" \
-d '{
    "email": "john@hospital.com",
    "password": "password123"
}'

# User API (Requires Token)
# Replace <TOKEN> with the access token from login response

## Get All Users
curl -X GET http://localhost:8081/users \
-H "Authorization: Bearer <TOKEN>"

## Get User by ID
curl -X GET http://localhost:8081/users/{id} \
-H "Authorization: Bearer <TOKEN>"

# Department API

## Create Department
curl -X POST http://localhost:8081/departments \
-H "Authorization: Bearer <TOKEN>" \
-H "Content-Type: application/json" \
-d '{
    "name": "Cardiology",
    "description": "Heart related treatments"
}'

## Get All Departments
curl -X GET http://localhost:8081/departments \
-H "Authorization: Bearer <TOKEN>"
