# License Management System - Technical Documentation

## Table of Contents
1. [System Overview](#system-overview)
2. [Architecture](#architecture)
3. [Domain Model](#domain-model)
4. [Backend Components](#backend-components)
5. [Frontend Components](#frontend-components)
6. [Authentication & Authorization](#authentication--authorization)
7. [API Endpoints](#api-endpoints)
8. [Business Logic](#business-logic)
9. [Data Flow](#data-flow)
10. [Deployment](#deployment)

---

## System Overview

The License Management System is a full-stack web application designed to manage telecommunications and radio station licenses. It tracks license information, calculates expiry dates, manages fees, and provides reporting capabilities.

### Key Features
- **License Management**: Create, read, update, and delete licenses (CTL and PRSL types)
- **Role-Based Access Control**: Three user roles with different permissions
  - ADMIN: Full access to all features
  - ANALYST: Can view and edit licenses
  - VIEWER: Read-only access
- **Fee Management**: Adjust application fees by percentage
- **Expiry Tracking**: Automatic calculation of years before expiry
- **License Comparison**: Compare two licenses to identify differences
- **Geospatial Visualization**: View license locations on an interactive map
- **Reporting**: Export license data in PDF, DOCX, CSV, and XLSX formats
- **Email Notifications**: Scheduled reminders for licenses expiring soon (6, 3, and 1 month before expiry)

### Technology Stack

#### Backend
- **Framework**: Spring Boot 3.2.1
- **Language**: Java 17
- **Database**: PostgreSQL 15
- **ORM**: Hibernate/JPA
- **Authentication**: JWT (JSON Web Tokens)
- **Security**: Spring Security with BCrypt password encoding
- **Database Migration**: Flyway
- **API Documentation**: Swagger/OpenAPI 3
- **Report Generation**:
  - OpenPDF (PDF)
  - Apache POI (Excel, Word)
  - Apache Commons CSV (CSV)

#### Frontend
- **Framework**: React 18 with TypeScript
- **Build Tool**: Vite
- **Styling**: Tailwind CSS
- **Routing**: React Router v6
- **State Management**: React Context API + Jotai (for complex state)
- **HTTP Client**: Axios
- **Maps**: React Leaflet (OpenStreetMap)
- **Icons**: Heroicons

#### Infrastructure
- **Containerization**: Docker & Docker Compose
- **Web Server**: Apache Tomcat (embedded in Spring Boot)
- **Ports**:
  - Backend: 8080
  - Frontend: 3000
  - Database: 5432

---

## Architecture

### System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                         Browser                              │
│                     (React Frontend)                         │
└──────────────────────┬──────────────────────────────────────┘
                       │ HTTP/REST API
                       │ (JWT Token)
┌──────────────────────▼──────────────────────────────────────┐
│                   Spring Boot Backend                        │
│  ┌────────────────────────────────────────────────────────┐ │
│  │               Security Layer                            │ │
│  │  - JWT Authentication Filter                           │ │
│  │  - Role-based Authorization                            │ │
│  └────────────────────────────────────────────────────────┘ │
│  ┌────────────────────────────────────────────────────────┐ │
│  │               Controller Layer                          │ │
│  │  - AuthController                                       │ │
│  │  - LicenseController                                    │ │
│  │  - ReportController                                     │ │
│  └────────────────────────────────────────────────────────┘ │
│  ┌────────────────────────────────────────────────────────┐ │
│  │               Service Layer                             │ │
│  │  - LicenseService                                       │ │
│  │  - ReportingService                                     │ │
│  │  - EmailNotificationService                            │ │
│  │  - JwtService                                          │ │
│  └────────────────────────────────────────────────────────┘ │
│  ┌────────────────────────────────────────────────────────┐ │
│  │               Repository Layer                          │ │
│  │  - LicenseRepository                                    │ │
│  │  - UserRepository                                       │ │
│  └────────────────────────────────────────────────────────┘ │
└──────────────────────┬──────────────────────────────────────┘
                       │ JDBC
┌──────────────────────▼──────────────────────────────────────┐
│                   PostgreSQL Database                        │
│  - licenses (Single Table Inheritance)                      │
│  - users                                                     │
│  - user_roles                                                │
└─────────────────────────────────────────────────────────────┘
```

### Layer Responsibilities

1. **Presentation Layer (Controllers)**
   - Handle HTTP requests/responses
   - Input validation
   - DTO conversion
   - HTTP status codes

2. **Business Logic Layer (Services)**
   - Core business rules
   - Transaction management
   - Complex calculations
   - External service integration

3. **Data Access Layer (Repositories)**
   - Database queries
   - Entity persistence
   - Data retrieval

4. **Domain Layer (Entities)**
   - Business objects
   - Domain logic
   - Validation rules

---

## Domain Model

### Entity Hierarchy

The system uses **Single Table Inheritance** for license types:

```
License (Abstract)
├── CTL (Cellular Telecommunications License)
└── PRSL (Public Radio Station License)
```

### License Entity (Abstract Base Class)

**Table**: `licenses`

| Field | Type | Description |
|-------|------|-------------|
| id | Long | Primary key (auto-generated) |
| license_type | String | Discriminator column (CTL/PRSL) |
| companyName | String | Company name |
| issueDate | LocalDate | Date license was issued |
| gpsCoordinates | String | Format: "latitude,longitude" |
| email | String | Contact email |
| applicationFee | BigDecimal | Application fee amount |
| licenseFee | BigDecimal | License fee amount |
| validityPeriodYears | Integer | License validity in years |
| annualFrequencyFee | BigDecimal | Annual frequency fee |
| annualContribution | BigDecimal | Annual USF contribution |

**Business Methods**:
- `yearsBeforeExpiry()`: Calculates years until license expires
- `adjustApplicationFee(percentage)`: Adjusts fee by given percentage

### CTL (Cellular Telecommunications License)

**Discriminator Value**: "CTL"

**Default Values**:
- Validity Period: 15 years (fixed)
- Application Fee: $800
- License Fee: $100,000,000
- Annual Frequency Fee: $0
- Annual USF Contribution: $3,000

### PRSL (Public Radio Station License)

**Discriminator Value**: "PRSL"

**Default Values**:
- Validity Period: Variable (5-10 years)
- Application Fee: $350
- License Fee: $2,000,000
- Annual Frequency Fee: $2,000
- Annual USF Contribution: $0

### User Entity

**Table**: `users`

| Field | Type | Description |
|-------|------|-------------|
| id | Long | Primary key |
| username | String | Unique username |
| password | String | BCrypt encrypted password |
| enabled | Boolean | Account status |
| roles | Set<String> | User roles (ADMIN, ANALYST, VIEWER) |

---

## Backend Components

### 1. Controllers

#### AuthController
- **Path**: `/api/auth`
- **Purpose**: User authentication
- **Endpoints**:
  - `POST /login`: Authenticate user and return JWT token

#### LicenseController
- **Path**: `/api/licenses`
- **Purpose**: License CRUD operations
- **Endpoints**:
  - `GET /`: List all licenses (with optional filters)
  - `GET /{id}`: Get license by ID
  - `POST /`: Create new license (ADMIN/ANALYST)
  - `PUT /{id}`: Update license (ADMIN/ANALYST)
  - `DELETE /{id}`: Delete license (ADMIN)
  - `POST /{id}/adjust-fee`: Adjust application fee (ADMIN/ANALYST)
  - `GET /{id}/years-before-expiry`: Get years until expiry
  - `GET /{idA}/compare/{idB}`: Compare two licenses
  - `GET /company-locations`: Get all license locations

#### ReportController
- **Path**: `/api/reports`
- **Purpose**: Generate and download reports
- **Endpoints**:
  - `GET /licenses/pdf`: Generate PDF report
  - `GET /licenses/docx`: Generate Word document
  - `GET /licenses/csv`: Generate CSV file
  - `GET /licenses/xlsx`: Generate Excel file

### 2. Services

#### LicenseService
**Responsibilities**:
- License CRUD operations
- Business logic for fee adjustment
- Expiry calculations
- License comparison
- Filtering and searching

**Key Methods**:
```java
LicenseDTO createLicense(LicenseDTO dto)
LicenseDTO updateLicense(Long id, LicenseDTO dto)
void deleteLicense(Long id)
LicenseDTO getLicense(Long id)
List<LicenseDTO> getAllLicenses(String type, String companyName, Boolean expiringSoon)
LicenseDTO adjustApplicationFee(Long id, double percentage)
int getYearsBeforeExpiry(Long id)
ComparisonResponse compareLicenses(Long idA, Long idB)
List<CompanyLocationDTO> getCompanyLocations()
```

#### ReportingService
**Responsibilities**:
- Generate reports in multiple formats
- Data formatting and styling
- File generation

**Key Methods**:
```java
byte[] generatePdfReport(List<License> licenses)
byte[] generateDocxReport(List<License> licenses)
byte[] generateCsvReport(List<License> licenses)
byte[] generateXlsxReport(List<License> licenses)
```

#### EmailNotificationService
**Responsibilities**:
- Scheduled email notifications
- Send expiry reminders

**Configuration**:
- Runs daily at 9 AM (configurable via cron)
- Sends emails for licenses expiring in 6, 3, or 1 month

**Key Methods**:
```java
@Scheduled(cron = "0 0 9 * * *")
void sendExpiryNotifications()
void sendExpiryEmail(License license, LocalDate expiryDate)
```

#### JwtService
**Responsibilities**:
- JWT token generation
- Token validation
- Extract user information from token

**Key Methods**:
```java
String generateToken(UserDetails userDetails)
String extractUsername(String token)
boolean isTokenValid(String token, UserDetails userDetails)
```

### 3. Security Configuration

#### SecurityConfig
**Features**:
- JWT-based authentication
- Stateless sessions
- CORS configuration
- BCrypt password encoding
- Role-based authorization

**Permit All Endpoints**:
- `/api/auth/**`
- `/swagger-ui/**`
- `/v3/api-docs/**`

**Protected Endpoints**:
- All other endpoints require authentication

#### JwtAuthenticationFilter
**Purpose**: Intercept requests and validate JWT tokens

**Flow**:
1. Extract JWT from Authorization header
2. Validate token
3. Load user details
4. Set authentication in SecurityContext

---

## Frontend Components

### Page Components

#### 1. Login (`/login`)
**Purpose**: User authentication
**Features**:
- Username/password form
- JWT token storage
- Display demo credentials
- Error handling

#### 2. Dashboard (`/`)
**Purpose**: System overview
**Features**:
- Statistics cards (total licenses, expiring soon, by type)
- Quick actions (add license, view map, generate reports)
- Recent activity

#### 3. Licenses (`/licenses`)
**Purpose**: List and manage licenses
**Features**:
- Tabular display of all licenses
- Filtering by type, company name, expiring soon
- Create new license
- Delete license (ADMIN/ANALYST)
- View license details

#### 4. LicenseDetail (`/licenses/:id` or `/licenses/new`)
**Purpose**: View, create, or edit license
**Modes**:
- **View Mode**: Display license details (all users)
- **Edit Mode**: Edit existing license (ADMIN/ANALYST)
- **Create Mode**: Create new license (ADMIN/ANALYST)

**Features**:
- Form for all license fields
- Adjust application fee
- Compare with another license
- View expiry information

#### 5. Reports (`/reports`)
**Purpose**: Generate and download reports
**Features**:
- Select report format (PDF, DOCX, CSV, XLSX)
- Filter by license type
- Filter by expiring soon
- Download report

#### 6. MapView (`/map`)
**Purpose**: Visualize license locations
**Features**:
- Interactive map with markers
- Popup with license details
- Filter by license type
- Zoom and pan

### State Management

#### AuthContext
**Purpose**: Global authentication state
**Provides**:
- `token`: JWT token
- `user`: Current user info
- `login(token, user)`: Login action
- `logout()`: Logout action
- `hasRole(role)`: Check user role

### Services (Frontend)

#### API Service (`services/api.ts`)
**Purpose**: Centralized API calls
**Features**:
- Axios interceptors for JWT token
- Error handling
- Base URL configuration

**Services**:
- `authService`: Authentication
- `licenseService`: License operations
- `reportService`: Report generation

---

## Authentication & Authorization

### Authentication Flow

1. **Login**:
   ```
   User -> Login Form -> POST /api/auth/login
   -> Backend validates credentials
   -> Generate JWT token
   -> Return {token, username, roles}
   -> Store token in localStorage
   -> Redirect to dashboard
   ```

2. **Subsequent Requests**:
   ```
   Frontend -> Add Authorization: Bearer {token}
   -> JwtAuthenticationFilter intercepts
   -> Validate token
   -> Extract user info
   -> Set SecurityContext
   -> Process request
   ```

3. **Logout**:
   ```
   User clicks logout
   -> Clear token from localStorage
   -> Clear user state
   -> Redirect to login
   ```

### Authorization Levels

| Role | Permissions |
|------|-------------|
| ADMIN | Full access: Create, Read, Update, Delete licenses |
| ANALYST | Read and Update licenses |
| VIEWER | Read-only access |

### Password Security

- Passwords stored using BCrypt (work factor: 10)
- Demo password: `password123`
- Hash: `$2b$10$dE3zxxDFM9WQssnQYN2T0ut/MaiGxjkZhOcTZUCVWrwFRnvUz72o.`

---

## API Endpoints

### Authentication

#### POST /api/auth/login
**Request**:
```json
{
  "username": "admin",
  "password": "password123"
}
```

**Response**:
```json
{
  "token": "eyJhbGc...",
  "username": "admin",
  "roles": ["ADMIN", "ANALYST", "VIEWER"]
}
```

### Licenses

#### GET /api/licenses
**Query Parameters**:
- `type`: CTL or PRSL
- `companyName`: Filter by company name (partial match)
- `expiringSoon`: true to get licenses expiring within 1 year

**Response**:
```json
[
  {
    "id": 1,
    "type": "CTL",
    "companyName": "TelecomGlobal Inc.",
    "issueDate": "2020-01-15",
    "gpsCoordinates": "40.7128,-74.0060",
    "email": "licensing@telecomglobal.com",
    "applicationFee": 800.00,
    "licenseFee": 100000000.00,
    "validityPeriodYears": 15,
    "annualFrequencyFee": 0.00,
    "annualContribution": 3000.00,
    "yearsBeforeExpiry": 10
  }
]
```

#### POST /api/licenses
**Authorization**: ADMIN or ANALYST
**Request**:
```json
{
  "type": "CTL",
  "companyName": "New Telecom Co.",
  "issueDate": "2024-01-01",
  "gpsCoordinates": "34.0522,-118.2437",
  "email": "contact@newtelecom.com",
  "applicationFee": 800.00,
  "licenseFee": 100000000.00,
  "validityPeriodYears": 15,
  "annualFrequencyFee": 0.00,
  "annualContribution": 3000.00
}
```

#### PUT /api/licenses/{id}
**Authorization**: ADMIN or ANALYST
**Request**: Same as POST

#### DELETE /api/licenses/{id}
**Authorization**: ADMIN only

#### POST /api/licenses/{id}/adjust-fee?percentage={value}
**Authorization**: ADMIN or ANALYST
**Response**: Updated license

#### GET /api/licenses/{idA}/compare/{idB}
**Response**:
```json
{
  "equal": false,
  "differences": {
    "companyName": ["Company A", "Company B"],
    "licenseFee": [100000000, 2000000]
  }
}
```

### Reports

#### GET /api/reports/licenses/pdf
**Query Parameters**: Same as GET /api/licenses
**Response**: PDF file (Content-Type: application/pdf)

#### GET /api/reports/licenses/docx
**Response**: Word document (Content-Type: application/vnd.openxmlformats-officedocument.wordprocessingml.document)

#### GET /api/reports/licenses/csv
**Response**: CSV file (Content-Type: text/csv)

#### GET /api/reports/licenses/xlsx
**Response**: Excel file (Content-Type: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet)

---

## Business Logic

### 1. Years Before Expiry Calculation

```java
public int yearsBeforeExpiry() {
    LocalDate expiryDate = issueDate.plusYears(validityPeriodYears);
    long yearsBetween = ChronoUnit.YEARS.between(LocalDate.now(), expiryDate);
    return Math.max(0, (int) yearsBetween);
}
```

**Logic**:
1. Calculate expiry date: issue date + validity period
2. Calculate difference between now and expiry date
3. Return 0 if already expired

### 2. Application Fee Adjustment

```java
public void adjustApplicationFee(double percentage) {
    BigDecimal multiplier = BigDecimal.ONE.add(
        BigDecimal.valueOf(percentage).divide(BigDecimal.valueOf(100))
    );
    this.applicationFee = this.applicationFee.multiply(multiplier);
}
```

**Example**:
- Current fee: $800
- Adjustment: +10%
- New fee: $800 × 1.10 = $880

### 3. License Comparison

Compares all fields between two licenses and returns:
- `equal`: boolean indicating if licenses are identical
- `differences`: Map of field names to [valueA, valueB] arrays

### 4. Email Notifications

**Schedule**: Daily at 9 AM
**Logic**:
1. Query all licenses
2. Calculate expiry date for each
3. Check if expiry date is in 6, 3, or 1 month
4. Send email if condition is met

**Email Template**:
```
Subject: License Expiry Notification - CTL

Dear Company Name,

This is a notification that your CTL license will expire on 2025-01-15.

License Details:
- License ID: 1
- Company: Company Name
- Issue Date: 2020-01-15
- Expiry Date: 2025-01-15
- Years Before Expiry: 0

Please ensure you renew your license before the expiry date.

Best regards,
Regulator Licensing Department
```

---

## Data Flow

### Create License Flow

```
1. User fills form in frontend
   ↓
2. Frontend validates input
   ↓
3. POST /api/licenses with license data
   ↓
4. JwtAuthenticationFilter validates token
   ↓
5. SecurityConfig checks user has ADMIN/ANALYST role
   ↓
6. LicenseController receives request
   ↓
7. Controller validates @Valid DTO
   ↓
8. LicenseService.createLicense(dto)
   ↓
9. LicenseMapper converts DTO to Entity
   ↓
10. LicenseRepository.save(entity)
    ↓
11. JPA/Hibernate inserts to database
    ↓
12. LicenseMapper converts Entity to DTO
    ↓
13. Return DTO to Controller
    ↓
14. Controller returns 200 OK with DTO
    ↓
15. Frontend receives response
    ↓
16. Navigate to licenses list
```

### Generate Report Flow

```
1. User selects format and clicks download
   ↓
2. GET /api/reports/licenses/{format}?filters
   ↓
3. ReportController receives request
   ↓
4. LicenseService.getAllLicenses(filters)
   ↓
5. ReportingService.generate{Format}Report(licenses)
   ↓
6. Generate document with styling
   ↓
7. Return byte[] to Controller
   ↓
8. Controller sets headers:
   - Content-Type
   - Content-Disposition: attachment
   ↓
9. Return ResponseEntity with byte[]
   ↓
10. Browser downloads file
```

---

## Deployment

### Using Docker Compose

**Prerequisites**:
- Docker
- Docker Compose

**Start Application**:
```bash
cd /Users/langton/Work/Allan
docker compose up -d
```

**Services**:
- Backend: http://localhost:8080
- Frontend: http://localhost:3000
- Swagger UI: http://localhost:8080/swagger-ui.html
- Database: localhost:5432

**Stop Application**:
```bash
docker compose down
```

**Reset Database**:
```bash
docker compose down -v
docker compose up -d
```

### Environment Variables

#### Backend (application.yml)
- `DB_HOST`: Database host (default: localhost)
- `DB_PORT`: Database port (default: 5432)
- `DB_NAME`: Database name (default: license_db)
- `DB_USERNAME`: Database username (default: postgres)
- `DB_PASSWORD`: Database password (default: postgres)
- `JWT_SECRET`: JWT signing key
- `JWT_EXPIRATION`: Token expiration time (default: 24 hours)
- `EMAIL_ENABLED`: Enable email notifications (default: false)
- `MAIL_HOST`: SMTP host (default: smtp.gmail.com)
- `MAIL_PORT`: SMTP port (default: 587)
- `MAIL_USERNAME`: SMTP username
- `MAIL_PASSWORD`: SMTP password

#### Frontend (Vite)
- `VITE_API_URL`: Backend API URL (default: http://localhost:8080)

### Database Schema

**Tables**:
1. `licenses` - Stores all license information (single table inheritance)
2. `users` - User accounts
3. `user_roles` - User roles (many-to-many with users)
4. `flyway_schema_history` - Database migration tracking

**Migrations**:
- `V1__create_tables.sql`: Creates initial schema
- `V2__seed_data.sql`: Inserts demo users and licenses

---

## Demo Credentials

### Users

| Username | Password | Roles | Description |
|----------|----------|-------|-------------|
| admin | password123 | ADMIN, ANALYST, VIEWER | Full system access |
| analyst | password123 | ANALYST, VIEWER | Can edit licenses |
| viewer | password123 | VIEWER | Read-only access |

### Sample Licenses

The system comes pre-loaded with 5 sample licenses:
- 3 CTL licenses
- 2 PRSL licenses

Located in various cities worldwide with realistic data.

---

## Error Handling

### Backend

**Exception Handling**:
- Runtime exceptions return 500 Internal Server Error
- Validation errors return 400 Bad Request
- Authentication errors return 401 Unauthorized
- Authorization errors return 403 Forbidden
- Not found errors return 404 Not Found

**Example**:
```java
@ExceptionHandler(RuntimeException.class)
public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException ex) {
    return ResponseEntity
        .status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(new ErrorResponse(ex.getMessage()));
}
```

### Frontend

**Error Handling**:
- Network errors: Display alert with error message
- 401 errors: Redirect to login
- Form validation: Display inline error messages
- Toast notifications for success/error

---

## Performance Considerations

### Backend
- **Connection Pooling**: HikariCP for database connections
- **Lazy Loading**: JPA entities use lazy loading for relationships
- **Pagination**: Implement pagination for large license lists
- **Caching**: Consider Redis for frequently accessed data
- **Indexing**: Database indexes on frequently queried columns

### Frontend
- **Code Splitting**: React Router lazy loading
- **Memoization**: Use React.memo for expensive components
- **Virtual Scrolling**: For large lists (consider react-window)
- **Image Optimization**: Compress and lazy load images
- **Bundle Size**: Minimize and tree-shake dependencies

---

## Security Best Practices

1. **Password Storage**: BCrypt with work factor 10
2. **JWT Secrets**: Use strong, randomly generated secrets
3. **HTTPS**: Use HTTPS in production
4. **CORS**: Configure allowed origins
5. **Input Validation**: Validate all user input
6. **SQL Injection**: JPA prevents SQL injection
7. **XSS Protection**: React escapes output by default
8. **CSRF**: Not needed for stateless JWT authentication
9. **Rate Limiting**: Consider adding rate limiting
10. **Audit Logging**: Log important actions

---

## Testing

### Backend Testing

**Unit Tests**:
- Test service layer logic
- Mock repositories
- Use JUnit 5 and Mockito

**Integration Tests**:
- Test REST endpoints
- Use @SpringBootTest
- Test database interactions

**Example**:
```java
@Test
void testCreateLicense() {
    LicenseDTO dto = new CTLDTO();
    // ... set properties

    LicenseDTO result = licenseService.createLicense(dto);

    assertNotNull(result.getId());
    assertEquals("CTL", result.getType());
}
```

### Frontend Testing

**Component Tests**:
- Test React components
- Use React Testing Library
- Mock API calls

**E2E Tests**:
- Test user flows
- Use Playwright or Cypress
- Test authentication, CRUD operations

---

## Future Enhancements

1. **Advanced Filtering**: More filter options in license list
2. **Audit Trail**: Track all changes to licenses
3. **Document Upload**: Attach documents to licenses
4. **Advanced Reporting**: Custom report builder
5. **Notifications**: In-app notifications
6. **Multi-tenancy**: Support multiple organizations
7. **API Rate Limiting**: Protect against abuse
8. **Two-Factor Authentication**: Enhanced security
9. **Mobile App**: Native mobile applications
10. **Analytics Dashboard**: Usage statistics and insights

---

## Troubleshooting

### Common Issues

1. **Login fails with "Invalid credentials"**
   - Verify password hash is correct in database
   - Check BCrypt configuration
   - Verify user exists and is enabled

2. **CORS errors**
   - Check CORS configuration in SecurityConfig
   - Verify frontend origin is allowed

3. **Database connection fails**
   - Verify PostgreSQL is running
   - Check connection string
   - Verify credentials

4. **Reports fail to generate**
   - Check sufficient memory
   - Verify report library dependencies
   - Check file permissions

5. **Map not loading**
   - Verify GPS coordinates format
   - Check internet connection (for map tiles)
   - Verify Leaflet configuration

---

## Support & Maintenance

### Logs

**Backend Logs**:
- Console output in Docker container
- View with: `docker compose logs backend`

**Frontend Logs**:
- Browser console (F12)
- Network tab for API calls

### Monitoring

**Health Check Endpoint**: `/actuator/health` (if Spring Boot Actuator enabled)

**Database Monitoring**:
```sql
-- Active connections
SELECT * FROM pg_stat_activity;

-- Table sizes
SELECT
    table_name,
    pg_size_pretty(pg_total_relation_size(table_name::regclass))
FROM information_schema.tables
WHERE table_schema = 'public';
```

---

## Conclusion

This License Management System provides a comprehensive solution for managing telecommunications licenses with modern technologies and best practices. The architecture is scalable, maintainable, and secure, making it suitable for production use with minimal modifications.

For questions or issues, refer to the troubleshooting section or contact the development team.
