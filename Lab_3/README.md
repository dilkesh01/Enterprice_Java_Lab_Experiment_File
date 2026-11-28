# Experiment 03: Implementation of CRUD Operations Using Spring Boot REST API

## 1. Introduction

CRUD stands for Create, Read, Update and Delete. These are the four basic operations performed on data in an application.

In this experiment, we implement CRUD operations using Spring Boot REST APIs. A Student Management application is developed to add, retrieve, update and delete student records.

The application uses an in-memory `ArrayList` to temporarily store student information instead of using a database. HTTP methods such as GET, POST, PUT and DELETE are used to perform different operations.

## 2. Aim

To implement Create, Read, Update and Delete (CRUD) operations using Spring Boot REST APIs and manage student records using an in-memory ArrayList.

## 3. Objectives

- Understand the concept of CRUD operations.
- Create and configure a Student model class.
- Understand constructors, getters and setters.
- Store student records using ArrayList.
- Develop REST APIs using Spring Boot.
- Implement GET, POST, PUT and DELETE HTTP methods.
- Receive JSON data using `@RequestBody`.
- Handle URL parameters using `@PathVariable`.
- Test REST APIs using Command Prompt and cURL.

## 4. Software and Technologies Required

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot | Application framework |
| Spring Web | REST API development |
| Maven | Dependency management |
| IntelliJ IDEA | Development environment |
| ArrayList | In-memory data storage |
| JSON | Data exchange format |
| cURL | API testing |

## 5. Theory

### 5.1 CRUD Operations

CRUD represents four basic operations:

| Operation | HTTP Method | Description |
|---|---|---|
| Create | POST | Add a new student |
| Read | GET | Retrieve student information |
| Update | PUT | Modify existing student information |
| Delete | DELETE | Remove a student record |

### 5.2 REST API

REST (Representational State Transfer) is an architectural style used to develop web services. REST APIs allow applications to communicate through HTTP requests and responses.

### 5.3 ArrayList

ArrayList is a collection class in Java that stores multiple objects dynamically.

In this experiment, an ArrayList stores Student objects temporarily while the application is running.

### 5.4 JSON

JSON (JavaScript Object Notation) is a lightweight data format used to exchange information between client and server.

Example:

```json
{
  "id": 4,
  "name": "Neha",
  "email": "neha@example.com"
}
```

## 6. Implementation Steps

### Step 1: Update Student.java

Create or open `Student.java` and replace its existing code with:

```java
package com.example.ucs067.studentmanagement;

public class Student {

    private int id;
    private String name;
    private String email;

    // Default constructor
    public Student() {
    }

    // Parameterized constructor
    public Student(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
```

**Explanation:**

- Default constructor allows Spring to create Student objects during JSON deserialization.
- Parameterized constructor allows manual object creation.
- Getter methods retrieve object values.
- Setter methods modify object values.

### Step 2: Create an In-Memory Student List

Open `HelloController.java`.

Add the following imports:

```java
import java.util.ArrayList;
import java.util.List;
```

Inside the `HelloController` class, create the student list:

```java
private List<Student> students = new ArrayList<>(
    List.of(
        new Student(1, "Rahul", "rahul@example.com"),
        new Student(2, "Priya", "priya@example.com"),
        new Student(3, "Amit", "amit@example.com")
    )
);
```

**Explanation:**

- `List<Student>` stores multiple student objects.
- `ArrayList` provides dynamic storage.
- `List.of()` initializes the list with three sample student records.

Note: The list is stored in application memory and is not permanently saved in a database.

### Step 3: Implement GET API (Retrieve All Students)

Add or replace the existing `getStudents()` method:

```java
@GetMapping("/students")
public List<Student> getStudents() {
    return students;
}
```

**Explanation:**

- `@GetMapping` handles HTTP GET requests.
- The method returns all student records.
- Spring Boot automatically converts the returned objects into JSON.

**URL:**

`http://localhost:8081/students`

### Step 4: Implement POST API (Add Student)

Add the following imports:

```java
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
```

Add the POST method:

```java
@PostMapping("/students")
public Student addStudent(@RequestBody Student student) {
    students.add(student);
    return student;
}
```

**Explanation:**

- `@PostMapping` handles HTTP POST requests.
- `@RequestBody` converts incoming JSON into a Student object.
- `students.add()` inserts the new student into the ArrayList.

**Test using Command Prompt:**

```bash
curl -X POST http://localhost:8081/students -H "Content-Type: application/json" -d "{\"id\":4,\"name\":\"Neha\",\"email\":\"neha@example.com\"}"
```

**Expected Response:**

```json
{
  "id": 4,
  "name": "Neha",
  "email": "neha@example.com"
}
```

To verify the added student, open:

`http://localhost:8081/students`

### Step 5: Implement GET API (Retrieve Student by ID)

Add the following imports:

```java
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
```

Add the following method:

```java
@GetMapping("/students/{id}")
public ResponseEntity<Student> getStudentById(@PathVariable int id) {

    for (Student student : students) {

        if (student.getId() == id) {
            return ResponseEntity.ok(student);
        }
    }

    return ResponseEntity.notFound().build();
}
```

**Explanation:**

- `@GetMapping("/students/{id}")` retrieves a student using their ID.
- `@PathVariable` extracts the ID from the URL.
- `ResponseEntity.ok()` returns HTTP 200 OK.
- `ResponseEntity.notFound().build()` returns HTTP 404 Not Found if the student does not exist.

**Example URL:**

`http://localhost:8081/students/2`

### Step 6: Implement PUT API (Update Student)

Add the following import:

```java
import org.springframework.web.bind.annotation.PutMapping;
```

Add the PUT method:

```java
@PutMapping("/students/{id}")
public ResponseEntity<Student> updateStudent(
        @PathVariable int id,
        @RequestBody Student updatedStudent) {

    for (Student student : students) {

        if (student.getId() == id) {

            student.setName(updatedStudent.getName());
            student.setEmail(updatedStudent.getEmail());

            return ResponseEntity.ok(student);
        }
    }

    return ResponseEntity.notFound().build();
}
```

**Explanation:**

- `@PutMapping` handles HTTP PUT requests.
- `@PathVariable` identifies the student to update.
- `@RequestBody` receives updated student information.
- Setter methods modify the existing student's name and email.

**Test using Command Prompt:**

```bash
curl -X PUT http://localhost:8081/students/2 -H "Content-Type: application/json" -d "{\"id\":2,\"name\":\"Priya Sharma\",\"email\":\"priya.sharma@example.com\"}"
```

**Expected Response:**

```json
{
  "id": 2,
  "name": "Priya Sharma",
  "email": "priya.sharma@example.com"
}
```

### Step 7: Implement DELETE API (Delete Student)

Add the following import:

```java
import org.springframework.web.bind.annotation.DeleteMapping;
```

Add the DELETE method:

```java
@DeleteMapping("/students/{id}")
public ResponseEntity<String> deleteStudent(@PathVariable int id) {

    for (Student student : students) {

        if (student.getId() == id) {

            students.remove(student);

            return ResponseEntity.ok("Student deleted successfully");
        }
    }

    return ResponseEntity.notFound().build();
}
```

**Explanation:**

- `@DeleteMapping` handles HTTP DELETE requests.
- `@PathVariable` identifies the student using their ID.
- `students.remove()` removes the student from the ArrayList.
- HTTP 200 OK indicates successful deletion.
- HTTP 404 Not Found indicates that the student does not exist.

**Test using Command Prompt:**

```bash
curl -X DELETE http://localhost:8081/students/3
```

**Expected Response:**

```text
Student deleted successfully
```

### Step 8: Test Error Handling

After deleting student ID 3, try retrieving the same student again.

```bash
curl -i http://localhost:8081/students/3
```

**Expected Result:**

```text
HTTP/1.1 404
```

This indicates that the requested student record does not exist.

## 7. API Summary

| Operation | HTTP Method | Endpoint | Expected Status |
|---|---|---|---|
| Get All Students | GET | `/students` | 200 OK |
| Add Student | POST | `/students` | 200 OK |
| Get Student by ID | GET | `/students/{id}` | 200 OK / 404 |
| Update Student | PUT | `/students/{id}` | 200 OK / 404 |
| Delete Student | DELETE | `/students/{id}` | 200 OK / 404 |

## 8. Project Structure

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
│   │   │       └── controller/
│   │   │           └── HelloController.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│
├── pom.xml
└── .gitignore
```

## 9. How to Run the Application

1. Open the Student Management project in IntelliJ IDEA.
2. Ensure Java JDK 21 is configured.
3. Allow Maven to download the required dependencies.
4. Run `StudentManagementApplication.java`.
5. Wait until the Spring Boot application starts successfully.
6. Open Command Prompt.
7. Execute the cURL commands provided in the respective CRUD operations.
8. Verify the API responses.

**Base URL:**

`http://localhost:8081`

## 10. Key Concepts Learned

- CRUD operations.
- Spring Boot REST APIs.
- HTTP methods: GET, POST, PUT and DELETE.
- Java classes and objects.
- Constructors, getters and setters.
- ArrayList and List collections.
- JSON data handling.
- `@GetMapping`, `@PostMapping`, `@PutMapping` and `@DeleteMapping`.
- `@RequestBody` and `@PathVariable`.
- ResponseEntity and HTTP status codes.
- API testing using cURL.

## 11. Learning Outcomes

After completing this experiment:

1. Understood the working of CRUD operations.
2. Learned how to create and manage Student objects.
3. Implemented REST APIs using Spring Boot.
4. Learned how to receive and return JSON data.
5. Practiced storing and modifying data using ArrayList.
6. Implemented GET, POST, PUT and DELETE operations.
7. Learned how to handle missing records using HTTP 404.
8. Tested REST APIs using Command Prompt and cURL.

## 12. Result

Successfully implemented CRUD operations in the Student Management application using Spring Boot REST APIs and an in-memory ArrayList. The application supports adding, retrieving, updating and deleting student records through HTTP requests.

## 13. Author

**Name:** Dilkesh Meena  
**Course:** B.Tech – Computer Science and Engineering  
**Institute:** Indian Institute of Information Technology, Sonepat  
**Subject:** Enterprise Java Lab
