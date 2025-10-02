# License Management System - Class Diagram

## Viewing Instructions

You can view this diagram in several ways:

1. **GitHub**: Upload this file to GitHub - Mermaid diagrams render automatically
2. **Mermaid Live Editor**: Copy the diagram code below and paste it into https://mermaid.live
3. **VS Code**: Install "Markdown Preview Mermaid Support" extension
4. **Command Line**: Use `mmdc -i CLASS_DIAGRAM.md -o class-diagram.png` (requires mermaid-cli)

---

## Domain Model Class Diagram

```mermaid
classDiagram
    %% Domain Entities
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
        +adjustApplicationFee(double percentage) void
        +equals(Object o) boolean
        +hashCode() int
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
        +getAuthorities() Collection~GrantedAuthority~
    }

    %% DTOs
    class LicenseDTO {
        <<interface>>
        +Long getId()
        +String getType()
        +String getCompanyName()
        +LocalDate getIssueDate()
        +String getGpsCoordinates()
        +String getEmail()
        +BigDecimal getApplicationFee()
        +BigDecimal getLicenseFee()
        +Integer getValidityPeriodYears()
        +BigDecimal getAnnualFrequencyFee()
        +BigDecimal getAnnualContribution()
        +Integer getYearsBeforeExpiry()
    }

    class CTLDTO {
        -Long id
        -String type
        -String companyName
        -LocalDate issueDate
        -String gpsCoordinates
        -String email
        -BigDecimal applicationFee
        -BigDecimal licenseFee
        -Integer validityPeriodYears
        -BigDecimal annualFrequencyFee
        -BigDecimal annualContribution
        -Integer yearsBeforeExpiry
    }

    class PRSLDTO {
        -Long id
        -String type
        -String companyName
        -LocalDate issueDate
        -String gpsCoordinates
        -String email
        -BigDecimal applicationFee
        -BigDecimal licenseFee
        -Integer validityPeriodYears
        -BigDecimal annualFrequencyFee
        -BigDecimal annualContribution
        -Integer yearsBeforeExpiry
    }

    class LoginRequest {
        -String username
        -String password
    }

    class LoginResponse {
        -String token
        -String username
        -Set~String~ roles
    }

    class ComparisonResponse {
        -boolean equal
        -Map~String, Object[]~ differences
    }

    class CompanyLocationDTO {
        -String companyName
        -double latitude
        -double longitude
        -Long licenseId
        -String licenseType
    }

    %% Repositories
    class LicenseRepository {
        <<interface>>
        +findAll() List~License~
        +findById(Long id) Optional~License~
        +save(License license) License
        +deleteById(Long id) void
        +findByCompanyNameContainingIgnoreCase(String name) List~License~
        +findByLicenseType(Class type) List~License~
    }

    class UserRepository {
        <<interface>>
        +findByUsername(String username) Optional~User~
    }

    %% Services
    class LicenseService {
        -LicenseRepository licenseRepository
        -LicenseMapper licenseMapper
        +createLicense(LicenseDTO dto) LicenseDTO
        +updateLicense(Long id, LicenseDTO dto) LicenseDTO
        +deleteLicense(Long id) void
        +getLicense(Long id) LicenseDTO
        +getAllLicenses(String type, String companyName, Boolean expiringSoon) List~LicenseDTO~
        +adjustApplicationFee(Long id, double percentage) LicenseDTO
        +getYearsBeforeExpiry(Long id) int
        +compareLicenses(Long idA, Long idB) ComparisonResponse
        +getCompanyLocations() List~CompanyLocationDTO~
    }

    class ReportingService {
        -LicenseRepository licenseRepository
        +generatePdfReport(List~License~ licenses) byte[]
        +generateDocxReport(List~License~ licenses) byte[]
        +generateCsvReport(List~License~ licenses) byte[]
        +generateXlsxReport(List~License~ licenses) byte[]
    }

    class EmailNotificationService {
        -LicenseRepository licenseRepository
        -JavaMailSender mailSender
        -String fromEmail
        -boolean emailEnabled
        +sendExpiryNotifications() void
        +sendExpiryEmail(License license, LocalDate expiryDate) void
    }

    class JwtService {
        -String secretKey
        -long jwtExpiration
        +extractUsername(String token) String
        +generateToken(UserDetails userDetails) String
        +isTokenValid(String token, UserDetails userDetails) boolean
        -extractClaim(String token, Function resolver) T
        -extractAllClaims(String token) Claims
        -getSignInKey() Key
        -isTokenExpired(String token) boolean
        -extractExpiration(String token) Date
    }

    class CustomUserDetailsService {
        -UserRepository userRepository
        +loadUserByUsername(String username) UserDetails
    }

    %% Controllers
    class AuthController {
        -AuthenticationManager authenticationManager
        -JwtService jwtService
        +login(LoginRequest request) ResponseEntity~LoginResponse~
    }

    class LicenseController {
        -LicenseService licenseService
        +getAllLicenses(String type, String companyName, Boolean expiringSoon) ResponseEntity~List~LicenseDTO~~
        +getLicenseById(Long id) ResponseEntity~LicenseDTO~
        +createLicense(LicenseDTO dto) ResponseEntity~LicenseDTO~
        +updateLicense(Long id, LicenseDTO dto) ResponseEntity~LicenseDTO~
        +deleteLicense(Long id) ResponseEntity~Void~
        +adjustApplicationFee(Long id, double percentage) ResponseEntity~LicenseDTO~
        +getYearsBeforeExpiry(Long id) ResponseEntity~Integer~
        +compareLicenses(Long idA, Long idB) ResponseEntity~ComparisonResponse~
        +getCompanyLocations() ResponseEntity~List~CompanyLocationDTO~~
    }

    class ReportController {
        -LicenseService licenseService
        -ReportingService reportingService
        +generatePdfReport(String type, String companyName, Boolean expiringSoon) ResponseEntity~byte[]~
        +generateDocxReport(String type, String companyName, Boolean expiringSoon) ResponseEntity~byte[]~
        +generateCsvReport(String type, String companyName, Boolean expiringSoon) ResponseEntity~byte[]~
        +generateXlsxReport(String type, String companyName, Boolean expiringSoon) ResponseEntity~byte[]~
    }

    %% Security
    class SecurityConfig {
        -JwtAuthenticationFilter jwtAuthFilter
        -UserDetailsService userDetailsService
        +securityFilterChain(HttpSecurity http) SecurityFilterChain
        +corsConfigurationSource() CorsConfigurationSource
        +authenticationProvider() AuthenticationProvider
        +authenticationManager(AuthenticationConfiguration config) AuthenticationManager
        +passwordEncoder() PasswordEncoder
    }

    class JwtAuthenticationFilter {
        -JwtService jwtService
        -UserDetailsService userDetailsService
        #doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) void
    }

    %% Mapper
    class LicenseMapper {
        <<interface>>
        +toDTO(CTL ctl) CTLDTO
        +toDTO(PRSL prsl) PRSLDTO
        +toEntity(CTLDTO dto) CTL
        +toEntity(PRSLDTO dto) PRSL
        +toDTOPolymorphic(License license) LicenseDTO
    }

    %% Relationships - Inheritance
    License <|-- CTL : extends
    License <|-- PRSL : extends
    LicenseDTO <|.. CTLDTO : implements
    LicenseDTO <|.. PRSLDTO : implements

    %% Relationships - Dependencies
    LicenseController ..> LicenseService : uses
    LicenseController ..> LicenseDTO : uses
    LicenseController ..> ComparisonResponse : uses
    LicenseController ..> CompanyLocationDTO : uses

    AuthController ..> JwtService : uses
    AuthController ..> LoginRequest : uses
    AuthController ..> LoginResponse : uses

    ReportController ..> LicenseService : uses
    ReportController ..> ReportingService : uses

    LicenseService ..> LicenseRepository : uses
    LicenseService ..> LicenseMapper : uses
    LicenseService ..> License : manages
    LicenseService ..> LicenseDTO : returns
    LicenseService ..> ComparisonResponse : returns
    LicenseService ..> CompanyLocationDTO : returns

    ReportingService ..> LicenseRepository : uses
    ReportingService ..> License : uses

    EmailNotificationService ..> LicenseRepository : uses
    EmailNotificationService ..> License : uses

    CustomUserDetailsService ..> UserRepository : uses
    CustomUserDetailsService ..> User : loads

    JwtService ..> User : uses

    LicenseRepository ..> License : manages
    UserRepository ..> User : manages

    LicenseMapper ..> License : converts
    LicenseMapper ..> LicenseDTO : converts
    LicenseMapper ..> CTL : converts
    LicenseMapper ..> PRSL : converts
    LicenseMapper ..> CTLDTO : converts
    LicenseMapper ..> PRSLDTO : converts

    SecurityConfig ..> JwtAuthenticationFilter : configures
    SecurityConfig ..> CustomUserDetailsService : uses

    JwtAuthenticationFilter ..> JwtService : uses
    JwtAuthenticationFilter ..> CustomUserDetailsService : uses
```

---

## Component Diagram

```mermaid
graph TB
    subgraph "Frontend - React"
        UI[React Components]
        Router[React Router]
        AuthCtx[Auth Context]
        API[API Service - Axios]
    end

    subgraph "Backend - Spring Boot"
        subgraph "Presentation Layer"
            AuthC[Auth Controller]
            LicC[License Controller]
            RepC[Report Controller]
        end

        subgraph "Security Layer"
            SecConfig[Security Config]
            JwtFilter[JWT Filter]
            JwtServ[JWT Service]
        end

        subgraph "Business Layer"
            LicServ[License Service]
            RepServ[Reporting Service]
            EmailServ[Email Service]
            UserServ[User Details Service]
        end

        subgraph "Data Layer"
            LicRepo[License Repository]
            UserRepo[User Repository]
            Mapper[License Mapper]
        end
    end

    subgraph "Database"
        DB[(PostgreSQL)]
    end

    subgraph "External Services"
        SMTP[SMTP Server]
    end

    UI --> Router
    UI --> AuthCtx
    UI --> API
    API --> AuthC
    API --> LicC
    API --> RepC

    AuthC --> JwtServ
    AuthC --> UserServ
    LicC --> LicServ
    RepC --> LicServ
    RepC --> RepServ

    JwtFilter --> JwtServ
    JwtFilter --> UserServ
    SecConfig --> JwtFilter

    LicServ --> LicRepo
    LicServ --> Mapper
    RepServ --> LicRepo
    EmailServ --> LicRepo
    EmailServ --> SMTP
    UserServ --> UserRepo

    LicRepo --> DB
    UserRepo --> DB
```

---

## Sequence Diagram - Create License

```mermaid
sequenceDiagram
    actor User
    participant Frontend
    participant API
    participant JwtFilter
    participant LicenseController
    participant LicenseService
    participant LicenseMapper
    participant LicenseRepository
    participant Database

    User->>Frontend: Fill license form
    User->>Frontend: Click "Create License"
    Frontend->>Frontend: Validate form
    Frontend->>API: POST /api/licenses<br/>{licenseData}
    API->>JwtFilter: Intercept request
    JwtFilter->>JwtFilter: Validate JWT token
    JwtFilter->>LicenseController: Forward request
    LicenseController->>LicenseController: Validate @PreAuthorize
    LicenseController->>LicenseController: Validate DTO
    LicenseController->>LicenseService: createLicense(dto)
    LicenseService->>LicenseMapper: toEntity(dto)
    LicenseMapper-->>LicenseService: License entity
    LicenseService->>LicenseRepository: save(entity)
    LicenseRepository->>Database: INSERT INTO licenses
    Database-->>LicenseRepository: Saved entity with ID
    LicenseRepository-->>LicenseService: Saved entity
    LicenseService->>LicenseMapper: toDTOPolymorphic(entity)
    LicenseMapper-->>LicenseService: LicenseDTO
    LicenseService-->>LicenseController: LicenseDTO
    LicenseController-->>API: 200 OK + LicenseDTO
    API-->>Frontend: Response
    Frontend->>Frontend: Show success message
    Frontend->>Frontend: Navigate to licenses list
```

---

## Sequence Diagram - User Authentication

```mermaid
sequenceDiagram
    actor User
    participant Frontend
    participant API
    participant AuthController
    participant AuthManager
    participant UserDetailsService
    participant UserRepository
    participant JwtService
    participant Database

    User->>Frontend: Enter username/password
    User->>Frontend: Click "Login"
    Frontend->>API: POST /api/auth/login<br/>{username, password}
    API->>AuthController: login(request)
    AuthController->>AuthManager: authenticate(token)
    AuthManager->>UserDetailsService: loadUserByUsername(username)
    UserDetailsService->>UserRepository: findByUsername(username)
    UserRepository->>Database: SELECT * FROM users
    Database-->>UserRepository: User record
    UserRepository-->>UserDetailsService: Optional<User>
    UserDetailsService-->>AuthManager: UserDetails
    AuthManager->>AuthManager: Verify password<br/>(BCrypt)
    alt Password valid
        AuthManager-->>AuthController: Authentication
        AuthController->>JwtService: generateToken(userDetails)
        JwtService-->>AuthController: JWT token
        AuthController-->>API: LoginResponse<br/>{token, username, roles}
        API-->>Frontend: Response
        Frontend->>Frontend: Store token in localStorage
        Frontend->>Frontend: Navigate to dashboard
    else Password invalid
        AuthManager-->>AuthController: BadCredentialsException
        AuthController-->>API: 403 Forbidden
        API-->>Frontend: Error response
        Frontend->>Frontend: Show error message
    end
```

---

## Database Schema Diagram

```mermaid
erDiagram
    LICENSES {
        bigint id PK
        varchar license_type "CTL or PRSL"
        varchar company_name
        date issue_date
        varchar gps_coordinates
        varchar email
        decimal application_fee
        decimal license_fee
        int validity_period_years
        decimal annual_frequency_fee
        decimal annual_contribution
    }

    USERS {
        bigint id PK
        varchar username UK
        varchar password "BCrypt hash"
        boolean enabled
    }

    USER_ROLES {
        bigint user_id FK
        varchar role "ADMIN/ANALYST/VIEWER"
    }

    FLYWAY_SCHEMA_HISTORY {
        int installed_rank PK
        varchar version
        varchar description
        varchar type
        varchar script
        timestamp installed_on
        int execution_time
        boolean success
    }

    USERS ||--o{ USER_ROLES : has
```

---

## Architecture Layers Diagram

```mermaid
graph TD
    subgraph "Presentation Layer"
        A1[React Frontend]
        A2[REST Controllers]
        A3[DTOs]
    end

    subgraph "Security Layer"
        B1[JWT Authentication]
        B2[Role Authorization]
        B3[CORS Configuration]
    end

    subgraph "Business Logic Layer"
        C1[Services]
        C2[Business Rules]
        C3[Transactions]
    end

    subgraph "Data Access Layer"
        D1[Repositories]
        D2[JPA/Hibernate]
        D3[Entity Mapping]
    end

    subgraph "Domain Layer"
        E1[Entities]
        E2[Value Objects]
        E3[Domain Logic]
    end

    subgraph "Infrastructure"
        F1[Database]
        F2[Email Service]
        F3[File System]
    end

    A1 --> A2
    A2 --> B1
    B1 --> B2
    B2 --> C1
    C1 --> D1
    D1 --> E1
    D1 --> F1
    C1 --> F2
    A2 --> A3
    C1 --> C2
    E1 --> E3
```

---

## Deployment Diagram

```mermaid
graph TB
    subgraph "Client Machine"
        Browser[Web Browser<br/>Port: 3000]
    end

    subgraph "Docker Host"
        subgraph "Frontend Container"
            Vite[Vite Dev Server<br/>Port: 3000]
        end

        subgraph "Backend Container"
            Tomcat[Apache Tomcat<br/>Port: 8080]
            Spring[Spring Boot App]
        end

        subgraph "Database Container"
            Postgres[PostgreSQL<br/>Port: 5432]
        end

        Network[Docker Network:<br/>license-network]
    end

    Browser -->|HTTP| Vite
    Vite -->|REST API| Tomcat
    Tomcat --> Spring
    Spring -->|JDBC| Postgres

    Vite -.->|Docker Network| Network
    Tomcat -.->|Docker Network| Network
    Postgres -.->|Docker Network| Network
```
