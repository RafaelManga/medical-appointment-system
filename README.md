# Medical Appointment System

A REST API application for managing medical appointments between patients and doctors. The system provides comprehensive functionality for scheduling, rescheduling, and canceling appointments with built-in validation to prevent conflicts and ensure data integrity.

## Features

- **Patient Management**: Register and manage patient information
- **Doctor Management**: Register and manage doctor profiles with specialties
- **Appointment Scheduling**: Book appointments with validation for business hours and availability
- **Appointment Rescheduling**: Modify existing appointments while preventing conflicts
- **Appointment Cancellation**: Cancel appointments as needed
- **Available Time Slots**: View doctor availability for a specific date
- **Upcoming Appointments**: List upcoming appointments for patients or doctors
- **Validation Rules**:
  - No overlapping appointments for doctors
  - Appointments only during business hours (9 AM - 5 PM)
  - Cannot book appointments in the past
  - Unique email addresses for patients and doctors

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **Spring Web**
- **H2 Database** (in-memory for development)
- **PostgreSQL** (optional production database)
- **Maven** (build tool)
- **JUnit 5** (testing framework)
- **Mockito** (mocking framework)
- **Lombok** (reduce boilerplate code)

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## Installation and Running

### 1. Clone or Navigate to the Project Directory

```bash
cd medical-appointment-system
```

### 2. Build the Project

```bash
mvn clean install
```

### 3. Run the Application

#### Option A: Using Maven

```bash
mvn spring-boot:run
```

#### Option B: Using Java

```bash
java -jar target/medical-appointment-system-1.0.0.jar
```

The application will start on `http://localhost:8080`

### 4. Using PostgreSQL (Optional)

To use PostgreSQL instead of H2, update `application.properties` or create `application-postgres.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/medical_appointment_db
spring.datasource.username=your_username
spring.datasource.password=your_password
```

Then run with the postgres profile:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

## API Endpoints

### Patient Endpoints

- `POST /api/patients` - Register a new patient
- `GET /api/patients/{id}` - Get patient by ID
- `GET /api/patients` - Get all patients

### Doctor Endpoints

- `POST /api/doctors` - Register a new doctor
- `GET /api/doctors/{id}` - Get doctor by ID
- `GET /api/doctors` - Get all doctors

### Appointment Endpoints

- `POST /api/appointments` - Book a new appointment
- `PUT /api/appointments/{id}/reschedule` - Reschedule an appointment
- `DELETE /api/appointments/{id}` - Cancel an appointment
- `GET /api/appointments/patient/{patientId}` - Get upcoming appointments for a patient
- `GET /api/appointments/doctor/{doctorId}` - Get upcoming appointments for a doctor
- `GET /api/appointments/available-slots?doctorId={id}&date={YYYY-MM-DD}` - Get available time slots

## API Usage Examples

### Register a Patient

```bash
curl -X POST http://localhost:8080/api/patients \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "phone": "1234567890",
    "dateOfBirth": "1990-01-01",
    "address": "123 Main St"
  }'
```

### Register a Doctor

```bash
curl -X POST http://localhost:8080/api/doctors \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Jane",
    "lastName": "Smith",
    "email": "jane.smith@hospital.com",
    "specialty": "Cardiology",
    "phone": "9876543210"
  }'
```

### Book an Appointment

```bash
curl -X POST http://localhost:8080/api/appointments \
  -H "Content-Type: application/json" \
  -d '{
    "patientId": 1,
    "doctorId": 1,
    "appointmentDateTime": "2025-11-01T10:00:00",
    "durationMinutes": 30,
    "reason": "Regular checkup"
  }'
```

### View Available Time Slots

```bash
curl "http://localhost:8080/api/appointments/available-slots?doctorId=1&date=2025-11-01"
```

### Reschedule an Appointment

```bash
curl -X PUT http://localhost:8080/api/appointments/1/reschedule \
  -H "Content-Type: application/json" \
  -d '{
    "newAppointmentDateTime": "2025-11-01T14:00:00"
  }'
```

### Cancel an Appointment

```bash
curl -X DELETE http://localhost:8080/api/appointments/1
```

### Get Patient Appointments

```bash
curl http://localhost:8080/api/appointments/patient/1
```

### Get Doctor Appointments

```bash
curl http://localhost:8080/api/appointments/doctor/1
```

## Running Tests

### Run All Tests

```bash
mvn test
```

### Run Only Unit Tests

```bash
mvn test -Dtest="*Test"
```

### Run Only Integration Tests

```bash
mvn test -Dtest="*IntegrationTest"
```

### Run Tests with Coverage

```bash
mvn clean test
```

## Database Access

The application uses H2 in-memory database by default. You can access the H2 console at:

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:medicaldb`
- Username: `sa`
- Password: (leave blank)

## Project Structure

```
medical-appointment-system/
├── src/
│   ├── main/
│   │   ├── java/com/medical/appointment/
│   │   │   ├── controller/          # REST controllers
│   │   │   ├── service/             # Business logic
│   │   │   ├── repository/          # Data access layer
│   │   │   ├── model/               # Entity models
│   │   │   ├── dto/                 # Data transfer objects
│   │   │   ├── exception/           # Custom exceptions and handlers
│   │   │   └── MedicalAppointmentApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/medical/appointment/
│           ├── service/             # Unit tests
│           └── controller/          # Integration tests
├── pom.xml
└── README.md
```

## Error Handling

The application provides meaningful error messages for various scenarios:

- `404 NOT FOUND` - Resource not found
- `409 CONFLICT` - Duplicate email or appointment conflict
- `400 BAD REQUEST` - Invalid input or business rule violation
- `500 INTERNAL SERVER ERROR` - Unexpected errors

## Business Rules

1. Appointments can only be scheduled during business hours (9:00 AM - 5:00 PM)
2. Appointments cannot be scheduled in the past
3. A doctor cannot have overlapping appointments
4. Only scheduled appointments can be rescheduled
5. Patient and doctor email addresses must be unique
6. Appointment duration must be at least 15 minutes

## License

This project is created for educational purposes.

