# Smart Digital Library — Open Access Management System

![Build Status](https://img.shields.io/badge/build-passing-brightgreen) ![Java](https://img.shields.io/badge/java-17%2F21-orange) ![Jakarta Servlets](https://img.shields.io/badge/jakarta--servlet-6.0-blue) ![Hibernate](https://img.shields.io/badge/hibernate-6.4-green) ![Thymeleaf](https://img.shields.io/badge/thymeleaf-3.1-blueviolet) ![License](https://img.shields.io/badge/license-MIT-green) ![Vercel](https://img.shields.io/badge/vercel-ready-black) ![Docker](https://img.shields.io/badge/docker-ready-blue)

A **free, open digital library platform** for college students. Browse and download PDF books by domain — with zero friction, zero signups for students, and instant access.

![Digital Library Preview](docs/preview.png)

**Admin / Librarians** upload and manage digital resources. **Students** visit, search, and download PDFs.

Built with **Java Jakarta Servlets 6 + Thymeleaf 3.1 + Hibernate 6 + MySQL 8**.

---

## Architecture & System Workflow

```mermaid
flowchart TD
    A[Student / Guest User] -->|Browse / Search| B[DashboardServlet & BookServlet]
    B -->|Fetch Books / Categories| C[BookService & CatalogService]
    C -->|Query Database| D[Hibernate ORM 6]
    D -->|Persist / Read| E[(MySQL 8 Database)]
    A -->|Download PDF| F[DownloadServlet]
    F -->|Serve Binary Stream| A
    
    G[Librarian / Admin] -->|Login| H[AuthFilter & AuthServlet]
    H -->|Upload New Book PDF| C
```

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| **Backend** | Java 17+, Jakarta Servlet 6, Hibernate ORM 6, HikariCP |
| **View Engine** | Thymeleaf 3.1, Bootstrap 5, FontAwesome |
| **Authentication** | BCrypt Password Hashing, Session Management, Security Filters |
| **Testing** | JUnit 5, Mockito, H2 Database (In-Memory) |
| **Containers & Deployment** | Docker, Docker Compose, Tomcat 10.1, Vercel (`vercel.json`) |

---

## Domains & Categories

- **Technology** (Java, Spring Boot, React, Node.js, AI/ML)
- **Ethical Hacking & Cyber Security**
- **Product Management & Business**
- **Personal Development & Leadership**
- **Academic Textbooks & Course Material**

---

## Setup & Deployment

### Option 1: Vercel Deployment (Static Web Assets)

DigitalLibrarySystem includes a custom `vercel.json` for asset hosting on Vercel:

1. Import the repository into [Vercel Dashboard](https://vercel.com/new).
2. Set Root Directory to `DigitalLibrarySystem`.
3. Deploy!

### Option 2: Docker Compose (Full Stack Tomcat 10 + MySQL 8)

Start MySQL database and Tomcat container with 1 command:

```bash
docker compose up --build -d
```
Access the application at `http://localhost:8080/`.

### Option 3: Local Manual Setup

#### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8+
- Apache Tomcat 10+ (Jakarta EE 10)

#### 1. Database Setup
```sql
CREATE DATABASE digital_library;
```

#### 2. Configure Hibernate (`src/main/resources/hibernate.cfg.xml`)
`HibernateUtil` automatically detects environment variables (`JDBC_URL`, `DB_HOST`, `DB_PORT`, `DB_USER`, `DB_PASS`). Update `hibernate.cfg.xml` for local manual overrides.

#### 3. Build & Run Tests
```bash
mvn clean test package
```

Deploy `target/digital-library.war` to Apache Tomcat 10 `webapps/`.

---

## 🔑 Test Credentials & Role Permissions

The platform includes pre-seeded accounts for administrators, librarians, and students:

| Role | Username | Password | Permissions & Walkthrough Scope |
|---|---|---|---|
| **ADMIN** | `admin` | `admin123` | **System Governance:** Full administration dashboard, manage staff accounts, create and configure academic categories, view system health, and inspect database statistics. |
| **LIBRARIAN** | `librarian` | `lib123` | **Catalog Custodian:** OpenLibrary ISBN auto-cataloging, book copy inventory management, overdue fine recalculation engine, and digital PDF resource management. |
| **MEMBER / STUDENT** | `student` | `student123` | **Open Knowledge Seeker:** Real-time catalog search with instant typeahead, domain categorization, book details modal preview, borrow history tracking, and 1-click open access PDF download. |

---

## 💼 Resume Highlights (Why This Project Stands Out)

- **Jakarta Servlets 6 & Hibernate 6 ORM:** Enterprise Java architecture leveraging JPA entity lifecycles, JPQL queries, HikariCP connection pooling, and multi-tier transaction management.
- **OpenLibrary API Integration:** Asynchronous ISBN metadata lookup service that automatically fetches book title, authors, publisher, and cover images from the OpenLibrary REST API.
- **Server-Side Rendered (SSR) Thymeleaf 3:** Built with Thymeleaf 3.1 templating engine and Bootstrap 5 for fast, accessible, and responsive user experiences.
- **Robust Testing Suite:** Comprehensive unit and integration test coverage with JUnit 5, Mockito, and H2 in-memory databases validating security filters, BCrypt hashing, and book loan lifecycles.

---

## Testing

Run unit tests locally:

```bash
mvn test
```

Test coverage includes:
- `DigitalLibraryTest`: Entity validation, role authorization, DTO constraints, and Hibernate mappings.
- `PasswordUtilTest`: BCrypt password hashing, salt generation, and verification.

---

## License

Educational / Portfolio project under MIT License.
