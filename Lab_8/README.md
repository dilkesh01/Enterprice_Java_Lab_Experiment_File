# Experiment 08: REST API Testing Using cURL and Automated Testing in Spring Boot

## 1. Introduction

REST APIs allow different applications to communicate with each other through HTTP requests. Testing these APIs is important to verify that they perform the required operations correctly.

cURL is a command-line tool used to send HTTP requests such as GET, POST, PUT, and DELETE. It helps developers test REST API endpoints and verify their responses.

Spring Boot also provides automated testing support using JUnit and MockMvc. These tools allow developers to test API endpoints without manually sending requests through a browser or external API testing tool.

In this experiment, we test the Student Management System REST APIs using Windows Command Prompt (CMD) and implement basic automated API testing using Spring Boot, JUnit, and MockMvc.

## 2. Aim

To test RESTful web services developed using Spring Boot by executing HTTP requests through Windows Command Prompt (cURL), verify CRUD operations and HTTP status codes, and perform basic automated API testing using Spring Boot and JUnit.

## 3. Learning Outcomes

After completing this experiment:

- Understand the role of API testing tools.
- Execute HTTP GET, POST, PUT, and DELETE requests using cURL.
- Send JSON data to REST API endpoints.
- Test CRUD operations connected to a MySQL database.
- Interpret HTTP response status codes.
- Verify whether database records are created, updated, or deleted.
- Perform automated API testing using Spring Boot and JUnit.
- Understand the use of MockMvc for testing REST endpoints.

## 4. HTTP Methods Used in This Experiment

| HTTP Method | Purpose | CRUD Operation |
|---|---|---|
| GET | Retrieve data | Read |
| POST | Create a new record | Create |
| PUT | Update an existing record | Update |
| DELETE | Delete an existing record | Delete |

## 5. Common HTTP Status Codes

| Status Code | Meaning | Description |
|---|---|---|
| 200 | OK | Request executed successfully |
| 201 | Created | New resource created |
| 400 | Bad Request | Invalid request or validation failure |
| 404 | Not Found | Requested resource does not exist |
| 500 | Internal Server Error | Unexpected server-side error |

## 6. Database Correction Commands

Before testing the REST APIs, we verify the MySQL database configuration.

### Step 1: Open MySQL

Open Command Prompt and execute:

```bash
mysql -u root -p
```

Enter the MySQL root password when prompted.

### Step 2: Select the Project Database

```sql
USE studentdb;
```

### Step 3: Check Existing Tables

```sql
SHOW TABLES;
```

### Step 4: Check Students Table Structure

```sql
DESCRIBE students;
```

During testing, it was identified that the `id` column was not configured with AUTO_INCREMENT.

The following database correction steps enable automatic student ID generation while preserving the Student–Course foreign key relationship.

**Note:** Steps 5–7 are one-time database corrections. Do not execute them again if the database is already correctly configured.

### Step 5: Remove the Existing Foreign Key Temporarily

First, identify the actual foreign key name:

```sql
SHOW CREATE TABLE course;
```

Drop the existing foreign key:

```sql
ALTER TABLE course
DROP FOREIGN KEY FKk8cjbc26apsiim9kt00ryasi1;
```

### Step 6: Modify the Student ID Column

```sql
ALTER TABLE students
MODIFY COLUMN id INT NOT NULL AUTO_INCREMENT;
```

### Step 7: Restore the Foreign Key Relationship

```sql
ALTER TABLE course
ADD CONSTRAINT FKk8cjbc26apsiim9kt00ryasi1
FOREIGN KEY (student_id) REFERENCES students(id);
```

### Step 8: Verify the Students Table

```sql
DESCRIBE students;
```

Check that the `id` column displays `auto_increment` under the Extra column.

### Step 9: Verify the Course Table

```sql
DESCRIBE course;
```

Check that the `student_id` foreign key column is still present.

### Step 10: Exit MySQL

```sql
EXIT;
```

## 7. StudentManagement Test File Configuration

Open the following file:

`src/test/java/com/example/ucs067/studentmanagement/StudentManagementApplicationTests.java`

Replace the existing test code with the following:

```java
package com.example.ucs067.studentmanagement;

import org.springframework.http.MediaType;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
class StudentManagementApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoads() {
    }

    @Test
    void helloEndpointReturnsMessage() throws Exception {
        mockMvc.perform(get("/hello"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello, Spring Boot!"));
    }

    @Test
    void invalidStudentDataReturnsBadRequest() throws Exception {

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":10,\"name\":\"\",\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name")
                        .value("Student name is required"))
                .andExpect(jsonPath("$.email")
                        .value("Please provide a valid email address"));
    }
}
```

### Explanation

- `@SpringBootTest` – Loads the Spring Boot application context for testing.
- `@AutoConfigureMockMvc` – Configures MockMvc for testing web endpoints.
- `@Autowired` – Injects the MockMvc object.
- `@Test` – Marks a method as a test case.
- `MockMvc` – Performs HTTP requests without starting an external web server.
- `status().isOk()` – Verifies that the response status is HTTP 200.
- `status().isBadRequest()` – Verifies that the response status is HTTP 400.
- `jsonPath()` – Checks specific values in the JSON response.

## 8. Student.java File Corrections

Open the existing `Student.java` file.

Make the following modifications to support automatic ID generation and validation.

### Step 1: Update Imports

Remove the unused import:

```java
import jakarta.validation.constraints.Positive;
```

Make sure the following imports are present:

```java
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import java.util.ArrayList;
import java.util.List;
```

### Step 2: Update the ID Declaration

Replace:

```java
@Id
private int id;
```

With:

```java
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Integer id;
```

This allows MySQL to automatically generate student IDs.

### Step 3: Update Name and Email Declarations

Use the following validation annotations:

```java
@NotBlank
private String name;

@NotBlank
@Email
private String email;
```

These annotations ensure that student names and emails are not blank and that emails follow a valid format.

### Step 4: Update the Courses Declaration

Replace the existing courses field with:

```java
@OneToMany(mappedBy = "student",
           cascade = CascadeType.ALL,
           orphanRemoval = true)
@JsonManagedReference
private List<Course> courses = new ArrayList<>();
```

This maintains the existing One-to-Many relationship between Student and Course.

### Step 5: Update Constructors

Replace the old three-argument constructor with:

```java
public Student() {
}

public Student(String name, String email) {
    this.name = name;
    this.email = email;
}
```

### Step 6: Update ID Getter and Setter

Use:

```java
public Integer getId() {
    return id;
}

public void setId(Integer id) {
    this.id = id;
}
```

### Step 7: Update Student Object Creation in Controller

Wherever a Student object was previously created using three arguments:

Old code:

```java
new Student(1, "Rahul", "rahul@example.com");
```

Replace with:

```java
new Student("Rahul", "rahul@example.com");
```

The student ID will now be generated automatically by the database.

## 9. REST API Testing Using cURL

Start the Spring Boot application using IntelliJ IDEA.

Make sure the application is running on port 8081.

Open Windows Command Prompt (CMD) and execute the following commands.

### Step 1: Retrieve All Students (GET)

Execute:

```bash
curl -i http://localhost:8081/students
```

Expected Result:

- HTTP Status: 200 OK
- Displays all student records in JSON format.

### Step 2: Retrieve Student by ID (GET)

Execute:

```bash
curl -i http://localhost:8081/students/1
```

Expected Result:

Displays the details of the student whose ID is 1.

### Step 3: Create a New Student (POST)

Execute:

```bash
curl -i -X POST http://localhost:8081/students -H "Content-Type: application/json" -d "{\"name\":\"Karan Verma\",\"email\":\"karan@example.com\"}"
```

Expected Result:

- HTTP Status: 200 OK
- A new student record is created.
- The database automatically generates a student ID.

In this experiment, the generated ID was 11.

### Step 4: Verify the Newly Created Student (GET)

Execute:

```bash
curl -i http://localhost:8081/students/11
```

Expected Result:

Displays the newly created student record:

```json
{
    "id": 11,
    "name": "Karan Verma",
    "email": "karan@example.com"
}
```

### Step 5: Update Student Details (PUT)

Execute:

```bash
curl -i -X PUT http://localhost:8081/students/11 -H "Content-Type: application/json" -d "{\"name\":\"Karan Sharma\",\"email\":\"karan.sharma@example.com\"}"
```

Expected Result:

The student name and email are updated successfully.

### Step 6: Verify Updated Student Details (GET)

Execute:

```bash
curl -i http://localhost:8081/students/11
```

Expected Result:

```json
{
    "id": 11,
    "name": "Karan Sharma",
    "email": "karan.sharma@example.com"
}
```

### Step 7: Delete the Student (DELETE)

Execute:

```bash
curl -i -X DELETE http://localhost:8081/students/11
```

Expected Result:

```text
Student deleted successfully
```

The student record is deleted from the database.

### Step 8: Verify Deletion (GET)

Execute:

```bash
curl -i http://localhost:8081/students/11
```

Expected Result:

```text
HTTP/1.1 404
```

This confirms that the student record has been successfully deleted.

## 10. Automated Testing Using JUnit and MockMvc

Spring Boot supports automated testing through JUnit and MockMvc.

In this experiment, three basic test cases are implemented.

| Test Case | Description | Expected Result |
|---|---|---|
| contextLoads() | Checks whether the application context loads successfully. | Test passes |
| helloEndpointReturnsMessage() | Checks the /hello endpoint response. | HTTP 200 OK |
| invalidStudentDataReturnsBadRequest() | Checks validation for invalid student data. | HTTP 400 Bad Request |

### How to Run Automated Tests

1. Open IntelliJ IDEA.
2. Navigate to `StudentManagementApplicationTests.java`.
3. Right-click the test class.
4. Select Run.
5. Wait for all test cases to execute.
6. Check the test results in the Run window.

If all test cases pass, the automated testing is successful.

## 11. CRUD Operations Summary

| Operation | HTTP Method | API Endpoint | Expected Result |
|---|---|---|---|
| Get all students | GET | /students | Display all students |
| Get student by ID | GET | /students/1 | Display student details |
| Create student | POST | /students | Create new student |
| Update student | PUT | /students/11 | Update student details |
| Delete student | DELETE | /students/11 | Delete student |
| Verify deletion | GET | /students/11 | HTTP 404 |

## 12. Key Concepts Learned

1. REST API Testing: Verifying API functionality using HTTP requests.
2. cURL: A command-line tool for sending HTTP requests.
3. GET: Retrieves existing database records.
4. POST: Creates new database records.
5. PUT: Updates existing records.
6. DELETE: Removes records from the database.
7. HTTP Status Codes: Indicate the result of an API request.
8. AUTO_INCREMENT: Automatically generates primary key values.
9. JUnit: A framework used for automated Java testing.
10. MockMvc: Tests Spring MVC endpoints without an external server.
11. JSON: A format used to exchange data between clients and REST APIs.

## 13. Learning Outcomes

After completing this experiment:

- Successfully tested REST APIs using cURL.
- Executed GET, POST, PUT, and DELETE requests.
- Performed CRUD operations on the MySQL database.
- Understood different HTTP response status codes.
- Verified automatic student ID generation.
- Tested input validation responses.
- Implemented automated test cases using JUnit.
- Used MockMvc to test REST API endpoints.
- Verified database changes after CRUD operations.

## 14. Result

Successfully tested the Student Management System REST APIs using cURL through Windows Command Prompt.

Performed CRUD operations including creating, retrieving, updating, and deleting student records connected to the MySQL database.

Verified HTTP status codes, automatic student ID generation, and validation responses.

Also implemented basic automated API testing using Spring Boot, JUnit, and MockMvc. All the specified REST API operations and automated test cases were verified successfully.
