# Smart Digital Library — Open Access Management System

![Build Status](https://img.shields.io/badge/build-passing-brightgreen) ![Java](https://img.shields.io/badge/java-17%2F21-orange) ![Jakarta Servlets](https://img.shields.io/badge/jakarta--servlet-6.0-blue) ![Hibernate](https://img.shields.io/badge/hibernate-6.4-green) ![Thymeleaf](https://img.shields.io/badge/thymeleaf-3.1-blueviolet) ![License](https://img.shields.io/badge/license-MIT-green) ![Vercel](https://img.shields.io/badge/vercel-ready-black) ![Docker](https://img.shields.io/badge/docker-ready-blue)

A **free, open digital library platform** for college students, librarians, and administrators—supporting open-access textbook PDF previews, live catalog search, copy availability tracking, waitlist reservations, staff inventory CRUD, and admin user governance.

![Digital Library Preview](docs/preview.png)

Built with **Java 17/21 + Jakarta Servlets 6 + Hibernate 6.4 + Thymeleaf 3.1 + MySQL 8**, paired with a static **Offline Demo Engine** (`dls_demo_state_v1`) for serverless preview hosting.

---

## Test Credentials & Role Permissions

Sign in via the **Staff / Student Portal** modal using seeded credentials, 1-click quick role buttons (`Demo Admin`, `Demo Librarian`, `Demo Student`), or **Register Student**:

| Role | Username | Password | Permissions & Walkthrough Scope |
|---|---|---|---|
| **ADMIN** | `admin` | `admin123` | **System Governance:** Full access to Borrows & Waitlist, **Catalog Management** (add/delete books, adjust stock `-1`/`+1` copies, add categories), **Reservations Queue** (fulfill/cancel), and **Admin-only User Management** (create `MEMBER`/`LIBRARIAN`/`ADMIN` accounts and enable/disable users). |
| **LIBRARIAN** | `librarian` | `lib123` | **Catalog Custodian:** Manage books and stock copies, create academic categories dynamically, and fulfill/cancel student waitlist reservations. |
| **MEMBER** | `student` | `student123` | **Student Reader:** Instant typeahead search across title/author/ISBN/category/tags, category pills, quick book preview modal + downloadable preview `.pdf`, borrow available copies, return active borrows, and join/cancel waitlists on 0-copy titles. |

> **Automatic Offline Demo Engine:** On static hosting or when Servlet `/login` and `/register` endpoints are unreachable (`404`, `405`, `>=500`, HTML static response, or network error), `tryServerOrOffline` in `src/main/webapp/index.html` falls back seamlessly to `localStorage` (`dls_demo_state_v1`), preserving logged-in sessions, registered students, disabled-user guards, book copies, borrows, categories, and reservations across page reloads.

---

## Architecture & Workflow

```mermaid
flowchart TD
    A[Student / Guest] -->|Search / Preview PDF| B[Static Demo UI / DashboardServlet & BookServlet]
    A -->|Borrow / Reserve| C[Library Portal & Reservation Engine]
    D[Librarian / Admin] -->|Catalog & Stock CRUD| C
    D -->|Manage Users Admin Only| E[AuthFilter & Account Governance]
    B -->|Backend Online| F[Jakarta Servlets + Hibernate 6 + MySQL 8]
    B -->|Backend Unreachable| G[localStorage Offline Demo Engine]
```

---

## Tech Stack

| Layer | Technology |
|---|---|
| **Backend** | Java 17/21, Jakarta Servlet 6, Hibernate ORM 6.4, HikariCP, MySQL 8 |
| **SSR & Static Portal** | Thymeleaf 3.1 + Bootstrap 5 (Servlet WAR) and HTML5/CSS3/JS Offline Demo Portal (`src/main/webapp/index.html`) |
| **Security & APIs** | BCrypt Password Hashing (`PasswordUtil`), Role-based `AuthFilter`, OpenLibrary ISBN metadata lookup |
| **Testing & Containers** | JUnit 5, Mockito, H2 Database (In-Memory), Playwright E2E, Docker, Docker Compose, Apache Tomcat 10.1, Vercel (`vercel.json`) |

---

## Features & Academic Domains

- **Catalog Domains:** Technology, Ethical Hacking & Security, Marketing, and dynamically staff-added categories.
- **Instant Search & Preview:** Filter by title, author, category, ISBN, or tag; inspect edition metadata and generate/download a study preview `.pdf`.
- **Borrow & Waitlist Engine:** Automatically decrements `availableCopies` on borrow, restores on return, and switches button state to **Reserve** (`PENDING` waitlist queue) when stock hits `0`.
- **Role-Scoped Portal Drawer:** Conditional tabs for Student (`Borrows & Waitlist`), Staff (`Catalog Management`, `Reservations`), and Admin (`Users`).

---

## Setup & Deployment

### Option 1: Vercel Deployment (`vercel.json`)

Set Root Directory to `DigitalLibrarySystem` to deploy `src/main/webapp/` with automatic offline demo capabilities.

### Option 2: Docker Compose (Tomcat 10 + MySQL 8)

```bash
docker compose up --build -d
```

Access at `http://localhost:8080/`.

### Option 3: Local Build & Testing

1. Create database (`digital_library`) and set `JDBC_URL`, `DB_HOST`, `DB_PORT`, `DB_USER`, `DB_PASS` (or configure `src/main/resources/hibernate.cfg.xml`).
2. Build & run unit/integration tests:
   ```bash
   mvn clean test package
   ```
   Verified **11/11 JUnit tests passing** across `DigitalLibraryTest`, `BookAndSecurityServiceTest`, and `PasswordUtilTest` (H2 in-memory DB).

---

## License

MIT License – Educational & full-stack Java portfolio project.
