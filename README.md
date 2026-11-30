# Employee Management System

A desktop-based Employee Management System developed using Java Swing, Spring Boot, and MySQL. This application helps manage employee records through a user-friendly graphical interface and RESTful APIs.

## Features

- Add new employees
- View all employee records
- Update employee details
- Delete employee records
- Search employees by ID or name
- Filter employees by department
- Sort employee records
- Export employee data to CSV
- Dashboard with employee statistics
- Calculate total salary expense and average salary

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 24 | Programming Language |
| Java Swing | Desktop GUI |
| Spring Boot 3.5.6 | Backend Framework |
| Spring Data JPA | Database Operations |
| MySQL 8.4 | Database |
| Maven | Dependency Management |
| IntelliJ IDEA | Development IDE |
| REST API | Communication |

## Project Architecture

The application consists of two main parts:

1. **Frontend:** Java Swing desktop application.
2. **Backend:** Spring Boot REST API connected to MySQL.

## Project Structure

```text
EmployeeManagementSystem/
│
├── src/main/java/com/ems/
│   ├── config/
│   ├── controller/
│   ├── desktop/
│   ├── dto/
│   ├── entity/
│   ├── exception/
│   ├── repository/
│   ├── service/
│   └── EmsApplication.java
│
├── src/main/resources/
│   └── application.properties
│
├── pom.xml
├── employee-api.http
└── .gitignore
```

## Database Configuration

1. Install MySQL Server.
2. Create the database:

```sql
CREATE DATABASE employee_management;
```

3. Configure the database connection in `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/employee_management
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}
```

Set the `DB_PASSWORD` environment variable to your own MySQL password before starting the application.

## How to Run

1. Clone this repository:

```bash
git clone https://github.com/Guddu26069/EmployeeManagementSystem.git
```

2. Open the project in IntelliJ IDEA.

3. Configure the MySQL database and `DB_PASSWORD` environment variable.

4. Allow Maven to download the dependencies.

5. Run the Spring Boot main class:

```text
com.ems.EmsApplication
```

6. Run the desktop application using its Swing application entry point in IntelliJ IDEA.

## REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/employees` | Add employee |
| GET | `/api/employees` | Get all employees |
| GET | `/api/employees/{id}` | Get employee by ID |
| GET | `/api/employees/search?name=Rahul` | Search employees by name |
| PUT | `/api/employees/{id}` | Update employee |
| DELETE | `/api/employees/{id}` | Delete employee |

## Future Improvements

- User authentication and authorization
- Advanced reporting
- Improved dashboard analytics

## Author

**Guddu Kumar**

Java Developer | Spring Boot | MySQL

## Application Screenshots

### Dashboard
<img width="1308" height="882" alt="Screenshot 2026-11-30 093715" src="https://github.com/user-attachments/assets/8da3790e-44aa-4bb4-b9d5-c33c71505142" />

### Add Employee
<img width="1232" height="802" alt="add_employee" src="https://github.com/user-attachments/assets/b5559bf5-13ce-4ccf-9b2c-f8faef15d49b" />

### View Employee
<img width="1232" height="802" alt="view_employee" src="https://github.com/user-attachments/assets/33977f6c-0c00-4051-8853-2d051ea1a202" />

### Update Employee
<img width="1232" height="852" alt="update_employee" src="https://github.com/user-attachments/assets/acd9e725-b089-4191-b73c-44c65b31f879" />

### Delete Employee
<img width="1232" height="852" alt="delete_employee" src="https://github.com/user-attachments/assets/8bb627b7-a7c7-4cf2-8900-35380bb7270d" />

### Search Employee
<img width="1232" height="852" alt="search_employee" src="https://github.com/user-attachments/assets/dd534316-890d-4395-92d8-b81a1f9fd1c4" />

### Department Filter
<img width="1232" height="852" alt="department_filter" src="https://github.com/user-attachments/assets/66d66301-0e06-4215-a153-2a933dbbe340" />
