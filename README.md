# 🥛 MilkTrack – Milk Collection & Management System

MilkTrack is a Java-based web application designed to simplify milk collection, vendor management, buyer management, billing, and payment tracking.

The application helps milk collection businesses maintain daily records, calculate milk prices automatically based on fat percentage, generate reports, and manage payments through a centralized dashboard.

## 🚀 Features

### 1. Vendor Management
- Add and manage vendors using unique vendor IDs.
- Edit vendor details.
- Activate and deactivate vendors.
- View vendor information.

### 2. Milk Collection Management
- Record daily milk collections for morning and evening sessions.
- Enter milk quantity and fat percentage.
- Automatically calculate milk rates and total amounts.
- Edit and delete collection records.
- View daily and monthly milk collection history.

### 3. Dashboard
- View today's total milk collection.
- View total registered vendors.
- Monitor today's collection amount.
- Track pending vendor payments.
- View recent milk collection entries.

### 4. Reports
- Generate vendor-wise monthly reports.
- View monthly milk collection history.
- View total litres and collection amounts.
- Edit or delete records directly from reports.

### 5. Buyer Management
- Manage monthly milk buyers.
- Record buyer milk sales.
- Support daily buyer payment entries.
- Generate monthly buyer reports.

### 6. Payment Management
- Manage vendor payments.
- Track monthly buyer billing.
- Record full and partial payments.
- Monitor outstanding balances.

### 7. Local Network Access
- Run the application on a laptop as a local server.
- Access the application from multiple phones or computers connected to the same Wi-Fi network.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming |
| Spring Boot | Application framework |
| Spring MVC | Web request handling |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| MySQL | Database |
| Thymeleaf | Dynamic HTML rendering |
| HTML5 | Page structure |
| CSS3 | Styling and responsive design |
| Maven | Build and dependency management |

## 📂 Project Structure

```text
milktrack/
│
├── src/
│   ├── main/
│   │   ├── java/com/milktrack/milktrack/
│   │   │   ├── controller/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── config/
│   │   │
│   │   └── resources/
│   │       ├── templates/
│   │       ├── static/
│   │       └── application.properties
│   │
│   └── test/
│
├── pom.xml
└── mvnw.cmd
```

## ⚙️ Installation and Setup

### Prerequisites

Install the following software:

- Java JDK 21
- MySQL Server 8
- MySQL Workbench (optional)
- Git
- IDE such as IntelliJ IDEA, Eclipse, or VS Code

### Step 1: Clone the Repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

### Step 2: Open the Project

Open the cloned `milktrack` folder in your preferred Java IDE.

### Step 3: Create the MySQL Database

Open MySQL Workbench and execute:

```sql
CREATE DATABASE milktrack_db;
```

### Step 4: Configure Database Connection

Open:

```text
src/main/resources/application.properties
```

Configure your MySQL connection:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/milktrack_db
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

Replace the username and password with your own MySQL credentials.

**Security:** Never upload real database passwords or other credentials to GitHub.

### Step 5: Build the Project

On Windows, open the terminal in the project directory:

```powershell
.\mvnw.cmd package
```

### Step 6: Run the Application

```powershell
.\mvnw.cmd spring-boot:run
```

### Step 7: Open the Application

Open your browser:

```text
http://localhost:8080/
```

## 🧮 Milk Rate Calculation

MilkTrack calculates milk rates based on fat percentage and milk quantity.

The calculation uses:

- Base Fat: 10.0
- Base Rate: ₹87

**Formula:**

```text
Milk Rate = (Fat / 10) × 87

Total Amount = Milk Quantity × Milk Rate
```

Example:

```text
Fat Percentage = 7.5
Milk Quantity = 10 Litres

Milk Rate = (7.5 / 10) × 87
          = ₹65.25

Total Amount = 10 × 65.25
             = ₹652.50
```

## 📱 Application Access

MilkTrack can be accessed from other devices connected to the same local Wi-Fi network.

Example:

```text
http://YOUR_LAPTOP_IP_ADDRESS:8080/
```

The laptop must remain switched on and the Spring Boot application must be running.

## 🎯 Project Objective

The main objective of MilkTrack is to digitize traditional milk collection operations by reducing manual calculations, maintaining accurate records, simplifying billing, and improving payment tracking.

## 👨‍💻 Developer

**Developed as a personal Java full-stack development project.**

This project demonstrates practical experience with Java, Spring Boot, MySQL, database integration, MVC architecture, and web application development.