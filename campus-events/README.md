# 🎓 Campus Event Planning System

A full-stack campus event management web application built with **Spring Boot**, **Thymeleaf**, **Spring Security**, **Spring Data JPA**, and **MySQL**.

---

## 📸 Features

| Feature | Details |
|---|---|
| **Home Page** | Lists upcoming campus events with hero section and category filter pills |
| **Event Listing** | Search by keyword, filter by category, paginated grid view |
| **Event Detail** | Full event info, capacity bar, and student registration form |
| **Student Registration** | Name, email, student ID — with duplicate and capacity checks |
| **Admin Dashboard** | Stats (total/upcoming events, total registrations), quick actions |
| **Event Management** | Create, edit, delete events with full validation |
| **Registration Management** | View all registrations per event, remove individual registrations |
| **Authentication** | BCrypt-hashed passwords, Spring Security, custom login page |
| **Responsive UI** | Bootstrap 5 + custom dark-theme CSS, mobile-friendly |

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 3.2 |
| Web | Spring MVC, Thymeleaf |
| Security | Spring Security 6 |
| Persistence | Spring Data JPA (Hibernate), MySQL 8 |
| Validation | Jakarta Bean Validation |
| Build | Maven 3.8+ |
| Frontend | Bootstrap 5.3, Bootstrap Icons, Vanilla JS |

---

## 📁 Project Structure

```
campus-events/
├── pom.xml
└── src/
    └── main/
        ├── java/com/campus/events/
        │   ├── CampusEventsApplication.java        ← Main entry point
        │   ├── model/
        │   │   ├── Event.java                       ← Event entity + Category enum
        │   │   ├── Registration.java                ← Registration entity
        │   │   └── Admin.java                       ← Admin user entity
        │   ├── repository/
        │   │   ├── EventRepository.java
        │   │   ├── RegistrationRepository.java
        │   │   └── AdminRepository.java
        │   ├── service/
        │   │   ├── EventService.java
        │   │   ├── RegistrationService.java
        │   │   └── AdminUserDetailsService.java     ← Spring Security integration
        │   ├── controller/
        │   │   ├── EventController.java             ← Public pages
        │   │   ├── AdminController.java             ← Protected admin pages
        │   │   └── AuthController.java              ← Login page
        │   └── config/
        │       ├── SecurityConfig.java              ← Security rules
        │       └── DataInitializer.java             ← Seeds DB on startup
        └── resources/
            ├── application.properties
            ├── schema.sql                           ← Manual DB setup script
            ├── templates/
            │   ├── index.html                       ← Home page
            │   ├── events/
            │   │   ├── list.html                    ← Event listing
            │   │   └── detail.html                  ← Event detail + register
            │   ├── admin/
            │   │   ├── dashboard.html
            │   │   ├── events.html
            │   │   ├── event-form.html              ← Create/Edit form
            │   │   ├── registrations.html
            │   │   └── event-registrations.html
            │   └── auth/
            │       └── login.html
            └── static/
                ├── css/style.css
                └── js/main.js
```

---

## ⚙️ Prerequisites

Make sure these are installed before you start:

| Requirement | Version | Check command |
|---|---|---|
| Java JDK | 17 or 21 | `java -version` |
| Maven | 3.8+ | `mvn -version` |
| MySQL Server | 8.0+ | `mysql --version` |
| Git (optional) | any | `git --version` |

---

## 🚀 Step-by-Step Setup

### Step 1 — Clone / Download

```bash
# Option A: If using Git
git clone https://github.com/your-repo/campus-events.git
cd campus-events

# Option B: If you downloaded the ZIP
unzip campus-events.zip
cd campus-events
```

---

### Step 2 — Create the MySQL Database

Open your MySQL client (Workbench, DBeaver, or terminal):

```sql
CREATE DATABASE campus_events
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
```

Then **optionally** run the full seed script for schema + sample data:

```bash
mysql -u root -p campus_events < src/main/resources/schema.sql
```

> **Note**: If you skip the SQL script, Spring Boot will auto-create the tables on first run using `spring.jpa.hibernate.ddl-auto=update`, and the `DataInitializer` bean will seed the admin user and sample events automatically.

---

### Step 3 — Configure Database Connection

Open `src/main/resources/application.properties` and update these lines:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/campus_events?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root          # ← your MySQL username
spring.datasource.password=yourpassword  # ← your MySQL password
```

---

### Step 4 — Build the Project

```bash
mvn clean package -DskipTests
```

Expected output: `BUILD SUCCESS`

---

### Step 5 — Run the Application

```bash
# Option A: Using Maven Spring Boot plugin
mvn spring-boot:run

# Option B: Using the built JAR
java -jar target/campus-events-1.0.0.jar
```

You will see output like:
```
✅ Default admin created: admin / admin123
✅ Seeded 8 sample events.
...
Tomcat started on port(s): 8080
```

---

### Step 6 — Open in Browser

| URL | Description |
|---|---|
| `http://localhost:8080/` | Public home page |
| `http://localhost:8080/events` | All events (search & filter) |
| `http://localhost:8080/events/1` | Single event detail page |
| `http://localhost:8080/auth/login` | Admin login page |
| `http://localhost:8080/admin/dashboard` | Admin dashboard (requires login) |

**Default admin credentials:**
- Username: `admin`
- Password: `admin123`

> ⚠️ Change these credentials after your first login in production!

---

## 🗄️ Database Tables

### `events`
| Column | Type | Description |
|---|---|---|
| id | BIGINT PK | Auto-increment |
| title | VARCHAR(150) | Event name |
| description | TEXT | Full description |
| date | DATE | Event date |
| time | TIME | Event time |
| venue | VARCHAR(200) | Location |
| category | VARCHAR(50) | Enum: ACADEMIC, SPORTS, CULTURAL, TECH, WORKSHOP, SEMINAR, SOCIAL, CAREER, OTHER |
| max_attendees | INT | Maximum seats |

### `registrations`
| Column | Type | Description |
|---|---|---|
| id | BIGINT PK | Auto-increment |
| event_id | BIGINT FK | References events(id) |
| student_name | VARCHAR(100) | Full name |
| student_email | VARCHAR(150) | Email (unique per event) |
| student_id | VARCHAR(20) | Campus ID |
| registered_at | DATETIME | Timestamp |

### `admin`
| Column | Type | Description |
|---|---|---|
| id | BIGINT PK | Auto-increment |
| username | VARCHAR(50) | Unique username |
| password | VARCHAR(255) | BCrypt hash |
| role | VARCHAR(50) | ROLE_ADMIN |

---

## 🔒 Security Notes

- Admin routes (`/admin/**`) are protected with Spring Security.
- Passwords are BCrypt-hashed (never stored in plain text).
- CSRF protection is enabled for all form submissions.
- Students do not need an account to register for events.

---

## 🧪 Running Tests

```bash
mvn test
```

---

## 🛑 Troubleshooting

| Problem | Solution |
|---|---|
| `Communications link failure` | MySQL is not running. Start it with `sudo service mysql start` or via MySQL Workbench. |
| `Access denied for user 'root'` | Wrong credentials in `application.properties`. Check username/password. |
| `Port 8080 already in use` | Change `server.port=8081` in `application.properties`. |
| `java: error: release version 17 not supported` | Install JDK 17: `sdk install java 17` or download from adoptium.net. |
| Admin page shows 403 | Make sure you are logged in at `/auth/login` first. |
| Events not showing | Run the SQL seed script or restart the app (DataInitializer runs on startup). |

---

## 📝 Customisation

- **Change admin password**: Hash a new password with BCryptPasswordEncoder and update the `admin` table, or modify `DataInitializer.java`.
- **Add event categories**: Add a new value to `Event.Category` enum and add a matching CSS class in `style.css`.
- **Production database**: Change `ddl-auto=update` to `ddl-auto=validate` and set strong credentials.
- **Email notifications**: Add Spring Mail dependency and inject `JavaMailSender` into `RegistrationService`.

---

## 📄 License

MIT License — free to use, modify, and distribute.
