# 🎓 AttendMind - Attendance Management System

A comprehensive **Attendance Management System** built with **Java 17**, **Spring Boot 3**, and **MySQL**, featuring QR code-based attendance tracking for seamless student attendance management.

## 🏗️ Architecture

### Tech Stack
- **Backend Framework:** Spring Boot 3.2.0
- **Language:** Java 17
- **Database:** MySQL 8.0+
- **QR Code Library:** ZXing (Zebra Crossing) 3.5.3
- **Build Tool:** Maven
- **ORM:** Spring Data JPA / Hibernate

### Key Features
- ✅ QR Code-based attendance marking
- ✅ Dual-role system (Admin & Student)
- ✅ Real-time attendance percentage tracking
- ✅ **Smart "Safe-to-Leave" predictor** - calculates how many classes can be missed while maintaining 85% attendance
- ✅ RESTful API architecture
- ✅ Auto database schema generation

---

## 📁 Project Structure

```
attendmind/
├── src/main/java/com/attendmind/
│   ├── AttendmindApplication.java          # Main entry point
│   ├── entity/
│   │   ├── User.java                       # Base authentication entity
│   │   ├── Student.java                    # Student details
│   │   └── AttendanceRecord.java           # Attendance tracking
│   ├── repository/
│   │   ├── UserRepository.java
│   │   ├── StudentRepository.java
│   │   └── AttendanceRecordRepository.java
│   ├── service/
│   │   ├── QRCodeService.java             # QR generation & parsing
│   │   ├── AttendanceService.java         # Attendance logic
│   │   └── AdminService.java              # Admin operations
│   ├── controller/
│   │   ├── StudentController.java         # Student APIs
│   │   └── AdminController.java           # Admin APIs
│   └── dto/
│       ├── StudentDashboardDTO.java
│       ├── QRScanRequest.java
│       └── ApiResponse.java
├── src/main/resources/
│   └── application.properties             # Configuration
└── pom.xml                                # Maven dependencies
```

---

## 🚀 Getting Started

### Prerequisites
1. **Java 17** or higher
2. **Maven 3.6+**
3. **MySQL 8.0+**

### Database Setup

```sql
-- Create database (or use createDatabaseIfNotExist in application.properties)
CREATE DATABASE attendmind;

-- Create user (optional)
CREATE USER 'attendmind_user'@'localhost' IDENTIFIED BY 'password123';
GRANT ALL PRIVILEGES ON attendmind.* TO 'attendmind_user'@'localhost';
FLUSH PRIVILEGES;
```

### Configuration

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/attendmind?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=your_password
```

### Build & Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The server will start on `http://localhost:8080`

---

## 📡 API Endpoints

### Student Module

#### 1. Generate QR Code
```http
GET /api/student/{studentId}/qr
```

**Response:**
```json
{
  "success": true,
  "message": "QR code generated successfully",
  "data": "iVBORw0KGgoAAAANSUhEUgAA..." // Base64 image
}
```

**Usage:** Display this Base64 string as an image in your frontend:
```html
<img src="data:image/png;base64,{data}" alt="QR Code" />
```

#### 2. Get Student Dashboard
```http
GET /api/student/{studentId}/dashboard
```

**Response:**
```json
{
  "success": true,
  "message": "Operation successful",
  "data": {
    "name": "John Doe",
    "rollNumber": "CS2021001",
    "totalClasses": 40,
    "presentClasses": 36,
    "attendancePercentage": 90.0,
    "safeLeaves": 5
  }
}
```

**Safe Leaves Explanation:**  
If the student wants to maintain **≥85% attendance**, they can miss **5 more classes**.

---

### Admin Module

#### 1. Scan QR & Mark Attendance
```http
POST /api/admin/attendance/scan
Content-Type: application/json
```

**Request Body:**
```json
{
  "qrData": "STUDENT_ID:1|TIMESTAMP:2025-12-18T12:17:21"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Attendance marked successfully for John Doe (CS2021001)",
  "data": null
}
```

**Error Cases:**
- QR expired (>5 minutes old)
- Already marked today
- Invalid student ID

#### 2. Get All Students
```http
GET /api/admin/students
```

**Response:**
```json
{
  "success": true,
  "message": "Operation successful",
  "data": [
    {
      "id": 1,
      "name": "John Doe",
      "rollNumber": "CS2021001",
      "department": "Computer Science",
      "semester": 6
    }
  ]
}
```

---

## 🧮 Safe-to-Leave Algorithm

### Problem Statement
> *"If a student wants to maintain a minimum of **85% attendance**, how many future classes can they afford to miss?"*

### Mathematical Formula

Given:
- `P` = Present classes (count)
- `T` = Total classes (count)
- `L` = Leaves (unknown)

We need to solve for `L` where:

```
(P / (T + L)) ≥ 0.85
```

**Rearranging:**

```
P ≥ 0.85 × (T + L)
P ≥ 0.85T + 0.85L
P - 0.85T ≥ 0.85L
L ≤ (P - 0.85T) / 0.85
```

**Simplified:**
```
L = floor((P / 0.85) - T)
```

### Code Implementation

```java
public int calculateSafeLeaves(Long studentId) {
    long totalClasses = attendanceRecordRepository.countTotalByStudentId(studentId);
    long presentClasses = attendanceRecordRepository.countPresentByStudentId(studentId);

    if (totalClasses == 0 || presentClasses == 0) {
        return 0;
    }

    double maxLeaves = (presentClasses / 0.85) - totalClasses;
    return Math.max(0, (int) Math.floor(maxLeaves));
}
```

### Example
- **Present:** 36 classes
- **Total:** 40 classes
- **Calculation:** `L = (36 / 0.85) - 40 = 42.35 - 40 = 2.35 → 2`
- **Result:** Student can miss **2 more classes**

---

## 🔄 Workflow

### Student Flow
1. Student requests QR code via `/api/student/{id}/qr`
2. Backend generates QR with format: `STUDENT_ID:123|TIMESTAMP:2025-12-18T12:17:21`
3. QR is valid for **5 minutes**
4. Student shows QR to admin

### Admin Flow
1. Admin scans QR code (using mobile app/scanner)
2. Decoded string sent to `/api/admin/attendance/scan`
3. System validates:
   - Timestamp freshness
   - Student exists
   - Not already marked today
4. Creates `AttendanceRecord` with status **PRESENT**

---

## 🗄️ Database Schema

### Entity Relationships

```mermaid
erDiagram
    User ||--o| Student : "has"
    Student ||--o{ AttendanceRecord : "has many"
    
    User {
        Long id PK
        String username
        String password
        Role role
    }
    
    Student {
        Long id PK
        String name
        String rollNumber
        String department
        Integer semester
        Long user_id FK
    }
    
    AttendanceRecord {
        Long id PK
        LocalDate date
        Status status
        LocalDateTime markedAt
        Long student_id FK
    }
```

### Table Details

**users**
- Primary Key: `id` (Auto-increment)
- Unique: `username`
- Role: ENUM('ADMIN', 'STUDENT')

**students**
- Primary Key: `id`
- Foreign Key: `user_id` → `users(id)`
- Unique: `rollNumber`

**attendance_records**
- Primary Key: `id`
- Foreign Key: `student_id` → `students(id)`
- Index: `(student_id, date)` for performance
- Status: ENUM('PRESENT', 'ABSENT')

---

## 🔧 Configuration Reference

### application.properties

```properties
# Server
server.port=8080

# MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/attendmind?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=root

# JPA
spring.jpa.hibernate.ddl-auto=update  # Use 'validate' in production
spring.jpa.show-sql=true

# QR Code Settings
qrcode.width=300
qrcode.height=300
qrcode.validity.minutes=5
```

### Maven Dependencies (pom.xml)

Key dependencies:
- `spring-boot-starter-web` - REST API
- `spring-boot-starter-data-jpa` - Database ORM
- `spring-boot-starter-validation` - Input validation
- `mysql-connector-j` - MySQL driver
- `com.google.zxing:core:3.5.3` - QR code generation
- `com.google.zxing:javase:3.5.3` - Image support

---

## 🧪 Testing the API

### Using cURL

**Generate QR:**
```bash
curl http://localhost:8080/api/student/1/qr
```

**Get Dashboard:**
```bash
curl http://localhost:8080/api/student/1/dashboard
```

**Mark Attendance:**
```bash
curl -X POST http://localhost:8080/api/admin/attendance/scan \
  -H "Content-Type: application/json" \
  -d '{"qrData":"STUDENT_ID:1|TIMESTAMP:2025-12-18T12:17:21"}'
```

**Get All Students:**
```bash
curl http://localhost:8080/api/admin/students
```

---

## 📝 Sample Data (Optional)

You can insert test data manually:

```sql
-- Insert admin user
INSERT INTO users (username, password, role) VALUES ('admin', 'admin123', 'ADMIN');

-- Insert student user
INSERT INTO users (username, password, role) VALUES ('student1', 'pass123', 'STUDENT');

-- Insert student details
INSERT INTO students (name, roll_number, department, semester, user_id) 
VALUES ('John Doe', 'CS2021001', 'Computer Science', 6, 2);

-- Insert attendance records
INSERT INTO attendance_records (date, status, marked_at, student_id) 
VALUES ('2025-12-01', 'PRESENT', NOW(), 1);
```

---

## 🎯 Future Enhancements

- [ ] JWT-based authentication
- [ ] Batch QR scanning for multiple students
- [ ] Attendance reports (PDF/Excel export)
- [ ] Email notifications for low attendance
- [ ] Mobile app integration
- [ ] Face recognition as alternative to QR
- [ ] Admin dashboard UI

---

## 📄 License

This project is open-source and available under the MIT License.

---

## 👨‍💻 Author

Built as a demonstration of enterprise-grade Spring Boot application development with advanced attendance tracking features.

By @itzzSVR-tech and @JamesKevinJones

**Happy Coding! 🚀**