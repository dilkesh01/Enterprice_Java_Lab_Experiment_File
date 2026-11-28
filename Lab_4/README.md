# Experiment 04: Database Connectivity and CRUD Operations Using Spring Data JPA

## 1. Introduction

Spring Data JPA is a part of the Spring ecosystem that simplifies database operations in Java applications. It provides repository interfaces to perform database operations without writing SQL queries manually.

In this experiment, we connect the Student Management Spring Boot application to a MySQL database using Spring Data JPA and MySQL Connector/J.

The Student class is converted into a JPA Entity, and a StudentRepository interface is created to perform database operations. The existing CRUD APIs are modified to store and retrieve student records directly from MySQL instead of using an in-memory ArrayList.

## 2. Aim

To establish a connection between a Spring Boot application and a MySQL database using Spring Data JPA and implement database-based CRUD operations.

## 3. Objectives

- Understand database connectivity in Spring Boot.
- Learn the basics of Java Persistence API (JPA).
- Configure MySQL database connectivity.
- Create a database named studentdb.
- Add Spring Data JPA and MySQL Connector/J dependencies.
- Convert the Student class into a JPA Entity.
- Create a StudentRepository interface.
- Perform CRUD operations using JpaRepository.
- Verify database persistence.

## 4. Software and Technologies Required

| Software / Technology | Purpose |
|---|---|
| Java JDK 21 | Programming language |
| IntelliJ IDEA | Development environment |
| Spring Boot | Application framework |
| Maven | Dependency management |
| MySQL 8.4 | Relational database |
| MySQL Connector/J | Database connectivity |
| Spring Data JPA | Database operations |
| Hibernate | ORM implementation |
| MySQL Command Prompt | Database management |

## 5. Theory

### 5.1 Database Connectivity

Database connectivity allows a Java application to communicate with a database to store, retrieve, update and delete information.

In this experiment, Spring Boot connects to MySQL using MySQL Connector/J.

### 5.2 JPA (Java Persistence API)

JPA is a Java specification used to manage relational database operations through Java objects.

It maps Java classes to database tables and Java objects to table records.

### 5.3 Entity (@Entity)

The `@Entity` annotation identifies a Java class as a database entity.

Each entity represents a table in the database.

### 5.4 Primary Key (@Id)

The `@Id` annotation identifies the primary key of an entity.

In this experiment, the student ID is used as the primary key.

### 5.5 Spring Data JPA Repository

Spring Data JPA provides repository interfaces that simplify database operations.

`JpaRepository` provides predefined methods such as:

- `save()` – Insert or update records.
- `findAll()` – Retrieve all records.
- `findById()` – Retrieve a record using its ID.
- `deleteById()` – Delete a record using its ID.
- `existsById()` – Check whether a record exists.

### 5.6 Hibernate

Hibernate is an ORM (Object Relational Mapping) framework that implements JPA and helps map Java objects to relational database tables.

## 6. Database Configuration

### Step 1: Check MySQL Installation

Open Command Prompt and execute:

```bash
mysql --version
```

If MySQL is installed correctly, its version will be displayed.

If MySQL is not recognized, download MySQL from:

https://dev.mysql.com/downloads/mysql/8.4.html

### Step 2: Connect to MySQL

Open Administrator Command Prompt and execute:

```bash
mysql -u root -p
```

Enter the MySQL root password.

After successful login, the MySQL prompt appears:

```text
mysql>
```

### Step 3: Create the Database

Execute the following SQL command:

```sql
CREATE DATABASE studentdb;
```

To verify the database:

```sql
SHOW DATABASES;
```

The database `studentdb` should appear in the list.

## 7. Adding Dependencies

Open the `pom.xml` file in IntelliJ IDEA.

Add the following dependencies inside the `<dependencies>` section.

### Spring Data JPA

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
```

### MySQL Connector/J

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

Save the file and allow Maven to download the dependencies.

**Purpose:**

- Spring Data JPA provides database persistence and repository functionality.
- MySQL Connector/J enables communication between Spring Boot and MySQL.

## 8. Configure application.properties

Open:

`src/main/resources/application.properties`

Add the following configuration:

```properties
spring.application.name=student-management
server.port=8081

spring.datasource.url=jdbc:mysql://localhost:3306/studentdb
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Replace `YOUR_MYSQL_PASSWORD` with your actual MySQL root password.

**Explanation:**

| Property | Description |
|---|---|
| spring.application.name | Defines application name |
| server.port | Sets application port to 8081 |
| spring.datasource.url | Specifies MySQL database URL |
| spring.datasource.username | MySQL username |
| spring.datasource.password | MySQL password |
| spring.jpa.hibernate.ddl-auto | Automatically updates database schema |
| spring.jpa.show-sql | Displays SQL queries in the console |

**Note:** Do not upload your actual database password to a public GitHub repository.

## 9. Convert Student.java into a JPA Entity

Open `Student.java`.

Add the following imports:

```java
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
```

Add annotations before the class declaration:

```java
@Entity
@Table(name = "students")
public class Student {
```

Mark the ID field as the primary key:

```java
@Id
private int id;
```

The Student class represents the students table in the MySQL database.

The `@GeneratedValue` annotation is not added because the application currently accepts student IDs explicitly.

## 10. Create StudentRepository

### Step 1: Create Repository Package

Right-click on:

`com.example.ucs067.studentmanagement`

Select New → Package.

Enter:

`repository`

### Step 2: Create Repository Interface

Right-click on the repository package.

Select New → Java Class.

Create an interface named:

`StudentRepository`

### Step 3: Add Repository Code

Replace its contents with:

```java
package com.example.ucs067.studentmanagement.repository;

import com.example.ucs067.studentmanagement.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository
        extends JpaRepository<Student, Integer> {
}
```

**Explanation:**

- `Student` represents the entity managed by the repository.
- `Integer` represents the primary key data type.
- `JpaRepository` provides predefined database operations.

## 11. Test Database Connectivity

Run the `StudentManagementApplication.java` file.

Check the IntelliJ IDEA Run console.

Verify that:

- The application connects to MySQL.
- Hibernate initializes successfully.
- The database connection is established.
- The application starts on port 8081.
- Hibernate creates the students table automatically.

The following SQL command can be generated by Hibernate:

```sql
CREATE TABLE students (...);
```

This confirms that JPA successfully connects to MySQL and creates the required table.

## 12. Update HelloController.java

Stop the running application before modifying the controller.

Replace the previous ArrayList-based implementation with repository-based CRUD operations.

### Constructor Injection

Inject `StudentRepository` into the controller:

```java
private final StudentRepository studentRepository;

public HelloController(StudentRepository studentRepository) {
    this.studentRepository = studentRepository;
}
```

### GET – Retrieve All Students

```java
@GetMapping("/students")
public List<Student> getStudents() {
    return studentRepository.findAll();
}
```

### POST – Add a Student

```java
@PostMapping("/students")
public Student addStudent(@RequestBody Student student) {
    return studentRepository.save(student);
}
```

### GET – Retrieve Student by ID

```java
@GetMapping("/students/{id}")
public ResponseEntity<Student> getStudentById(
        @PathVariable int id) {

    return studentRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
}
```

### PUT – Update Student

```java
@PutMapping("/students/{id}")
public ResponseEntity<Student> updateStudent(
        @PathVariable int id,
        @RequestBody Student updatedStudent) {

    return studentRepository.findById(id)
            .map(student -> {
                student.setName(updatedStudent.getName());
                student.setEmail(updatedStudent.getEmail());

                Student savedStudent =
                        studentRepository.save(student);

                return ResponseEntity.ok(savedStudent);
            })
            .orElse(ResponseEntity.notFound().build());
}
```

### DELETE – Delete Student

```java
@DeleteMapping("/students/{id}")
public ResponseEntity<String> deleteStudent(
        @PathVariable int id) {

    if (!studentRepository.existsById(id)) {
        return ResponseEntity.notFound().build();
    }

    studentRepository.deleteById(id);

    return ResponseEntity.ok("Student deleted successfully");
}
```

**Important:** Unlike Experiment 3, the controller no longer uses an ArrayList. All CRUD operations are performed through StudentRepository.

## 13. Testing CRUD Operations

Run the Spring Boot application.

Base URL:

`http://localhost:8081`

### 1. Insert Student (POST)

Open Administrator Command Prompt:

```bash
curl -X POST http://localhost:8081/students -H "Content-Type: application/json" -d "{\"id\":1,\"name\":\"Rahul\",\"email\":\"rahul@example.com\"}"
```

Expected response:

```json
{
  "id": 1,
  "name": "Rahul",
  "email": "rahul@example.com"
}
```

### 2. Retrieve All Students (GET)

Open:

`http://localhost:8081/students`

This displays all student records stored in MySQL.

### 3. Verify Database Records

Open MySQL Command Prompt and execute:

```sql
USE studentdb;

SELECT * FROM students;
```

The inserted student record should appear in the result.

### 4. Verify Data Persistence

1. Stop the Spring Boot application.
2. Start the application again.
3. Open `http://localhost:8081/students`.
4. Verify that the previously inserted student record still exists.

This confirms that student information is permanently stored in the MySQL database rather than application memory.

## 14. Repository Methods Used

| CRUD Operation | JpaRepository Method |
|---|---|
| GET All | findAll() |
| POST | save(student) |
| GET By ID | findById(id) |
| PUT | findById() + save() |
| DELETE | existsById() + deleteById() |

## 15. Project Structure

```text
student-management/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/ucs067/studentmanagement/
│   │   │       │
│   │   │       ├── StudentManagementApplication.java
│   │   │       ├── Student.java
│   │   │       │
│   │   │       ├── controller/
│   │   │       │   └── HelloController.java
│   │   │       │
│   │   │       └── repository/
│   │   │           └── StudentRepository.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│
├── pom.xml
└── .gitignore
```

## 16. Key Concepts Learned

- MySQL database connectivity.
- Java Persistence API (JPA).
- Hibernate ORM.
- JPA Entity and Primary Key.
- Spring Data JPA.
- JpaRepository interface.
- MySQL Connector/J.
- Database configuration using application.properties.
- Constructor-based dependency injection.
- Database-based CRUD operations.
- Data persistence.

## 17. Learning Outcomes

After completing this experiment:

1. Learned how to connect a Spring Boot application to MySQL.
2. Understood the working of JPA and Hibernate.
3. Learned how to create database entities using `@Entity`.
4. Understood primary key configuration using `@Id`.
5. Created a Spring Data JPA repository.
6. Learned how to perform database operations using JpaRepository.
7. Implemented CRUD operations using MySQL.
8. Verified database records using SQL queries.
9. Understood the difference between in-memory storage and database persistence.

## 18. Result

Successfully established a connection between the Spring Boot Student Management application and MySQL using Spring Data JPA.

Created the studentdb database, converted the Student class into a JPA Entity, implemented StudentRepository and performed database-based CRUD operations.

The student records were successfully stored and retrieved from MySQL, and data persistence was verified after restarting the application.

## 19. Author

**Name:** Dilkesh Meena  
**Course:** B.Tech – Computer Science and Engineering  
**Institute:** Indian Institute of Information Technology, Sonepat  
**Subject:** Enterprise Java Lab
