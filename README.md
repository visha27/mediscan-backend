# MediScan – Backend REST API (Kotlin & Spring Boot)

Production-grade, modular REST API implemented in **Kotlin** with **Spring Boot 3** and **MongoDB Atlas**.

---

## 🚀 Key Technologies
- **Language**: Kotlin 1.9.25 (JVM 17)
- **Framework**: Spring Boot 3.3.5
- **Database**: MongoDB Atlas / Spring Data MongoDB
- **Security**: Spring Security + JJWT (HMAC-SHA256) + BCrypt password hashing
- **Validation**: Jakarta Bean Validation (`spring-boot-starter-validation`)
- **Build System**: Gradle 8.14 (Kotlin DSL)

---

## 📁 Architecture

```
src/main/kotlin/com/mediscan/backend/
├── config/             # SecurityConfig (CORS, JWT filter), MongoConfig, WebMvcConfig (uploads)
├── controller/         # AuthController, VerificationController, ScanController, ReportController,
│                       # AlertController, PublicMedicineController, HealthController, AdminController
├── dto/                # Request & Response DTOs, pagination metadata, statistics projections
├── exception/          # GlobalExceptionHandler with standard JSON responses
├── model/              # MongoDB @Document models: User, Medicine, Batch, Scan, Report, Alert
├── repository/         # Spring Data MongoRepository interfaces
├── security/           # JwtService, JwtAuthenticationFilter, UserPrincipal
├── seed/               # DataSeeder: idempotent startup seeder (Admin, Medicines, Batches, Alerts)
├── service/            # Business services: AuthService, VerificationService, MedicineService,
│                       # BatchService, ScanService, ReportService, AlertService, AdminStatsService
└── MediScanBackendApplication.kt
```

---

## ⚙️ Configuration (`src/main/resources/application.yml`)

Environment variables with standard defaults:

| Variable | Description | Default |
| :--- | :--- | :--- |
| `PORT` | HTTP Server Port | `5000` |
| `MONGO_URI` | MongoDB Connection String | `mongodb+srv://...` |
| `JWT_SECRET` | Secret key for JWT signing (32+ chars) | Auto-configured secure default |
| `ADMIN_EMAIL` | Default Administrator Email | `admin@mediscan.com` |
| `ADMIN_PASSWORD` | Default Administrator Password | `Admin@123` |

---

## 🏃 Running Locally

### 1. Run Tests
```powershell
cd C:\MediScan\mediscan-backend
.\gradlew.bat test
```

### 2. Start the Server
```powershell
cd C:\MediScan\mediscan-backend
.\gradlew.bat bootRun
```
The server will start on `http://localhost:5000/api`.

### 3. Check Health
```powershell
curl http://localhost:5000/api/health
```
Response:
```json
{
  "service": "MediScan Centralized Kotlin API",
  "status": "healthy",
  "timestamp": "..."
}
```

---

## 🧪 Verification Engine Rules
1. **Not Found**: If the batch or verification code is not in registry -> returns `not_found`.
2. **Recalled**: If status is `recalled` -> returns `suspicious` with critical recall advisory.
3. **Suspicious**: If status is `suspicious` -> returns `suspicious` with safety warning.
4. **Expired**: If current date > expiry date -> returns `expired` with consumption prohibition.
5. **Genuine**: If registered, active, and not expired -> returns `genuine` with registration disclaimer.
6. **Clone Warning**: If batch scan count > 1000 -> sets `cloneWarning: true` alerting users of potential counterfeit packaging reuse.
