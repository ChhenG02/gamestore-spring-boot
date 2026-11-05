# GameStore Spring Boot

GameStore is the backend for a learning project that builds a video game store management system.

The backend is built with **Java 21, Spring Boot, Spring Data JPA / Hibernate, Flyway, and PostgreSQL**. It provides the API and business logic for features such as user management, products, categories, point of sale (POS), sales, and inventory.

The project is developed alongside the [GameStore Angular](https://github.com/ChhenG02/gamestore-angular) frontend.

## 1. Prerequisites

Install the following before starting:

- **Java 21**
- **Docker Desktop** (or Docker Engine with the Docker Compose plugin)
- **Git**

This project includes the Maven Wrapper (`mvnw` / `mvnw.cmd`), so you do not need to install Maven globally.

Check your Java and Docker versions:

```bash
java -version
docker --version
docker compose version
```

Java should report version 21.

## 2. Clone the Repository

```bash
git clone https://github.com/ChhenG02/gamestore-spring-boot.git
cd gamestore-spring-boot
```

Replace `<BACKEND_REPOSITORY_URL>` with the Git URL for this backend repository.

## 3. Configure Environment Variables

Create a `.env` file in the **project root**, in the same directory as `pom.xml` and `docker-compose.yml`.

Example:

```env
DB_HOST=localhost
DB_PORT=5435
DB_NAME=gamestore_db
DB_USER=gamestore_user
DB_PASSWORD=change_this_local_password

SEED_ADMIN_PASSWORD=change_this_local_admin_password
```

Use your own strong local passwords. Do not commit `.env` or real credentials to Git.

The `.env` file is automatically read by **Docker Compose**, but Spring Boot does **not** automatically load it. Before starting Spring Boot, load the variables into your terminal environment using the instructions for your operating system below.

### macOS / Linux (Bash or Zsh)

Run these commands from the project root:

```bash
set -a
source .env
set +a
```

Then start the application:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

The `set -a` command exports variables defined while sourcing `.env`, making them available to the Spring Boot process.

### Windows (PowerShell)

Run this PowerShell snippet from the project root to load the `.env` values into the current terminal session:

```powershell
Get-Content .env | ForEach-Object {
    $line = $_.Trim()

    if ($line -and -not $line.StartsWith("#")) {
        $parts = $line -split "=", 2

        if ($parts.Count -eq 2) {
            [Environment]::SetEnvironmentVariable(
                $parts[0].Trim(),
                $parts[1].Trim(),
                "Process"
            )
        }
    }
}
```

Then start the application:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Load the `.env` file again in a new terminal session. The variables are only set for the current PowerShell process and its child processes.

> Keep `.env` values simple (`KEY=value`). The example loader is intended for this project's simple environment file; it is not a full parser for every possible dotenv syntax.

## 4. Start PostgreSQL with Docker Compose

Start the database container:

```bash
docker compose up -d
```

Check its status:

```bash
docker compose ps
```

The application connects to PostgreSQL using the database settings in `.env`.

To view database container logs:

```bash
docker compose logs -f postgres
```

## 5. Run the Spring Boot Application

Make sure the environment variables have been loaded for your operating system (Section 3), then run:

**macOS / Linux:**

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

**Windows PowerShell:**

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

The development profile (`dev`) is required for the development data seeder. The application starts at:

```text
http://localhost:8080
```

Stop the application with `Ctrl + C`.

## 6. Database Migrations and Development Seed Data

### Flyway migrations

Database schema changes are managed with **Flyway SQL migration files** under:

```text
src/main/resources/db/migration/
```

Migration filenames follow Flyway's versioned naming convention:

```text
V1__create_users_table.sql
V2__description_of_next_change.sql
```

Flyway runs pending migrations automatically when the Spring Boot application starts. Do not edit a migration that has already been applied to a shared or existing database; create a new versioned migration for subsequent schema changes.

### Development admin seeder

When the application starts with the `dev` profile, `DevDataSeeder` checks whether the configured initial admin email already exists. If it does not, the seeder creates the admin account and hashes its password with BCrypt.

The seed password comes from:

```env
SEED_ADMIN_PASSWORD=your_local_admin_password
```

The seeder is designed to avoid inserting the same admin account on every restart. Keep development seeders and credentials out of production configuration.

### Verify the database

Connect to the PostgreSQL database using your preferred database client and run:

```sql
SELECT id, full_name, email, role, status, created_at
FROM users;
```

Check which migrations Flyway has applied:

```sql
SELECT installed_rank, version, description, success
FROM flyway_schema_history
ORDER BY installed_rank;
```

## 7. Useful Maven Commands

Run these commands from the project root.

| Command | Description |
|---|---|
| `./mvnw clean compile` | Clean and compile the application (macOS / Linux) |
| `.\mvnw.cmd clean compile` | Clean and compile the application (Windows) |
| `./mvnw test` | Run tests (macOS / Linux) |
| `.\mvnw.cmd test` | Run tests (Windows) |
| `./mvnw clean package` | Build the application JAR (macOS / Linux) |
| `.\mvnw.cmd clean package` | Build the application JAR (Windows) |
| `./mvnw spring-boot:run` | Run using the default Spring profile (macOS / Linux) |
| `.\mvnw.cmd spring-boot:run` | Run using the default Spring profile (Windows) |

For local development, remember to load `.env` and activate the `dev` profile as described above.

## 8. Stop the Database

Stop and remove the PostgreSQL container while preserving its named volume:

```bash
docker compose down
```

**Warning:** This command removes the containers and network, but normally preserves the database volume.

To remove the database volume and permanently delete the local database data:

```bash
docker compose down -v
```

Only use `down -v` when you intentionally want to reset the local database.

## 9. Project Structure

The backend follows a feature-oriented package structure. The structure will grow as more business modules are implemented.

Project documentation lives in [`docs/`](docs/README.md). It distinguishes current implementation from planned design, including the users schema, current API behaviour, and checklists for authentication, products, categories, POS, and sales.

```text
src/
├── main/
│   ├── java/com/gamestore/
│   │   ├── config/
│   │   │   └── DevDataSeeder.java
│   │   ├── users/
│   │   │   ├── controller/
│   │   │   │   └── UserController.java
│   │   │   ├── dto/
│   │   │   │   └── UserResponse.java
│   │   │   ├── entity/
│   │   │   │   ├── User.java
│   │   │   │   ├── UserRole.java
│   │   │   │   └── UserStatus.java
│   │   │   ├── repository/
│   │   │   │   └── UserRepository.java
│   │   │   └── service/
│   │   │       └── UserService.java
│   │   └── GamestoreSpringBootApplication.java
│   └── resources/
│       ├── db/migration/
│       │   └── V1__create_users_table.sql
│       └── application.yaml
├── test/
├── docs/                 # Project documentation and planned design
├── .env                 # Local only; do not commit
├── .env.example         # Safe configuration template
├── docker-compose.yml
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## 10. Architecture and Development Notes

- **Spring Boot** runs the application and configures its components.
- **Spring Data JPA** provides repository abstractions for database access.
- **Hibernate** is the ORM implementation that maps Java entities to database tables.
- **Flyway** owns database schema changes through versioned SQL migrations.
- **PostgreSQL** stores application data.
- Keep schema changes in new Flyway migration files.
- Keep business rules in service classes rather than controllers.
- Validate incoming request data with DTOs and Bean Validation.
- Store password hashes, never plaintext passwords.
- Keep development-only seed data separate from production setup.
- Use environment variables for credentials and environment-specific configuration.

## 11. Learning Resources

- [Spring Boot Documentation](https://docs.spring.io/spring-boot/)
- [Spring Data JPA Documentation](https://docs.spring.io/spring-data/jpa/reference/)
- [Hibernate ORM Documentation](https://hibernate.org/orm/documentation/)
- [Flyway Documentation](https://documentation.red-gate.com/flyway)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [Maven Wrapper Documentation](https://maven.apache.org/wrapper/)

---

**Build. Learn. Understand. Improve.**
