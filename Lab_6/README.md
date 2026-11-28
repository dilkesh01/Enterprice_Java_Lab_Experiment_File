# Experiment 06: One-to-Many Relationship (Student–Course)

## 1. Introduction

In Spring Boot, JPA (Java Persistence API) is used to manage relationships between entities in a relational database.

A One-to-Many relationship means that one record of an entity can be associated with multiple records of another entity.

In this experiment, we implement a One-to-Many relationship between Student and Course entities using Spring Data JPA.

For example, one student named Rahul can enroll in multiple courses such as Java, Python, and DBMS.

**Relationship:**

```text
       One Student
          Rahul
            |
     ----------------
     |       |      |
    Java   Python  DBMS
     |       |      |
     ----------------
       Many Courses
```

## 2. Aim

To implement a One-to-Many relationship between Student and Course entities using Spring Boot, Spring Data JPA, and Hibernate.

## 3. Objectives

- Understand One-to-Many and Many-to-One relationships.
- Create a Course entity using JPA annotations.
- Establish a relationship between Student and Course.
- Understand the use of @OneToMany and @ManyToOne.
- Implement CourseRepository using JpaRepository.
- Create REST API endpoints for courses.
- Assign multiple courses to a single student.
- Understand foreign key relationships in databases.
- Prevent infinite JSON recursion using Jackson annotations.

## 4. Software and Technologies Required

| Software / Technology | Version / Details |
|---|---|
| IntelliJ IDEA | Community / Ultimate |
| Java | 21 |
| Spring Boot | Existing project version |
| Maven | Build tool |
| Spring Data JPA | Database operations |
| Hibernate | ORM Framework |
| MySQL | Relational Database |
| Postman / CMD | API Testing |

## 5. Implementation Steps

### Step 1: Create Course.java

Navigate to the main package:

`com.example.ucs067.studentmanagement`

Right-click → New → Java Class.

Create a class named `Course`.

The Course entity contains the following fields:

- id
- courseName
- credits

Use the following JPA annotations:

- `@Entity` – Marks the class as a database entity.
- `@Id` – Defines the primary key.
- `@GeneratedValue` – Automatically generates the primary key.

### Step 2: Modify Student.java

Open the existing Student.java class.

Add the following imports:

```java
import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;
```

Add the One-to-Many relationship inside the Student class:

```java
@OneToMany(
    mappedBy = "student",
    cascade = CascadeType.ALL,
    orphanRemoval = true
)
private List<Course> courses = new ArrayList<>();
```

This allows one student to have multiple courses.

### Step 3: Add Many-to-One Relationship in Course.java

Open Course.java.

Add the following import:

```java
import jakarta.persistence.ManyToOne;
```

Inside the Course class, add:

```java
@ManyToOne
private Student student;
```

Add getter and setter methods:

```java
public Student getStudent() {
    return student;
}

public void setStudent(Student student) {
    this.student = student;
}
```

**Database Relationship:**

The foreign key `student_id` is stored in the Course table.

Example:

| id | course_name | credits | student_id |
|---|---|---|---|
| 1 | Java | 4 | 1 |
| 2 | Python | 3 | 1 |
| 3 | DBMS | 4 | 1 |

Here, all three courses belong to Student ID 1.

### Step 4: Create CourseRepository.java

Navigate to the repository package.

Create a new Java interface named `CourseRepository`.

Add the following code:

```java
package com.example.ucs067.studentmanagement.repository;

import com.example.ucs067.studentmanagement.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository
        extends JpaRepository<Course, Integer> {
}
```

CourseRepository provides built-in database operations such as save(), findAll(), findById(), and deleteById().

### Step 5: Add Course REST Endpoints

Open `HelloController.java`.

Import Course and CourseRepository:

```java
import com.example.ucs067.studentmanagement.Course;
import com.example.ucs067.studentmanagement.repository.CourseRepository;
```

Add CourseRepository as a dependency:

```java
private final CourseRepository courseRepository;
```

Update the constructor:

```java
public HelloController(
        StudentRepository studentRepository,
        CourseRepository courseRepository) {

    this.studentRepository = studentRepository;
    this.courseRepository = courseRepository;
}
```

Add the GET endpoint:

```java
@GetMapping("/courses")
public List<Course> getCourses() {
    return courseRepository.findAll();
}
```

This endpoint retrieves all courses stored in the database.

### Step 6: Prevent Infinite JSON Recursion

When Student contains a list of Courses and Course contains a reference to Student, JSON serialization can create an infinite loop.

To prevent this problem, use Jackson annotations.

**In Student.java:**

Import:

```java
import com.fasterxml.jackson.annotation.JsonManagedReference;
```

Modify the relationship:

```java
@OneToMany(
    mappedBy = "student",
    cascade = CascadeType.ALL,
    orphanRemoval = true
)
@JsonManagedReference
private List<Course> courses = new ArrayList<>();
```

**In Course.java:**

Import:

```java
import com.fasterxml.jackson.annotation.JsonBackReference;
```

Modify the relationship:

```java
@ManyToOne
@JsonBackReference
private Student student;
```

Add getter and setter methods for courses in Student.java:

```java
public List<Course> getCourses() {
    return courses;
}

public void setCourses(List<Course> courses) {
    this.courses = courses;
}
```

These annotations prevent infinite JSON recursion when converting Java objects into JSON responses.

### Step 7: Create a Course and Assign It to a Student

Open HelloController.java.

Add the following POST endpoint:

```java
@PostMapping("/students/{studentId}/courses")
public ResponseEntity<Course> addCourseToStudent(
        @PathVariable int studentId,
        @RequestBody Course course) {

    return studentRepository.findById(studentId)
            .map(student -> {
                course.setStudent(student);
                Course savedCourse =
                        courseRepository.save(course);

                return ResponseEntity.ok(savedCourse);
            })
            .orElse(ResponseEntity.notFound().build());
}
```

**Working:**

1. Receive the Student ID.
2. Find the student using StudentRepository.
3. Assign the student to the course.
4. Save the course using CourseRepository.
5. Store the relationship using the foreign key `student_id`.

### Step 8: Run the Application

Run the Spring Boot application from IntelliJ IDEA.

Open the browser and visit:

```text
http://localhost:8081
```

To check the application:

```text
http://localhost:8081/hello
```

### Step 9: Test the REST API

**Test 1: Add the First Course**

Open Command Prompt (CMD) and execute:

```bash
curl -X POST http://localhost:8081/students/1/courses -H "Content-Type: application/json" -d "{\"courseName\":\"Enterprise Java\",\"credits\":4}"
```

Expected response:

```json
{
  "id": 1,
  "courseName": "Enterprise Java",
  "credits": 4
}
```

**Test 2: Verify Student Courses**

Open:

```text
http://localhost:8081/students/1
```

The response should contain the student details and the associated courses.

**Test 3: Add Another Course**

Execute:

```bash
curl -X POST http://localhost:8081/students/1/courses -H "Content-Type: application/json" -d "{\"courseName\":\"Database Management Systems\",\"credits\":3}"
```

**Test 4: Verify Multiple Courses**

Open again:

```text
http://localhost:8081/students/1
```

The student should now have two courses:

- Enterprise Java – 4 Credits
- Database Management Systems – 3 Credits

**Test 5: Verify Data Persistence**

Restart the Spring Boot application and open:

```text
http://localhost:8081/students/1
```

The previously saved courses should still be available in the database.

## 6. Important JPA Annotations

| Annotation | Description |
|---|---|
| @Entity | Marks a class as a JPA entity. |
| @Id | Defines the primary key. |
| @GeneratedValue | Automatically generates primary key values. |
| @OneToMany | Defines a one-to-many relationship. |
| @ManyToOne | Defines a many-to-one relationship. |
| @JsonManagedReference | Manages the forward JSON relationship. |
| @JsonBackReference | Prevents backward JSON recursion. |
| @RestController | Defines a REST controller. |
| @PostMapping | Handles HTTP POST requests. |
| @GetMapping | Handles HTTP GET requests. |

## 7. Database Relationship Architecture

```text
          STUDENT TABLE
       --------------------
       | id               |
       | name             |
       | email            |
       --------------------
                |
                | 1
                |
                | *
                |
       --------------------
          COURSE TABLE
       --------------------
       | id               |
       | course_name      |
       | credits          |
       | student_id (FK)  |
       --------------------
```

The Student table has a One-to-Many relationship with the Course table.

The Course table contains the foreign key `student_id`, which references the Student table.

## 8. Key Concepts Learned

1. One-to-Many Relationship: One student can have multiple courses.
2. Many-to-One Relationship: Multiple courses can belong to one student.
3. JPA Entity: Java classes can be mapped to database tables.
4. Foreign Key: Maintains relationships between database tables.
5. JpaRepository: Provides built-in database operations.
6. REST API: Allows communication between the application and clients.
7. Jackson Annotations: Prevent infinite JSON recursion.
8. Hibernate: Automatically manages entity mapping and database tables.

## 9. Learning Outcomes

After completing this experiment:

- Understood One-to-Many and Many-to-One relationships.
- Created and configured the Course entity.
- Established relationships between Student and Course.
- Implemented CourseRepository using JpaRepository.
- Created REST API endpoints for managing courses.
- Learned how foreign keys maintain database relationships.
- Successfully assigned multiple courses to a single student.
- Understood JSON serialization and recursion prevention.
- Verified database persistence after restarting the application.

## 10. Result

Successfully implemented a One-to-Many relationship between Student and Course entities using Spring Boot and Spring Data JPA.

Created the Course entity, established the relationship using `@OneToMany` and `@ManyToOne`, implemented CourseRepository, and developed REST API endpoints to assign multiple courses to a student.

Verified that one student can have multiple courses and that the relationship is maintained in the database using the `student_id` foreign key.
