# Experiment 07: Input Validation and Centralized Exception Handling in Spring Boot

## 1. Introduction

Input validation is an important part of application development. It ensures that users provide correct and meaningful data before storing it in a database.

Spring Boot provides validation annotations such as `@NotBlank`, `@Email`, and `@Positive` to validate incoming data.

Centralized exception handling allows an application to handle errors in one place instead of writing separate exception-handling code in every controller.

In this experiment, we implement input validation and centralized exception handling in the existing Student Management System using Spring Boot.

We also test invalid and valid student data through REST API requests.

## 2. Aim

To implement input validation and centralized exception handling in a Spring Boot REST API using `@Valid`, `@ExceptionHandler`, and `@RestControllerAdvice`.

## 3. Objectives

- Understand input validation in Spring Boot.
- Add validation dependencies to the Maven project.
- Validate student name, email, and ID fields.
- Use `@NotBlank`, `@Email`, and `@Positive` annotations.
- Enable request validation using `@Valid`.
- Implement centralized exception handling.
- Handle validation errors using `@ExceptionHandler`.
- Return meaningful HTTP 400 Bad Request responses.
- Test valid and invalid POST and PUT requests.
- Maintain data integrity by preventing invalid updates.

## 4. Software and Technologies Required

| Software / Technology | Version / Details |
|---|---|
| IntelliJ IDEA | Community / Ultimate |
| Java | 21 |
| Spring Boot | Existing project version |
| Maven | Build tool |
| Spring Web | REST API development |
| Spring Data JPA | Database operations |
| MySQL | Relational Database |
| Jakarta Validation | Input validation |
| Hibernate | ORM Framework |
| Windows CMD | API testing |

## 5. Implementation Steps

### Step 1: Add Validation Dependency

Open the `pom.xml` file from the root directory of the Student Management project.

Inside the `<dependencies>` section, add:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

This dependency provides validation support using Jakarta Bean Validation.

After adding the dependency, reload Maven to download the required libraries.

### Step 2: Update Student.java

Open the existing `Student.java` class.

Add the following imports:

```java
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
```

Apply validation annotations to the student fields:

```java
@Id
@Positive(message = "Student ID must be a positive number")
private int id;

@NotBlank(message = "Student name is required")
private String name;

@NotBlank(message = "Student email is required")
@Email(message = "Please provide a valid email address")
private String email;
```

Keep the existing constructors, getters, setters, and One-to-Many relationship unchanged.

**Explanation:**

- `@Positive` – Ensures that the student ID is greater than zero.
- `@NotBlank` – Prevents null, empty, or whitespace-only values.
- `@Email` – Checks whether the email address has a valid format.

### Step 3: Enable Validation in HelloController.java

Open `HelloController.java`.

Add the following import:

```java
import jakarta.validation.Valid;
```

Modify the existing POST endpoint:

```java
@PostMapping("/students")
public Student addStudent(
        @Valid @RequestBody Student student) {

    return studentRepository.save(student);
}
```

Modify the PUT endpoint by adding `@Valid` to the request-body parameter:

```java
@Valid @RequestBody Student updatedStudent
```

**Explanation:**

The `@Valid` annotation instructs Spring to validate incoming request data before executing the controller method.

If the student name is blank or the email format is incorrect, validation fails and Spring generates a validation exception.

### Step 4: Create Exception Package

Navigate to the main package:

`com.example.ucs067.studentmanagement`

Right-click the package and select:

New → Package

Enter the package name:

```text
com.example.ucs067.studentmanagement.exception
```

This package will contain centralized exception-handling classes.

### Step 5: Create GlobalExceptionHandler.java

Inside the newly created `exception` package:

Right-click → New → Java Class.

Name the class:

`GlobalExceptionHandler`

Add the following code:

```java
package com.example.ucs067.studentmanagement.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errors);
    }
}
```

**Explanation of Annotations:**

| Annotation | Description |
|---|---|
| `@RestControllerAdvice` | Provides centralized exception handling for REST controllers. |
| `@ExceptionHandler` | Handles a specific type of exception. |

**Working of GlobalExceptionHandler:**

1. Receives the validation exception.
2. Collects field-specific validation errors.
3. Stores error messages in a HashMap.
4. Returns an HTTP 400 Bad Request response.
5. Sends readable error messages in JSON format.

**Example Error Response:**

```json
{
    "name": "Student name is required",
    "email": "Please provide a valid email address"
}
```

### Step 6: Test Invalid Student Data

Run the Spring Boot application on port 8081.

Open Windows Command Prompt.

**Test 1: POST Request with Invalid Data**

Execute:

```bash
curl -i -X POST http://localhost:8081/students -H "Content-Type: application/json" -d "{\"id\":10,\"name\":\"\",\"email\":\"not-an-email\"}"
```

**Expected Result:**

HTTP Status: `400 Bad Request`

Expected JSON response:

```json
{
    "name": "Student name is required",
    "email": "Please provide a valid email address"
}
```

This confirms that the application rejects invalid student data.

### Step 7: Test Valid Student Data

Execute the following command:

```bash
curl -i -X POST http://localhost:8081/students -H "Content-Type: application/json" -d "{\"id\":10,\"name\":\"Neha Sharma\",\"email\":\"neha@example.com\"}"
```

**Expected Result:**

HTTP Status: `200 OK` or `201 Created`, depending on the controller configuration.

Example response:

```json
{
    "id": 10,
    "name": "Neha Sharma",
    "email": "neha@example.com"
}
```

This confirms that valid student data is successfully saved.

### Step 8: Test Validation for PUT Request

Now test validation during student updates.

Execute:

```bash
curl -i -X PUT http://localhost:8081/students/10 -H "Content-Type: application/json" -d "{\"id\":10,\"name\":\"\",\"email\":\"invalid-email\"}"
```

**Expected Result:**

HTTP Status: `400 Bad Request`

The response should contain validation messages for the name and email fields.

This confirms that the same validation rules also work for PUT requests.

### Step 9: Verify That Invalid Data Was Not Saved

To verify that the failed PUT request did not modify the existing student record, execute:

```bash
curl http://localhost:8081/students/10
```

**Expected Result:**

The original student details should remain unchanged:

```json
{
    "id": 10,
    "name": "Neha Sharma",
    "email": "neha@example.com"
}
```

This confirms that invalid updates do not modify existing database records.

## 6. Important Validation and Exception Handling Annotations

| Annotation | Description |
|---|---|
| `@Valid` | Triggers validation of incoming request data. |
| `@NotBlank` | Rejects null, empty, and whitespace-only strings. |
| `@Email` | Validates email format. |
| `@Positive` | Ensures a numeric value is greater than zero. |
| `@RestControllerAdvice` | Provides centralized exception handling. |
| `@ExceptionHandler` | Handles specified exceptions. |
| `@RequestBody` | Converts incoming JSON into a Java object. |

## 7. Application Architecture

```text
       Client / Postman / CMD
                 |
                 |
             REST API
                 |
                 |
          HelloController
                 |
                 |
             @Valid
                 |
          Input Validation
                 |
          ----------------
          |              |
        Valid          Invalid
          |              |
          |              |
     StudentRepository   |
          |              |
          |       GlobalExceptionHandler
          |              |
          |       @ExceptionHandler
          |              |
          |       HTTP 400 Response
          |
       MySQL Database
          |
      Student Record
```

## 8. Key Concepts Learned

1. Input Validation: Ensures that incoming data follows predefined rules.
2. `@NotBlank`: Prevents empty student names and emails.
3. `@Email`: Checks email address format.
4. `@Positive`: Ensures positive student ID values.
5. `@Valid`: Activates validation for incoming API requests.
6. Centralized Exception Handling: Manages application errors in one place.
7. `@RestControllerAdvice`: Provides global exception-handling support.
8. `@ExceptionHandler`: Handles specific exceptions.
9. HTTP 400: Indicates that the client sent invalid request data.
10. Data Integrity: Prevents invalid data from being saved or updated.

## 9. Learning Outcomes

After completing this experiment:

- Learned how to implement input validation in Spring Boot.
- Added validation dependencies using Maven.
- Applied validation annotations to Student entity fields.
- Implemented request validation using `@Valid`.
- Created a centralized exception-handling class.
- Handled validation exceptions using `@ExceptionHandler`.
- Generated meaningful JSON error responses.
- Tested valid and invalid POST and PUT requests.
- Understood how validation helps maintain database integrity.

## 10. Result

Successfully implemented input validation and centralized exception handling in the Spring Boot Student Management application.

Used `@NotBlank`, `@Email`, and `@Positive` annotations to validate student data and `@Valid` to trigger validation for POST and PUT requests.

Created `GlobalExceptionHandler` using `@RestControllerAdvice` and `@ExceptionHandler` to return meaningful HTTP 400 Bad Request responses.

Successfully tested valid and invalid student data and verified that failed update requests do not modify existing database records.
