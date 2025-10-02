# License Management System - Simplified Diagrams

## Viewing Instructions

You can view these diagrams in several ways:
1. **GitHub**: Upload this file - Mermaid diagrams render automatically
2. **Mermaid Live Editor**: Copy diagram code and paste into https://mermaid.live
3. **VS Code**: Install "Markdown Preview Mermaid Support" extension and press Cmd/Ctrl + Shift + V
4. **Browser**: Open the included VIEW_DIAGRAMS.html file

---

## Class Relationships

This diagram shows the core domain model and key relationships:

```mermaid
classDiagram
    %% Core Domain Model
    class License {
        <<abstract>>
        -Long id
        -String companyName
        -LocalDate issueDate
        -String gpsCoordinates
        -String email
        -BigDecimal applicationFee
        -BigDecimal licenseFee
        -Integer validityPeriodYears
        -BigDecimal annualFrequencyFee
        -BigDecimal annualContribution
        +yearsBeforeExpiry() int
        +adjustApplicationFee(percentage) void
    }

    class CTL {
        <<entity>>
        +CTL()
    }

    class PRSL {
        <<entity>>
        +PRSL()
    }

    class User {
        <<entity>>
        -Long id
        -String username
        -String password
        -Boolean enabled
        -Set~String~ roles
    }

    %% Services
    class LicenseService {
        +createLicense(dto) LicenseDTO
        +updateLicense(id, dto) LicenseDTO
        +deleteLicense(id) void
        +getLicense(id) LicenseDTO
        +getAllLicenses() List~LicenseDTO~
        +adjustApplicationFee(id, percentage) LicenseDTO
        +compareLicenses(idA, idB) ComparisonResponse
        +getCompanyLocations() List~CompanyLocationDTO~
    }

    class ReportingService {
        +generatePdfReport(licenses) byte[]
        +generateDocxReport(licenses) byte[]
        +generateCsvReport(licenses) byte[]
        +generateXlsxReport(licenses) byte[]
    }

    class EmailNotificationService {
        +sendExpiryNotifications() void
        +sendExpiryEmail(license, expiryDate) void
    }

    %% Repositories
    class LicenseRepository {
        <<interface>>
        +findAll() List~License~
        +findById(id) Optional~License~
        +save(license) License
        +deleteById(id) void
    }

    class UserRepository {
        <<interface>>
        +findByUsername(username) Optional~User~
    }

    %% Inheritance
    License <|-- CTL
    License <|-- PRSL

    %% Service Dependencies
    LicenseService --> LicenseRepository
    ReportingService --> LicenseRepository
    EmailNotificationService --> LicenseRepository

    %% Repository Dependencies
    LicenseRepository --> License
    UserRepository --> User
```

---

## Database Schema

This diagram shows the database tables and their relationships:

```mermaid
erDiagram
    LICENSES {
        bigint id PK "Primary Key"
        varchar license_type "CTL or PRSL"
        varchar company_name
        date issue_date
        varchar gps_coordinates "Latitude,Longitude"
        varchar email
        decimal application_fee
        decimal license_fee
        int validity_period_years
        decimal annual_frequency_fee
        decimal annual_contribution
    }

    USERS {
        bigint id PK "Primary Key"
        varchar username UK "Unique"
        varchar password "BCrypt hash"
        boolean enabled
    }

    USER_ROLES {
        bigint user_id FK "Foreign Key to users.id"
        varchar role "ADMIN, ANALYST, or VIEWER"
    }

    USERS ||--o{ USER_ROLES : "has roles"
```

---

## Key Points

### Single Table Inheritance
- `License` is an abstract base class
- `CTL` and `PRSL` extend `License`
- Stored in single `licenses` table
- `license_type` column discriminates between types

### User Authentication
- Users have multiple roles
- Roles: ADMIN, ANALYST, VIEWER
- Passwords stored as BCrypt hashes
- JWT tokens for authentication

### Database Tables
- **licenses**: Stores all licenses (CTL and PRSL)
- **users**: User accounts with encrypted passwords
- **user_roles**: Many-to-many relationship for user roles
