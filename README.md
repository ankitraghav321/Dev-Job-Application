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
- Update recruiter profile information through the REST API.
- Support JSON profile updates and multipart profile updates.
- Upload optional recruiter profile photos through the REST API.
- Validate uploaded image content and file extensions.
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
- Update profile information and skills through the REST API.
- Support JSON profile updates and multipart profile updates.
- Upload optional resume and profile photo files through the REST API.
- Validate resume PDF content and supported image content.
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

All REST endpoints are available under `/api/**`. The REST API uses **stateless JWT authentication**. The existing Thymeleaf web application continues to use session-based authentication.

### API Summary

Base URL for local development: `http://localhost:8080`

| Method | Endpoint | Purpose | Authentication |
|---|---|---|---|
| POST | `/api/auth/register` | Register a Recruiter or Job Seeker | Public |
| POST | `/api/auth/login` | Authenticate and receive a JWT | Public |
| GET | `/api/users/me` | Get the authenticated user's details and role-specific profile | Bearer token |
| PUT | `/api/users/me/job-seeker-profile` | Update the authenticated Job Seeker profile using JSON | Job Seeker |
| PUT | `/api/users/me/job-seeker-profile` | Update the Job Seeker profile and optionally upload resume/photo | Job Seeker; multipart |
| PUT | `/api/users/me/recruiter-profile` | Update the authenticated Recruiter profile using JSON | Recruiter |
| PUT | `/api/users/me/recruiter-profile` | Update the Recruiter profile and optionally upload a profile photo | Recruiter; multipart |

The two `PUT` routes for each profile use the same URL. Spring selects the appropriate handler based on the request `Content-Type`.

### Authentication and Authorization

- Registration and login are public endpoints.
- For protected endpoints, send the JWT in the `Authorization` header:
  ```http
  Authorization: Bearer <your-jwt-access-token>
  ```
- A Job Seeker token is required for Job Seeker profile updates.
- A Recruiter token is required for Recruiter profile updates.
- The API uses the authorities `Job Seeker` and `Recruiter`.
- Missing or invalid authentication is expected to result in `401 Unauthorized`.
- An authenticated user without the required authority is expected to receive `403 Forbidden`.

### 1. Register User

`POST /api/auth/register`

Registers a new user account. Registration and login are separate operations.

**Request body (`application/json`):**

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

A successful registration returns `201 Created`. The user can then log in to obtain a JWT.

### 2. Login

`POST /api/auth/login`

Authenticates an existing user and returns an access token.

**Request body (`application/json`):**

```json
{
  "email": "user@example.com",
  "password": "StrongPassword123"
}
```

**Example response:**

```json
{
  "accessToken": "your-jwt-access-token",
  "tokenType": "Bearer",
  "expiresIn": 900
}
```

The configured token lifetime is 900 seconds (15 minutes). Use the returned `accessToken` as a Bearer token for protected API calls.

### 3. Get Current User

`GET /api/users/me`

Returns the currently authenticated user's account details and role-specific profile.

**Headers:**

```http
Authorization: Bearer <your-jwt-access-token>
```

**Illustrative Job Seeker response:**

```json
{
  "userId": 19,
  "email": "jobseeker@example.com",
  "role": "Job Seeker",
  "profile": {
    "firstName": "Ankit",
    "lastName": "Raghav",
    "city": "Mumbai",
    "country": "India",
    "employmentType": "Full-Time"
  }
}
```

The exact profile fields depend on the corresponding profile response DTO. Recruiters receive recruiter profile information; Job Seekers receive Job Seeker profile information.

### 4. Update Job Seeker Profile — JSON

`PUT /api/users/me/job-seeker-profile`

Updates the authenticated Job Seeker's profile fields and skills. Use this request when no files need to be uploaded.

**Headers:**

```http
Authorization: Bearer <job-seeker-jwt>
Content-Type: application/json
```

**Request body (`application/json`):**

```json
{
  "firstName": "Ankit",
  "lastName": "Raghav",
  "city": "Mumbai",
  "state": "Maharashtra",
  "country": "India",
  "workAuthorization": "H1 Visa",
  "employmentType": "Full-time",
  "skills": [
    {
      "name": "Java",
      "experienceLevel": "Advanced",
      "yearsOfExperience": "2"
    },
    {
      "name": "Spring Boot",
      "experienceLevel": "Intermediate",
      "yearsOfExperience": "1"
    }
  ]
}
```

| Field | Description |
|---|---|
| `firstName`, `lastName` | Job Seeker's name |
| `city`, `state`, `country` | Location details |
| `workAuthorization` | Work authorization information |
| `employmentType` | Preferred employment type |
| `skills` | List of skills associated with the profile |
| `skills[].name` | Skill name |
| `skills[].experienceLevel` | Skill proficiency level |
| `skills[].yearsOfExperience` | Experience with that skill |

The service assigns the profile fields from the request, so send the complete profile data you want to retain; a missing or `null` field can overwrite the existing value with `null`. The service clears and rebuilds the skills collection from the submitted list. Send the complete intended skill list; if `skills` is omitted or `null`, the existing skills are cleared.

### 5. Update Job Seeker Profile — Multipart (with optional files)

`PUT /api/users/me/job-seeker-profile`

Use `multipart/form-data` when updating profile information and uploading a resume, profile photo, or both.

**Authorization:** Job Seeker Bearer token.

In Postman, select **Body → form-data** and add:

| Key | Type | Required | Value |
|---|---|---|---|
| `profile` | Text | Yes | The Job Seeker profile JSON shown below |
| `resume` | File | No | Resume PDF |
| `profilePhoto` | File | No | Profile image |

For the `profile` part, set its part content type to `application/json` if your Postman version exposes that option. Do not manually set the overall `Content-Type` header; Postman must generate the multipart boundary.

**`profile` part example:**

```json
{
  "firstName": "Ankit",
  "lastName": "Raghav",
  "city": "Mumbai",
  "state": "Maharashtra",
  "country": "India",
  "workAuthorization": "H1 Visa",
  "employmentType": "Full-time",
  "skills": [
    {
      "name": "Java",
      "experienceLevel": "Advanced",
      "yearsOfExperience": "2"
    }
  ]
}
```

Files are optional. You can submit the profile JSON with no files, one file, or both files. Omitting a file leaves the currently stored file reference unchanged.

**Current file handling:**

- Resume uploads are validated as PDF files.
- Profile photos are validated as supported image files (JPEG/JPG or PNG).
- The configured maximum size for each upload is 5 MB.
- Files are stored in user-specific directories.
- The stored filename is returned in the profile response.

### 6. Update Recruiter Profile — JSON

`PUT /api/users/me/recruiter-profile`

Updates the authenticated Recruiter's profile when no file upload is required.

**Headers:**

```http
Authorization: Bearer <recruiter-jwt>
Content-Type: application/json
```

**Request body (`application/json`):**

```json
{
  "firstName": "Ankit",
  "lastName": "Raghav",
  "city": "Mumbai",
  "state": "Maharashtra",
  "country": "India",
  "company": "Example Technologies"
}
```

### 7. Update Recruiter Profile — Multipart (with optional profile photo)

`PUT /api/users/me/recruiter-profile`

Use `multipart/form-data` to update Recruiter details and optionally upload a profile photo.

**Authorization:** Recruiter Bearer token.

In Postman, select **Body → form-data** and add:

| Key | Type | Required | Value |
|---|---|---|---|
| `profile` | Text | Yes | Recruiter profile JSON |
| `profilePhoto` | File | No | Recruiter profile image |

Set the `profile` part content type to `application/json` if available. Do not manually set the overall multipart `Content-Type` header.

**`profile` part example:**

```json
{
  "firstName": "Ankit",
  "lastName": "Raghav",
  "city": "Mumbai",
  "state": "Maharashtra",
  "country": "India",
  "company": "Example Technologies"
}
```

The profile photo is optional. If omitted, the existing stored photo reference remains unchanged. Uploaded images are validated as JPEG/JPG or PNG, with a maximum size of 5 MB, and are stored in a directory specific to the Recruiter.

### Postman Testing Workflow

1. Call `POST /api/auth/register` to create a test account, using `userTypeId` `1` for Recruiter or `2` for Job Seeker.
2. Call `POST /api/auth/login` with that account's credentials.
3. Copy the `accessToken` from the response.
4. For protected endpoints, select **Authorization → Bearer Token** in Postman and paste the token.
5. Call `GET /api/users/me` to verify the authenticated account and role.
6. Use the matching role-specific profile update endpoint. Choose `application/json` when updating profile data only, or `multipart/form-data` when uploading files.
7. Verify the returned profile data and confirm uploaded files are present in the configured storage directory.

### API Scope

The endpoints listed above are the REST APIs implemented and tested in the current development stage. Job posting, job search, job application, saved-job and file-download REST endpoints are not included in this API list yet. Existing web application functionality for those areas is available through the Thymeleaf application.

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
│       ├── RecruiterProfileResponse
│       ├── JobSeekerProfileUpdateRequest
│       ├── RecruiterProfileUpdateRequest
│       └── SkillUpdateRequest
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
│   ├── FileStorageService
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

### 5. Configure File Storage

The upload root directory is configured through `JOB_PORTAL_UPLOAD_DIR`:

```properties
app.file-storage.location=${JOB_PORTAL_UPLOAD_DIR:.}
app.file-storage.job-seeker-directory=photos/candidate
```

Set `JOB_PORTAL_UPLOAD_DIR` to a writable directory on your machine or server. If it is not set, the configured default is the application working directory. Keep uploaded files outside source control; do not commit resumes, profile photos, or other user uploads.

**Important security practices:**

- Never hardcode the actual JWT secret in source code.
- Never commit JWT secrets or database credentials to GitHub.
- Do not share access tokens or signing keys publicly.
- If a signing secret is exposed, generate a new one.

### 6. Run the Application

Using Maven Wrapper on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Alternatively, using installed Maven:

```bash
mvn spring-boot:run
```

### 7. Access the Application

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
- [ ] File retrieval/download REST APIs for resumes and profile photos.
- [ ] Additional REST APIs for job posting, job search, applications, and saved jobs.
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
