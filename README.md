# 💼 Dev Job Application – Job Portal

A full-stack Job Portal application built using **Java 21, Spring Boot 4.1.1, Spring Security, Spring Data JPA, Hibernate, Thymeleaf, and MySQL**.

The application provides dedicated experiences for **Job Seekers** and **Recruiters**. Recruiters can create and manage job postings, while job seekers can discover jobs, filter opportunities, submit applications, and save jobs for later.

The project also implements **JWT-based authentication for REST APIs**, alongside the existing session-based authentication for the Thymeleaf web application.

This project is actively developed to practise real-world Java backend development, REST API development, authentication, authorization, persistence, entity relationships, and secure application design.

---

## 🚀 Project Overview

Dev Job Application connects recruiters and job seekers through a centralized job portal.

### 👥 User Roles

- **Job Seeker:** Creates a profile, explores and filters job opportunities, views job details, applies for jobs, and saves jobs.
- **Recruiter:** Creates a recruiter profile, uploads a profile photo, publishes job postings, and views recruiter dashboard information, including candidate counts.

## ✨ Implemented Features

### 1. User Authentication & Authorization

- User registration with email validation.
- Login and logout functionality.
- Spring Security-based authentication.
- Role/authority-based access for Job Seekers and Recruiters.
- Custom authentication provider.
- Custom authentication success handler.
- Protected routes and role-specific user experiences.
- Thymeleaf Spring Security integration.

### 2. JWT Authentication & REST APIs

- JWT token generation using the JJWT library.
- REST API login using email and password.
- REST API registration with input validation.
- Stateless authentication for REST API endpoints.
- Custom JWT authentication filter using `OncePerRequestFilter`.
- Bearer token validation through the Authorization header.
- Token expiration and signature verification.
- Role-based authorization using Spring Security authorities.
- Separate security filter chains for web and REST API requests.
- DTO-based API request and response handling.

**Authentication architecture:**

- Thymeleaf web application uses session-based authentication.
- REST APIs use stateless JWT-based authentication.
- Public authentication endpoints allow users to register and log in without an existing JWT.
- Protected API endpoints require a valid JWT access token.

### 3. Current Authenticated User API

- Retrieve the currently authenticated user's information.
- Identify the user through the email stored in the JWT subject.
- Retrieve the corresponding Job Seeker or Recruiter profile.
- Return role-specific profile information using DTOs.
- Avoid exposing JPA entities and sensitive user information in API responses.

**Implemented endpoint:**

`GET /api/users/me`

### 4. Recruiter Profile Management

- Create and persist recruiter profiles.
- Associate recruiter profiles with registered user accounts.
- Upload recruiter profile photos.
- Store uploaded profile images in user-specific directories.

### 5. Recruiter Job Management

- Create and publish job postings.
- Associate job postings with the logged-in recruiter.
- Edit existing job postings.
- Persist job information using Spring Data JPA.
- Capture job title, description, employment type, salary, work mode, company, location, and posted date.

### 6. Recruiter Dashboard

- Dedicated recruiter dashboard.
- Display jobs posted by the logged-in recruiter.
- Retrieve recruiter-specific job information.
- Display the number of candidates associated with each job.
- Retrieve aggregated job information using native SQL queries.
- Use Spring Data JPA interface projections and custom DTOs.

### 7. Job Seeker Profile Management

- Create and update a job seeker profile.
- Associate the profile with the registered user account.
- Manage profile information and skills.
- Upload profile photo and resume files.
- Store uploaded files in user-specific directories.

### 8. Candidate Dashboard & Job Discovery

- Dedicated candidate dashboard for job seekers.
- Search job postings by job title and location.
- Filter jobs by employment type:
    - Full-Time
    - Part-Time
    - Freelance
- Filter jobs by work mode:
    - Remote-Only
    - Office-Only
    - Partial-Remote
- Filter jobs by posting date:
    - Today
    - Last 7 days
    - Last 30 days
- View job details using job-specific URLs.

### 9. Job Application Management

- Submit a job application for a selected job.
- Associate each application with the logged-in job seeker profile and selected job posting.
- Record the application date.
- Retrieve applications by job seeker or job posting.
- Identify jobs that the current job seeker has already applied for.
- Enforce a unique database constraint for a user-job application pair.

### 10. Saved Jobs

- Save job postings for later reference.
- Associate saved jobs with the logged-in job seeker.
- View saved jobs on a dedicated **Saved Jobs** page.
- Navigate from a saved job to its job details.
- Identify jobs that have already been saved.
- Enforce a unique database constraint for a user-job saved record.

---

## 🔐 REST API Documentation

The application provides REST endpoints under `/api/**`.

### Authentication Endpoints

| Method | Endpoint | Description | Authentication |
|---|---|---|---|
| POST | `/api/auth/register` | Register a new user | Public |
| POST | `/api/auth/login` | Authenticate and generate JWT | Public |
| GET | `/api/users/me` | Retrieve authenticated user and profile | Bearer Token |

### 1. Register User

`POST /api/auth/register`

Example request:

```json
{
    "email": "user@example.com",
    "password": "StrongPassword123",
    "userTypeId": 2
}
```

User type IDs:

| ID | Role |
|---|---|
| 1 | Recruiter |
| 2 | Job Seeker |

A successful registration returns `201 Created`.

Registration and login are separate operations.

### 2. Login

`POST /api/auth/login`

Example request:

```json
{
    "email": "user@example.com",
    "password": "StrongPassword123"
}
```

Example response:

```json
{
    "accessToken": "your-jwt-access-token",
    "tokenType": "Bearer",
    "expiresIn": 900
}
```

The access token is valid for 15 minutes.

### 3. Get Current User

`GET /api/users/me`

Add the following header:

```http
Authorization: Bearer <your-jwt-access-token>
```

Example response for a Job Seeker:

```json
{
    "userId": 19,
    "email": "jobseeker@example.com",
    "role": "Job Seeker",
    "profile": {
        "firstName": "Ankit",
        "lastName": "Thakur",
        "city": "Mumbai",
        "country": "India",
        "employmentType": "Full-Time"
    }
}
```

The profile response contains role-specific fields. Recruiters receive recruiter profile information, while Job Seekers receive job seeker profile information.

### Authentication and Authorization

- Missing or invalid JWT: `401 Unauthorized`.
- Authenticated user without the required role: `403 Forbidden`.
- Valid authenticated request: `200 OK`, when the requested resource is available.

---

## 🛠️ Technology Stack

### Backend

- Java 21
- Spring Boot 4.1.1
- Spring Security 7.1.1
- Spring Data JPA
- Hibernate ORM
- JJWT 0.13.0
- JDBC
- Maven

### Frontend

- HTML5
- CSS3
- JavaScript
- Thymeleaf
- Bootstrap 5.3.8
- jQuery
- Font Awesome

### Database

- MySQL
- Spring Data JPA
- Hibernate ORM

### Development Tools

- IntelliJ IDEA
- Git & GitHub
- Maven
- MySQL Workbench
- Postman

---

## 🏗️ Application Architecture

The application follows a layered MVC architecture, separating controllers, services, repositories, configuration, DTOs, security components, and entities.

```text
src/main/java/com/ankit/jobportal/
│
├── config/
│   └── Security configuration
│
├── controller/
│   ├── UsersController
│   ├── JobPostActivityController
│   ├── RecruiterProfileController
│   ├── JobSeekerProfileController
│   ├── JobSeekerApplyController
│   ├── JobSeekerSaveController
│   │
│   └── api/
│       ├── AuthController
│       └── UserApiController
│
├── dto/
│   ├── auth/
│   │   ├── AuthRequest
│   │   ├── AuthResponse
│   │   └── RegisterRequest
│   │
│   └── user/
│       ├── CurrentUserResponse
│       ├── JobSeekerProfileResponse
│       └── RecruiterProfileResponse
│
├── entity/
│   ├── Users
│   ├── UsersType
│   ├── RecruiterProfile
│   ├── JobSeekerProfile
│   ├── JobPostActivity
│   ├── JobCompany
│   ├── JobLocation
│   ├── JobSeekerApply
│   ├── JobSeekerSave
│   ├── RecruiterJobDto
│   └── IRecruiterJob
│
├── repository/
│   ├── UsersRepository
│   ├── RecruiterProfileRepository
│   ├── JobSeekerProfileRepository
│   ├── JobPostActivityRepository
│   ├── JobSeekerApplyRepository
│   └── JobSeekerSaveRepository
│
├── security/
│   ├── JwtService
│   └── JwtAuthenticationFilter
│
├── services/
│   ├── UsersService
│   ├── UsersTypeService
│   ├── RecruiterProfileService
│   ├── JobSeekerProfileService
│   ├── JobPostActivityService
│   ├── JobSeekerApplyService
│   └── JobSeekerSaveService
│
└── util/
    └── FileUploadUtil
```

*Note: This is an overview of the main components. Refer to the repository for the complete source structure.*

---

## ⚙️ Getting Started

### Prerequisites

Make sure you have installed:

- JDK 21
- MySQL Server
- IntelliJ IDEA or Eclipse
- Git
- Maven (or use the included Maven Wrapper)

### 1. Clone the Repository

```bash
git clone https://github.com/ankitraghav321/Dev-Job-Application.git

cd Dev-Job-Application
```

### 2. Create the Database

Open MySQL Workbench or your MySQL terminal and execute:

```sql
CREATE DATABASE jobportal;
```

### 3. Configure Database Connection

Open `src/main/resources/application.properties` and configure the MySQL connection:

```properties
spring.application.name=jobportal

spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/jobportal}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

Set the following environment variables in your IDE or operating system:

- `DB_URL` (optional if using the default URL)
- `DB_USERNAME`
- `DB_PASSWORD`

### 4. Configure JWT Secret

The application uses an environment variable for the JWT signing secret.

Add the following properties:

```properties
jwt.secret=${JWT_SECRET}
jwt.expiration=900000
```

Set `JWT_SECRET` as an environment variable.

Use a securely generated Base64-encoded secret with sufficient key strength for HS256 signing.

**Important security practices:**

- Never hardcode the actual JWT secret in source code.
- Never commit JWT secrets or database credentials to GitHub.
- Do not share access tokens or signing keys publicly.
- If a signing secret is exposed, generate a new one.

### 5. Run the Application

Using Maven Wrapper on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Alternatively, using installed Maven:

```bash
mvn spring-boot:run
```

### 6. Access the Application

Open:

```text
http://localhost:8080
```

Register an account, log in, and explore the functionality available to the account's assigned role.

---

## 🔐 Security Implementation

The application uses Spring Security with separate authentication strategies for web pages and REST APIs.

### Web Application Security

- Custom login page and authentication provider.
- Custom authentication success handler.
- Session-based authentication.
- Role/authority-based access control.
- Protected application routes.
- Logout handling.
- Thymeleaf Spring Security integration.

### REST API Security

- Stateless authentication using JWT.
- JWT creation and signature verification.
- Custom JWT authentication filter.
- Bearer token authentication.
- Token expiration validation.
- Public registration and login endpoints.
- Protected REST API endpoints.
- Role-based authorization using Spring Security authorities.
- DTO-based API responses to control exposed data.

### Hybrid Security Architecture

```text
                 Incoming Request
                        |
                        v
                 Spring Security
                        |
              +---------+---------+
              |                   |
           /api/**             Web URLs
              |                   |
              v                   v
        JWT Security        Session Security
              |                   |
       Bearer Token          Form Login
              |                   |
              v                   v
       Stateless API        Thymeleaf Pages
```

---

## 🗄️ Database & Data Access

The application uses MySQL as its relational database. Spring Data JPA and Hibernate handle entity persistence and database operations.

Data access techniques used in the project include:

- Repository methods for retrieving job applications and saved jobs by job seeker or job posting.
- Entity relationships connecting users, profiles, job postings, applications, and saved jobs.
- One-to-one relationships between users and their profiles.
- Unique constraints to prevent duplicate application and saved-job records for the same user-job pair.
- Native SQL queries and `COUNT()` aggregation for recruiter dashboard statistics.
- Interface-based projections and DTOs for transferring aggregated dashboard data.
- Transaction management for operations involving user registration and profile creation.

---

## 🗺️ Roadmap

Potential future improvements:

- [ ] Job search pagination and sorting.
- [ ] Application status tracking (Pending, Reviewed, Shortlisted, Rejected).
- [ ] Recruiter view of applicant profiles and resumes.
- [ ] Recruiter update and delete job postings.
- [ ] Remove jobs from the saved-jobs list.
- [ ] Update authenticated user profile through REST APIs.
- [ ] Additional REST APIs for job search, applications, and saved jobs.
- [ ] Improved validation and centralized exception handling.
- [ ] Unit and integration testing.
- [ ] Refresh token implementation.
- [ ] Email notifications for application updates.

---

## 🎯 Learning Objectives

Through this project, I am gaining practical experience in:

- Java backend development and Spring Boot.
- Spring Security authentication and authorization.
- JWT-based authentication and stateless REST API security.
- Spring Data JPA and Hibernate.
- Entity relationships, constraints, and database mapping.
- Repository, service, and controller layers.
- REST API development and HTTP status codes.
- Native SQL queries, JPA projections, and DTOs.
- MVC architecture and Thymeleaf server-side rendering.
- Session-based and token-based authentication.
- File upload and storage.
- Search and filtering workflows.
- Job application and saved-job workflows.
- Maven dependency management.
- Postman API testing.
- Debugging and troubleshooting.

---

## 👨‍💻 Author

**Ankit Raghav**

Java Backend Developer | Spring Boot | Spring Security | Hibernate | MySQL | REST APIs | JWT

- GitHub: [ankitraghav321](https://github.com/ankitraghav321)

## 📌 Project Status

**Active Development 🚧**

The project is being developed incrementally, with new features and improvements added regularly.

---

⭐ If you find this project interesting, feel free to explore the repository and share your feedback.