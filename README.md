# SpendSense – Backend

A Spring Boot REST API for **SpendSense**, a personal finance management application that helps users manage income, expenses, monitor financial activities, and analyze their spending habits.

## 🚀 Features

- **User Authentication:** Secure registration and login using Spring Security and JWT authentication.
- **Income Management:** Create, update, delete, and retrieve income transactions.
- **Expense Management:** Manage expenses with category-based organization.
- **Financial Analytics:** Provide transaction data for interactive financial dashboards and charts.
- **Transaction Filtering:** Filter transactions by date range, category, keyword, and sorting criteria.
- **Transaction Export:** Download and email transaction reports.
- **Email Reminders:** Automated daily email reminders for financial tracking.
- **Input Validation:** Validate incoming requests and handle application errors.

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming |
| Spring Boot | REST API development |
| Spring Security | Application security |
| JWT | Authentication and authorization |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| MySQL | Relational database |
| Maven | Dependency management |
| Java Mail Sender | Email notifications |

## 📋 Prerequisites

Make sure you have the following installed:

- JDK 21 or later
- Maven 3.9+
- MySQL 8.0+
- Git

## ⚙️ Getting Started

### 1. Clone the repository

```bash
git clone <YOUR_BACKEND_REPOSITORY_URL>
```

Navigate to the project directory:

```bash
cd spendsense
```

### 2. Create MySQL Database

Open MySQL Workbench or MySQL CLI and execute:

```sql
CREATE DATABASE spendsense;
```

### 3. Configure Environment Variables

Create a `.env` file in the project root directory and configure your application credentials.

```env
# Database Configuration
DB_URL=jdbc:mysql://localhost:3306/spendsense
DB_USERNAME=your_mysql_username
DB_PASSWORD=your_mysql_password

# JWT Configuration
JWT_SECRET=your_secret_key
JWT_EXPIRATION=600000

# Email Configuration
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=your_email_app_password
```

### 4. Build the Application

Run the following Maven command:

```bash
mvn clean install
```

### 5. Run the Application

Start the Spring Boot application:

```bash
mvn spring-boot:run
```

Alternatively, run the generated JAR:

```bash
java -jar target/*.jar
```

The backend API will be available at:

```text
http://localhost:8080
```

## 📂 Project Structure

```text
spendsense/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/spendsense/
│   │   │       ├── config/
│   │   │       ├── controller/
│   │   │       ├── dto/
│   │   │       ├── entity/
│   │   │       ├── exception/
│   │   │       ├── filter/
│   │   │       ├── repository/
│   │   │       ├── service/
│   │   │       └── SpendsenseApplication.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│
├── .env
├── .gitignore
├── Dockerfile
└── pom.xml
```

*The package structure above is illustrative; adjust it to match your actual project.*

## 🔐 Security

- Stateless authentication using JWT.
- Password encryption using Spring Security's password encoder.
- Protected REST API endpoints.
- Role-based authorization where configured.
- Secure handling of application credentials through environment variables.

## 📧 Email Notifications

SpendSense integrates email functionality to:
- Send transaction reports through email.
- Deliver automated daily financial reminders.

Configure your SMTP credentials before using these features.

## 🔗 Frontend Integration

The backend exposes REST APIs consumed by the SpendSense React frontend.

The frontend communicates with the backend using Axios for authentication, transaction management, filtering, and financial analytics.

Frontend repository: [SpendSense Frontend](https://github.com/pradnyeshChindarkar/spendsense-webapp)

## 📸 Screenshots
<table>
  <tr>
    <td><img src="screenshots/dashboard.png" width="100%"></td>
    <td><img src="screenshots/login.png" width="100%"></td>
  </tr>
  <tr>
    <td align="center">Dashboard</td>
    <td align="center">Login Page</td>
  </tr>
  <tr>
    <td><img src="screenshots/income.png" width="100%"></td>
    <td><img src="screenshots/expense.png" width="100%"></td>
  </tr>
  <tr>
    <td align="center">Income Management</td>
    <td align="center">Expense Management</td>
  </tr>
  <tr>
    <td><img src="screenshots/filters.png" width="100%"></td>
    <td><img src="screenshots/excelDownload.png" width="100%"></td>
  </tr>
  <tr>
    <td align="center">Filters</td>
    <td align="center">Downloading income/expense in .xlsx format</td>
  </tr>
</table>