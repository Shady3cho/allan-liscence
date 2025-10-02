# License Management System

A comprehensive Java Spring Boot web application for managing postal and telecommunication company licenses with a modern React frontend.

## Features

- **License Management**: Create, read, update, and delete licenses (CTL & PRSL)
- **Role-Based Access Control**: ADMIN, ANALYST, and VIEWER roles
- **Business Operations**:
  - Calculate years before license expiry
  - Adjust application fees by percentage
  - Compare two licenses for equality
- **Reporting**: Export data in PDF, DOCX, CSV, and XLSX formats
- **Email Notifications**: Scheduled alerts for expiring licenses
- **Geospatial Visualization**: Interactive map showing company locations
- **Dashboard**: Statistics and quick actions

## Domain Model

### License Types

#### CTL (Cellular Telecommunications License)
- **Validity**: 15 years from issue date
- **Application Fee**: USD 800
- **License Fee**: USD 100,000,000
- **Annual USF Contribution**: USD 3,000
- **Annual Frequency Fee**: None

#### PRSL (Public Radio Station License)
- **Validity**: Variable (specified in license)
- **Application Fee**: USD 350
- **License Fee**: USD 2,000,000
- **Annual Frequency Fee**: USD 2,000
- **Annual USF Contribution**: None

See [class-diagram.md](./class-diagram.md) for the complete domain model.

## Technology Stack

### Backend
- Java 17
- Spring Boot 3.2.1
- Spring Security (JWT authentication)
- Spring Data JPA
- PostgreSQL / MySQL (configurable)
- Flyway for database migrations
- OpenPDF, Apache POI for reporting
- MapStruct for DTO mapping

### Frontend
- React 18 with TypeScript
- Vite for build tooling
- React Router for navigation
- Axios for API calls
- Tailwind CSS for styling
- Leaflet for maps
- Heroicons for icons

## Prerequisites

- Java 17 or higher
- Node.js 18 or higher
- Docker and Docker Compose (for database)
- Maven 3.8+ (or use included wrapper)

## Quick Start

### 1. Start the Database

Using PostgreSQL (default):
```bash
docker compose up -d
```

For MySQL instead:
```bash
docker compose --profile mysql up -d
```

### 2. Start the Backend

```bash
# Using Maven wrapper
./mvnw spring-boot:run

# Or build and run the JAR
./mvnw clean package
java -jar target/license-management-1.0.0.jar
```

The backend will be available at `http://localhost:8080`

- API Documentation (Swagger): http://localhost:8080/swagger-ui.html
- API Docs (JSON): http://localhost:8080/v3/api-docs

### 3. Start the Frontend

```bash
cd frontend
npm install
npm run dev
```

The frontend will be available at `http://localhost:3000`

## Configuration

### Database Profiles

The application supports multiple database profiles. Set the active profile in `application.yml` or via environment variable:

```bash
# PostgreSQL (default)
SPRING_PROFILES_ACTIVE=postgres

# MySQL
SPRING_PROFILES_ACTIVE=mysql
```

### Database Configuration

Environment variables for PostgreSQL:
```bash
DB_HOST=localhost
DB_PORT=5432
DB_NAME=license_db
DB_USERNAME=postgres
DB_PASSWORD=postgres
```

For MySQL:
```bash
DB_HOST=localhost
DB_PORT=3306
DB_NAME=license_db
DB_USERNAME=root
DB_PASSWORD=root
```

### Email Notifications

Configure email settings via environment variables:

```bash
# Enable/disable email notifications
EMAIL_ENABLED=false

# SMTP configuration
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password

# Sender email
EMAIL_FROM=noreply@regulator.com

# Schedule (cron expression, default: daily at 9 AM)
EMAIL_SCHEDULE=0 0 9 * * *
```

### JWT Configuration

```bash
# JWT secret key (must be at least 256 bits for HS256)
JWT_SECRET=MySecretKeyForJWTTokenGenerationShouldBeAtLeast256BitsLongForHS256Algorithm

# JWT expiration in milliseconds (default: 24 hours)
JWT_EXPIRATION=86400000
```

## Database Migrations

Flyway automatically runs migrations on startup. Migration files are located in:
```
src/main/resources/db/migration/
```

- `V1__create_tables.sql` - Creates database schema
- `V2__seed_data.sql` - Inserts sample data

To run migrations manually:
```bash
./mvnw flyway:migrate
```

## Default Users

The application comes with pre-configured users:

| Username | Password | Roles |
|----------|----------|-------|
| admin | password123 | ADMIN, ANALYST, VIEWER |
| analyst | password123 | ANALYST, VIEWER |
| viewer | password123 | VIEWER |

**⚠️ Important**: Change these passwords in production!

## API Endpoints

### Authentication
- `POST /api/auth/login` - Login and get JWT token

### Licenses
- `GET /api/licenses` - Get all licenses (filter by type, company, expiringSoon)
- `GET /api/licenses/{id}` - Get license by ID
- `POST /api/licenses` - Create new license (ADMIN/ANALYST)
- `PUT /api/licenses/{id}` - Update license (ADMIN/ANALYST)
- `DELETE /api/licenses/{id}` - Delete license (ADMIN only)
- `POST /api/licenses/{id}/adjust-application-fee` - Adjust fee (ADMIN/ANALYST)
- `GET /api/licenses/{id}/years-before-expiry` - Get years before expiry
- `POST /api/licenses/compare` - Compare two licenses

### Reports
- `GET /api/reports/{format}` - Download report (format: pdf, docx, csv, xlsx)

### Companies
- `GET /api/companies/locations` - Get company GPS locations for mapping

## Building for Production

### Backend

```bash
# Build the JAR
./mvnw clean package -DskipTests

# Run the JAR
java -jar target/license-management-1.0.0.jar
```

### Frontend

```bash
cd frontend
npm run build
```

The built files will be in `frontend/dist/` and can be served by any static file server.

## Project Structure

```
.
├── src/main/java/com/regulator/license/
│   ├── domain/          # Entity classes (License, CTL, PRSL, User)
│   ├── repository/      # JPA repositories
│   ├── service/         # Business logic
│   ├── web/             # REST controllers
│   ├── config/          # Security, JWT, OpenAPI configuration
│   ├── dto/             # Data Transfer Objects
│   └── mapper/          # MapStruct mappers
├── src/main/resources/
│   ├── db/migration/    # Flyway migration scripts
│   └── application*.yml # Configuration files
├── frontend/
│   ├── src/
│   │   ├── components/  # Reusable components
│   │   ├── pages/       # Page components
│   │   ├── services/    # API service layer
│   │   ├── context/     # React context (Auth)
│   │   └── types/       # TypeScript types
│   └── package.json
├── docker-compose.yml
├── class-diagram.md
└── README.md
```

## Development

### Running Tests

Backend:
```bash
./mvnw test
```

### Code Quality

The project uses:
- Lombok for reducing boilerplate
- MapStruct for DTO mapping
- Bean Validation for input validation
- Spring Security for authentication/authorization
- OpenAPI/Swagger for API documentation

## Troubleshooting

### Database Connection Issues

1. Ensure Docker containers are running:
   ```bash
   docker compose ps
   ```

2. Check database logs:
   ```bash
   docker compose logs postgres
   ```

3. Verify database credentials in `application-postgres.yml`

### Frontend Build Issues

1. Clear node_modules and reinstall:
   ```bash
   cd frontend
   rm -rf node_modules package-lock.json
   npm install
   ```

2. Clear Vite cache:
   ```bash
   rm -rf frontend/.vite
   ```

### Email Notifications Not Sending

1. Verify email configuration in environment variables
2. Check if `EMAIL_ENABLED=true`
3. For Gmail, use an App Password instead of your regular password
4. Check application logs for email sending errors

## License

This project is licensed under the MIT License.

## Support

For issues and questions, please check:
- [Swagger API Documentation](http://localhost:8080/swagger-ui.html)
- [Class Diagram](./class-diagram.md)
- Application logs in `logs/` directory
