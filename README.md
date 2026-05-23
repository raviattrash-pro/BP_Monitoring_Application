# <p align="center">🩺 PulseCare: Premium Cardiovascular Telemetry & Family Health Suite</p>

<p align="center">
  <img src="https://img.shields.io/badge/Frontend-Vercel-000000?style=for-the-badge&logo=vercel&logoColor=white" alt="Vercel">
  <img src="https://img.shields.io/badge/Backend-Render-46E3B7?style=for-the-badge&logo=render&logoColor=black" alt="Render">
  <img src="https://img.shields.io/badge/Spring_Boot-3.2.2-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white" alt="Spring Boot">
  <img src="https://img.shields.io/badge/React-18-20232A?style=for-the-badge&logo=react&logoColor=61DAFB" alt="React">
  <img src="https://img.shields.io/badge/Database-TiDB_Serverless-F35C2B?style=for-the-badge&logo=pingcap&logoColor=white" alt="TiDB Cloud">
  <img src="https://img.shields.io/badge/Messaging-Twilio_WhatsApp-F22F46?style=for-the-badge&logo=twilio&logoColor=white" alt="Twilio WhatsApp">
</p>

<p align="center">
  <strong>PulseCare</strong> is an enterprise-grade, privacy-first personal health telemetry suite and care coordinator. Developed for patients, families, and clinical audit, it provides real-time cardiovascular tracking, intelligent clinical guidelines-compliant telemetry average assessments, automated Twilio WhatsApp reminder scheduling, and a secure medical document repository.
</p>

---

<p align="center">
  <img src="./assets/images/hero.png" alt="PulseCare App Hero" width="90%" style="border-radius: 12px; border: 1px solid #2d3748; box-shadow: 0 4px 20px rgba(0,0,0,0.15);"/>
</p>

---

## 📖 Table of Contents
- [✨ Core Capabilities & Modules](#-core-capabilities--modules)
- [📸 Visual Tour](#-visual-tour)
- [🏗️ Architectural Blueprint (HLD)](#-architectural-blueprint-hld)
- [🔍 Detailed System Interaction (LLD)](#-detailed-system-interaction-lld)
  - [📐 Database Schema Design (ERD)](#-database-schema-design-erd)
  - [🔒 Security & Authentication Flow](#-security--authentication-flow)
- [🌐 Unified API Gateway Reference](#-unified-api-gateway-reference)
  - [🌍 Public Endpoints](#-public-endpoints)
  - [👤 User Endpoints](#-user-endpoints)
  - [🛡️ Admin Endpoints](#-admin-endpoints)
- [💻 Developer Runbook & Setup](#-developer-runbook--setup)
  - [⚙️ Local Installation](#-local-installation)
  - [🐳 Docker Setup](#-docker-setup)
- [🚀 Cloud Deployment Blueprint](#-cloud-deployment-blueprint)
- [🛡️ Security Architecture Standards](#-security-architecture-standards)
- [🔧 Troubleshooting & Operations](#-troubleshooting--operations)

---

## ✨ Core Capabilities & Modules

| Module | Technical Summary | Capabilities |
| :--- | :--- | :--- |
| **📊 Cardiovascular Telemetry** | Time-series charting with Recharts. CSV upload/download parser. | Interactive charts tracking Systolic, Diastolic, Heart Rate, and Blood Sugar trends over time. CSV bulk import/export. |
| **🧮 Clinical Avg Calculator** | AHA/ACC guidelines classification algorithms. | Input multiple readings over a customized date range to determine precise, normalized blood pressure stage. |
| **💊 Care Hub Suite** | Relational tracking for full patient case management. | Track medications (with active low-stock pill indicators), log doctor appointments with follow-up notifications, maintain multiple family health profiles, monitor key lab metrics (HbA1c, Cholesterol), and secure Emergency Profiles (blood groups, drug allergies, primary physician, insurance). |
| **📂 Health Document Vault** | Base64 binary object storage engine. | Save and view physical prescriptions, scans, bills, and medical lab reports directly in-app. |
| **💬 Twilio Care Reminders** | Async Spring Scheduler with Twilio Sandbox. | Configure morning and evening notification hours to receive check-up telemetry reminders on WhatsApp. |
| **🛡️ Administrative Control** | RBAC, Audit Metrics, Password enforcement. | Global user audits, password reset triggers, forced password change cycles, and centralized telemetry statistics. |

---

## 📸 Visual Tour

<p align="center">
  <img src="./assets/images/dashboard.png" width="31%" alt="Interactive Dashboard" style="border-radius: 8px; border: 1px solid #2d3748;" /> &nbsp;&nbsp;
  <img src="./assets/images/calculator.png" width="31%" alt="Smart BP Calculator" style="border-radius: 8px; border: 1px solid #2d3748;" /> &nbsp;&nbsp;
  <img src="./assets/images/reminder.png" width="31%" alt="WhatsApp Reminders" style="border-radius: 8px; border: 1px solid #2d3748;" />
</p>


---

## 🏗️ Architectural Blueprint (HLD)

PulseCare leverages a modern decoupled cloud topology. The client-side is a lightweight, responsive React PWA optimized for offline-ready installs, and the server-side is a containerized Spring Boot REST engine operating in a stateless configuration.

```mermaid
graph TB
    subgraph Client ["Client Interface (PWA / SPA)"]
        ReactClient["React 18 SPA (Vercel PWA)"]
        LocalStorage["JWT & User Cache (Local Storage)"]
        ReactClient <--> LocalStorage
    end

    subgraph Gateway ["Edge & Routing"]
        CORS["CORS Protection / Filter Policy"]
        ReactClient -->|HTTPs Request + JWT Bearer| CORS
    end

    subgraph ServiceLayer ["Stateless Backend (Render Container)"]
        JwtFilter["Security Context (JwtFilter)"]
        SpringSecurity["Spring SecurityConfig"]
        Controller["REST Controllers (Auth, Bp, Reminder, CareHub, Admin)"]
        Service["Services Layer (Business & Logic Engine)"]
        
        CORS --> JwtFilter
        JwtFilter --> SpringSecurity
        SpringSecurity --> Controller
        Controller --> Service
    end

    subgraph CloudServices ["Persistent & Third-Party Services"]
        DB[(TiDB Serverless Cloud DB)]
        TwilioAPI[Twilio WhatsApp Messaging Gateway]
        
        Service <-->|JPA/Hibernate - TLS 1.3| DB
        Service -->|Twilio HTTP REST Client| TwilioAPI
    end

    style ReactClient fill:#20232a,stroke:#61dafb,stroke-width:2px,color:#fff
    style DB fill:#1c1d21,stroke:#f35c2b,stroke-width:2px,color:#fff
    style TwilioAPI fill:#f22f46,stroke:#fff,stroke-width:1px,color:#fff
    style ServiceLayer fill:#1e1e24,stroke:#6db33f,stroke-width:2px,color:#fff
```

---

## 🔍 Detailed System Interaction (LLD)

### 📐 Database Schema Design (ERD)

The database design uses a relational model optimized for clean referential integrity, with standard indexing on high-frequency keys such as `user_id` and `email`.

```mermaid
erDiagram
    USERS ||--o| EMERGENCY_PROFILES : "has emergency profile"
    USERS ||--o| REMINDER_SETTINGS : "manages reminders"
    USERS ||--o{ BP_READINGS : "records readings"
    USERS ||--o{ MEDICATIONS : "tracks prescriptions"
    USERS ||--o{ APPOINTMENTS : "schedules visits"
    USERS ||--o{ FAMILY_MEMBERS : "tracks family members"
    USERS ||--o{ LAB_REPORTS : "logs lab reports"
    USERS ||--o{ HEALTH_DOCUMENTS : "stores files"

    USERS {
        Long id PK
        String name "nullable=false, len=100"
        String email "unique, nullable=false, len=100"
        String password "nullable=false"
        String role "nullable=false, len=20"
        LocalDateTime createdAt
        Boolean mustChangePassword
    }

    BP_READINGS {
        Long id PK
        Integer systolic "nullable=false"
        Integer diastolic "nullable=false"
        Integer heartRate
        Integer bloodSugar
        Integer oxygenSaturation
        Double bodyTemperature
        Double weightKg
        String notes "len=1000"
        String symptoms "len=1000"
        String timeOfDay "Enum: MORNING, NIGHT"
        LocalDate readingDate "nullable=false"
        Long userId FK "nullable=false"
    }

    MEDICATIONS {
        Long id PK
        String name "nullable=false, len=150"
        String dosage "len=100"
        String frequency "len=120"
        String timeSchedule "len=120"
        String instructions "len=1000"
        Integer remainingCount
        Integer refillThreshold
        LocalDate startDate
        LocalDate endDate
        Boolean active "nullable=false"
        Long userId FK "nullable=false"
    }

    APPOINTMENTS {
        Long id PK
        String doctorName "nullable=false, len=120"
        String specialty "len=120"
        LocalDateTime appointmentDateTime "nullable=false"
        String location "len=180"
        String purpose "len=220"
        LocalDate followUpDate
        String status "Enum: UPCOMING, COMPLETED, CANCELLED"
        String notes "len=1000"
        Long userId FK "nullable=false"
    }

    FAMILY_MEMBERS {
        Long id PK
        String name "nullable=false, len=120"
        String relation "len=80"
        Integer age
        String bloodGroup "len=10"
        String conditions "len=1000"
        String medications "len=1000"
        String notes "len=1000"
        Long userId FK "nullable=false"
    }

    LAB_REPORTS {
        Long id PK
        String testName "nullable=false, len=120"
        String resultValue "len=80"
        String unit "len=20"
        String normalRange "len=80"
        LocalDate reportDate "nullable=false"
        String labName "len=120"
        String category "len=80"
        String notes "len=1000"
        Long userId FK "nullable=false"
    }

    HEALTH_DOCUMENTS {
        Long id PK
        String title "nullable=false, len=150"
        String category "Enum: APPOINTMENT, PRESCRIPTION, BILL..."
        String fileName "nullable=false, len=255"
        String mimeType "nullable=false, len=100"
        String content "LONGTEXT (Base64) LOB"
        LocalDate documentDate
        String notes "len=1000"
        LocalDateTime createdAt "nullable=false"
        Long userId FK "nullable=false"
    }

    EMERGENCY_PROFILES {
        Long id PK
        String bloodGroup "len=10"
        String allergies "len=1200"
        String chronicConditions "len=1200"
        String contactName "len=120"
        String contactPhone "len=40"
        String contactRelation "len=80"
        String insuranceProvider "len=120"
        String insurancePolicyNumber "len=80"
        String doctorName "len=120"
        String doctorPhone "len=40"
        String notes "len=1200"
        Long userId FK "nullable=false, unique=true"
    }

    REMINDER_SETTINGS {
        Long id PK
        String phoneNumber "len=20"
        String morningTime "len=5"
        String nightTime "len=5"
        Boolean enabled "nullable=false"
        Long userId FK "nullable=false, unique=true"
    }
```

### 🔒 Security & Authentication Flow

Standard stateless request filter sequencing showing how JWT verification secures resources.

```mermaid
sequenceDiagram
    autonumber
    actor User as "React Client (PWA)"
    participant Sec as "JwtFilter (Security)"
    participant Context as "SecurityContext"
    participant Controller as "REST Controller"
    participant DB as "TiDB Database"


    User->>Sec: HTTP Request + Authorization Header [Bearer <token>]
    alt Token Missing or Invalid
        Sec-->>User: HTTP 401 Unauthorized
    else Token Present and Validated
        Sec->>Context: Populate Authentication Details (Username/Email & Authorities)
        Context->>Controller: Route Request to Handler
        Controller->>DB: Perform SQL Transactions (JPA)
        DB-->>Controller: Return Database Entity Data
        Controller-->>User: Return HTTP 200 OK + JSON Response Body
    end
```

---

## 🌐 Unified API Gateway Reference

### 🌍 Public Endpoints (No Auth Required)

| Method | Endpoint | Payload Type | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | JSON (`RegisterRequest`) | Register a new system account. |
| `POST` | `/api/auth/login` | JSON (`AuthRequest`) | Authenticate credentials & retrieve JWT token. |
| `GET` | `/api/public/health` | None | Verify server and database connectivity status. |
| `GET` | `/api/public/stats` | None | Fetch total system users and readings. |

### 👤 User Endpoints (JWT Required)

| Component | Method | Endpoint | Description |
| :--- | :--- | :--- | :--- |
| **Cardio Readings** | `GET` | `/api/bp` | Fetch entire BP telemetry records for user. |
| | `POST` | `/api/bp` | Record a new BP, heart rate, or blood sugar reading. |
| | `PUT` | `/api/bp/{id}` | Edit an existing BP telemetry record. |
| | `DELETE` | `/api/bp/{id}` | Delete a telemetry record. |
| | `GET` | `/api/bp/export` | Download CSV format of user recordings. |
| | `POST` | `/api/bp/import` | Upload a CSV file to bulk import readings. |
| **Reminders** | `GET` | `/api/reminder` | Retrieve active Twilio reminder hours. |
| | `PUT` | `/api/reminder` | Update settings and WhatsApp phone targets. |
| | `DELETE` | `/api/reminder` | Turn off notifications and clear schedule fields. |
| **Medications** | `GET` | `/api/medications` | Fetch current prescriptions and counts. |
| | `POST` | `/api/medications` | Add a new medication and stock metadata. |
| | `DELETE` | `/api/medications/{id}` | Remove a medication. |
| **Appointments** | `GET` | `/api/appointments` | Fetch schedule of medical visits. |
| | `POST` | `/api/appointments` | Book/Save a new appointment. |
| **Family Profiles** | `GET` | `/api/family-members` | Fetch family member clinical cards. |
| | `POST` | `/api/family-members` | Add a new family member record. |
| **Lab Reports** | `GET` | `/api/lab-reports` | Retrieve list of recorded test metrics. |
| | `POST` | `/api/lab-reports` | Save a new blood or diagnostic test report. |
| **Emergency** | `GET` | `/api/emergency-profile` | Get the critical emergency summary details. |
| | `PUT` | `/api/emergency-profile` | Update blood group, physician, or emergency contacts. |
| **Doc Vault** | `GET` | `/api/documents` | Retrieve list of prescription & scan files. |
| | `POST` | `/api/documents` | Upload a base64 encoded document file. |
| | `DELETE` | `/api/documents/{id}` | Remove a stored medical file. |

### 🛡️ Admin Endpoints (Admin Authorities Required)

| Method | Endpoint | Payload Type | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/admin/stats` | None | Retrieve global platform diagnostics and high BP metrics. |
| `GET` | `/api/admin/users` | None | Fetch profile summary of all users. |
| `GET` | `/api/admin/users/{id}` | None | View details of a specific user. |
| `PUT` | `/api/admin/users/{id}/reset-password` | JSON (`Map<String,String>`) | Admin-triggered password reset (enforces password change on login). |

---

## 💻 Developer Runbook & Setup

### Prerequisites
*   **Java**: JDK 17 (OpenJDK or Oracle)
*   **Build Engine**: Apache Maven 3.8+
*   **Runtime Environment**: Node.js v18.0.0+ / npm 9.0.0+
*   **Database**: TiDB Serverless, MySQL 8.0+, or PostgreSQL 14+

### ⚙️ Local Installation

#### 1. Database Configuration
Create a schema/database named `test` (or your preferred target) on your local engine.

#### 2. Backend Startup
1. Navigate to the backend directory:
   ```bash
   cd backend
   ```
2. Configure settings in `src/main/resources/application.properties` (or set environment variables):
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/test?useSSL=false&serverTimezone=UTC
   spring.datasource.username=root
   spring.datasource.password=yourpassword
   spring.jpa.hibernate.ddl-auto=update
   jwt.secret=MySuperSecretSignatureKeyWithAtLeast256BitsOfLengthMustBeHere
   ```
3. Run the Spring Boot process:
   ```bash
   mvn spring-boot:run
   ```

#### 3. Frontend Startup
1. Navigate to the frontend directory:
   ```bash
   cd frontend
   ```
2. Set up local configurations:
   Create a `.env` file in `frontend/` directory:
   ```env
   VITE_API_URL=http://localhost:8080
   ```
3. Install node packages & launch:
   ```bash
   npm install
   npm run dev
   ```
4. Access the client portal at `http://localhost:5173`.

---

### 🐳 Docker Setup

For running both services or deploying onto cloud environments supporting containerized workloads:

```bash
# Build the Spring Boot container image locally
docker build -t bpdashboard-backend:latest .

# Run the container mapping backend port 8080
docker run -p 8080:8080 \
  -e DB_URL=jdbc:mysql://host.docker.internal:3306/test \
  -e DB_USERNAME=root \
  -e DB_PASSWORD=yourpassword \
  -e JWT_SECRET=MySuperSecretSignatureKeyWithAtLeast256BitsOfLengthMustBeHere \
  bpdashboard-backend:latest
```

---

## 🚀 Cloud Deployment Blueprint

Detailed configuration setups for deploying PulseCare on Render, Vercel, and TiDB Cloud:

> [!IMPORTANT]
> The full, step-by-step pipeline configurations are kept updated in our dedicated:
> 👉 **[Deployment Playbook (README_DEPLOY.md)](./README_DEPLOY.md)**

### Deployment Overview
1. **DB Setup**: Set up a free Serverless Cluster on [TiDB Cloud](https://tidbcloud.com/).
2. **Backend Engine**: Launch a Web Service on [Render](https://render.com/) pointing to your repository, using `Docker` environment detection.
3. **Frontend PWA**: Deploy the React/Vite dashboard on [Vercel](https://vercel.com/) with framework preset `Vite` and root directory set to `frontend`.
4. **CORS Alignment**: Set `FRONTEND_URL` on Render to allow Vercel origins.

---

## 🛡️ Security Architecture Standards

PulseCare implements rigorous security controls to maintain medical records confidentiality:

*   **Credential Encryption**: Enforces high-entropy hashing via `BCryptPasswordEncoder` (strength level 10) on user authentication keys.
*   **State-independent Auth**: Employs stateless Json Web Tokens (JWT) signed with HMAC-SHA256 signature algorithms.
*   **Cross-Origin Policy (CORS)**: Employs dynamic server-side origin protection. Restricts requests to domain structures specified in the environment's `FRONTEND_URL`.
*   **Password Life Cycle**: Force-reset credentials flag triggers dynamic routing shifts to the `/force-password-change` page on client detection, locking out standard API access until security criteria are updated.

---

## 🔧 Troubleshooting & Operations

*   **Render Cold Starts**: On Render's Free tier, the backend container stops if inactive for 15 minutes. The initial client login/registration call will trigger a container spin-up, which may take ~60–90 seconds. A spinner indicator will appear on the frontend.
*   **Database connection failures (SSL)**: Secure cloud instances like TiDB Cloud require specific SSL parameters on connection pools. If database connection exceptions occur on startup, append `&sslMode=VERIFY_IDENTITY` to the JDBC URI in the variables environment.
*   **CORS Preflight failures (HTTP 403 / CORS Policy)**: Confirm that the `FRONTEND_URL` value configured on the Render control panel contains no trailing slashes (e.g. `https://bp-dashboard.vercel.app` and NOT `https://bp-dashboard.vercel.app/`).
*   **PWA Install Prompt is not displaying**: Mobile devices require safe environments to run PWA installers. Ensure that your Vercel deployment URL runs strictly under HTTPS for the install prompts to emerge.

---

<p align="center">
  Developed with ❤️ for secure, comprehensive health monitoring.
</p>
