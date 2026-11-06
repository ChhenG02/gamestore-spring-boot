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

## 8. Development Workflow — When to Run Commands

During development, you do not need to restart Spring Boot manually after every Java code change if Spring Boot DevTools and VS Code Java auto-build are enabled.

### First-time project setup

Run these commands after cloning the repository:

```bash
# 1. Resolve Maven dependencies
./mvnw dependency:resolve

# 2. Start PostgreSQL
docker compose up -d

# 3. Load environment variables (macOS / Linux)
set -a
source .env
set +a

# 4. Start Spring Boot
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### Daily development workflow

| Situation | Command / Action | When |
|---|---|---|
| Start working | `docker compose up -d` | When PostgreSQL is stopped |
| Start backend | `./mvnw spring-boot:run -Dspring-boot.run.profiles=dev` | Once when starting development |
| Modify Java code | Save the file | VS Code compiles automatically |
| Restart application | Automatic through DevTools | After compiled classes change |
| Check compilation | `./mvnw compile` | When checking for compilation errors |
| Run tests | `./mvnw test` | After implementing or modifying functionality |
| Check dependencies | `./mvnw dependency:tree` | When investigating dependency versions |
| Stop backend | `Ctrl + C` | When finishing development |
| Stop database | `docker compose down` | When PostgreSQL is no longer needed |

### How automatic restart works

The development workflow uses:

- **VS Code Java Extension:** Automatically compiles changed Java files.
- **Spring Boot DevTools:** Detects changes to compiled class files and restarts the application.
- **Maven Wrapper:** Manages project dependencies and build commands.

DevTools does not compile Java source code itself. VS Code must compile the changes first.

Keep the Spring Boot terminal running while developing. You should not need to execute `spring-boot:run` after every code modification.

### Important: When to restart manually

Restart Spring Boot manually when:

- Changing environment variables.
- Changing application configuration that requires a restart.
- Adding or removing Maven dependencies.
- Changing JVM or Maven runtime settings.
- DevTools does not detect a change.

For database schema changes, create a new Flyway migration. Flyway executes pending migrations automatically on the next application startup.

## 9. Managing Maven Dependencies

This project uses Maven to manage Java libraries and dependencies.

The `pom.xml` file is the source of truth for project dependencies. Use the Maven Wrapper (`./mvnw`) instead of requiring a globally installed Maven version.

### Resolve dependencies

Download and resolve dependencies declared in `pom.xml`:

```bash
./mvnw dependency:resolve
```

Use this after cloning the project or when dependencies have changed.

### Add a new dependency

1. Find the dependency in [Maven Central](https://central.sonatype.com/).
2. Copy its Maven dependency declaration.
3. Add it inside the `<dependencies>` section of `pom.xml`.
4. Resolve the dependency:

```bash
./mvnw dependency:resolve
```

5. Reload the Maven project in VS Code if necessary.
6. Restart Spring Boot.

Example:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

### Useful dependency commands

| Command | Description |
|---|---|
| `./mvnw dependency:resolve` | Resolve project dependencies |
| `./mvnw dependency:tree` | Display dependency hierarchy |
| `./mvnw dependency:analyze` | Analyze used and unused dependencies |
| `./mvnw help:effective-pom` | Display the effective Maven configuration |

### Update dependencies

To check for available dependency updates, use:

```bash
./mvnw versions:display-dependency-updates
```

Do not update dependencies blindly. Check compatibility with the current Spring Boot and Java versions before changing versions.

### Important notes

- Keep dependencies declared in `pom.xml`.
- Avoid manually downloading JAR files.
- Prefer Spring Boot-managed dependency versions when possible.
- Avoid adding multiple libraries that provide the same functionality.
- Restart the application after changing dependencies.
- Commit `pom.xml` and `mvnw` wrapper files to Git, but never commit credentials or private configuration files.

## 10. Stop the Database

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

## 11. Project Structure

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

## 12. Architecture and Development Notes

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

## 13. Learning Resources

- [Spring Boot Documentation](https://docs.spring.io/spring-boot/)
- [Spring Data JPA Documentation](https://docs.spring.io/spring-data/jpa/reference/)
- [Hibernate ORM Documentation](https://hibernate.org/orm/documentation/)
- [Flyway Documentation](https://documentation.red-gate.com/flyway)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [Maven Wrapper Documentation](https://maven.apache.org/wrapper/)

---

**Build. Learn. Understand. Improve.**
