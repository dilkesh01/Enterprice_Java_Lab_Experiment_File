# Experiment 5: Spring Data JPA Repository

## 1. Introduction

Spring Data JPA simplifies database operations by providing repository interfaces and automatically generating queries from method names.

In this experiment, we extend the `StudentRepository` created in Experiment 4 to implement derived query methods, pagination, and sorting.

These features allow us to search, retrieve, and organize student records without writing SQL queries manually.

## 2. Aim

To implement Spring Data JPA Repository features, including derived query methods, pagination, and sorting, and expose them through Spring Boot REST APIs.

## 3. Objectives

By the end of this experiment, we will be able to:

- Create and use a Spring Data JPA repository.
- Understand derived query methods.
- Search database records without writing SQL queries.
- Implement pagination using `Pageable`.
- Implement sorting using `Sort`.
- Expose repository features through REST endpoints.

## 4. Technologies and Tools Required

- Java 21
- Spring Boot
- Spring Data JPA
- MySQL Database
- Maven
- IntelliJ IDEA
- Postman / Web Browser
- Windows Command Prompt

## 5. Theory

### 5.1 Spring Data JPA Repository

Spring Data JPA provides the `JpaRepository` interface, which offers ready-made database operations such as:

- `findAll()` – Retrieves all records.
- `findById(id)` – Finds a record using its ID.
- `save(student)` – Saves or updates a record.
- `deleteById(id)` – Deletes a record using its ID.

### 5.2 Derived Query Methods

Derived query methods allow us to retrieve database records by defining method names in the repository interface.

Spring Data JPA understands the method name and automatically generates the required database query.

Examples:

| Method | Meaning |
|---|---|
| `findByName(String name)` | Finds students with an exact name match. |
| `findByNameContaining(String keyword)` | Finds students whose names contain the given keyword. |
| `findByEmail(String email)` | Finds students with the specified email. |
| `findByNameStartingWith(String prefix)` | Finds students whose names start with the given prefix. |
| `findByNameIgnoreCase(String name)` | Finds students without considering case differences. |

For example:

```java
List<Student> findByName(String name);
```

Conceptually, this performs the following SQL operation:

```sql
SELECT * FROM students WHERE name = 'Rahul';
```

The SQL query is generated automatically by Spring Data JPA.

## 6. Implementation

### Part 1: Derived Query Methods

**Step 1: Open StudentRepository.java**

Add the following derived query methods:

```java
package com.example.ucs067.studentmanagement.repository;

import com.example.ucs067.studentmanagement.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentRepository
        extends JpaRepository<Student, Integer> {

    List<Student> findByName(String name);

    List<Student> findByNameContaining(String keyword);

    List<Student> findByEmail(String email);
}
```

**Explanation:**

- `findByName()` searches students using an exact name.
- `findByNameContaining()` searches names containing a particular keyword.
- `findByEmail()` searches students using their email address.

**Step 2: Add Search Endpoints in HelloController.java**

Add the following methods inside the controller class:

```java
@GetMapping("/students/search/name/{name}")
public List<Student> searchByName(@PathVariable String name) {
    return studentRepository.findByName(name);
}

@GetMapping("/students/search/name/contains/{keyword}")
public List<Student> searchByNameContaining(@PathVariable String keyword) {
    return studentRepository.findByNameContaining(keyword);
}

@GetMapping("/students/search/email/{email}")
public List<Student> searchByEmail(@PathVariable String email) {
    return studentRepository.findByEmail(email);
}
```

**Step 3: Test Search Endpoints**

Run the Spring Boot application and test the following endpoints:

| HTTP Method | Endpoint | Purpose |
|---|---|---|
| GET | `/students/search/name/Rahul` | Search by exact name |
| GET | `/students/search/name/contains/Rah` | Search by partial name |
| GET | `/students/search/email/rahul@example.com` | Search by email |

Example request:

```text
http://localhost:8081/students/search/name/Rahul
```

Expected response:

```json
[
  {
    "id": 1,
    "name": "Rahul",
    "email": "rahul@example.com"
  }
]
```

### Part 2: Pagination

**What is Pagination?**

Pagination is the process of dividing a large collection of records into smaller pages.

For example, if a database contains 10 students and we request two records per page:

- Page 0 → First 2 students
- Page 1 → Next 2 students
- Page 2 → Next 2 students

Pagination improves data retrieval by avoiding the need to return all records in a single response.

**Step 1: Add Imports in HelloController.java**

```java
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
```

**Step 2: Create Pagination Endpoint**

Add the following method inside `HelloController.java`:

```java
@GetMapping("/students/page")
public Page<Student> getStudentsPage(Pageable pageable) {
    return studentRepository.findAll(pageable);
}
```

**Explanation:**

- `Page<Student>` represents a page of student records.
- `Pageable` contains pagination information.
- `findAll(pageable)` retrieves records according to the requested page and size.

**Step 3: Add Student Records**

If the database contains only one student, add more records using Command Prompt:

```bash
curl -X POST http://localhost:8081/students -H "Content-Type: application/json" -d "{\"id\":2,\"name\":\"Priya\",\"email\":\"priya@example.com\"}"

curl -X POST http://localhost:8081/students -H "Content-Type: application/json" -d "{\"id\":3,\"name\":\"Amit\",\"email\":\"amit@example.com\"}"

curl -X POST http://localhost:8081/students -H "Content-Type: application/json" -d "{\"id\":4,\"name\":\"Neha\",\"email\":\"neha@example.com\"}"

curl -X POST http://localhost:8081/students -H "Content-Type: application/json" -d "{\"id\":5,\"name\":\"Ravi\",\"email\":\"ravi@example.com\"}"
```

**Step 4: Test Pagination**

Use the following endpoints:

```text
http://localhost:8081/students/page?page=0&size=2
```

```text
http://localhost:8081/students/page?page=1&size=2
```

Here:

- `page=0` represents the first page.
- `page=1` represents the second page.
- `size=2` means each page contains a maximum of two records.

The response also contains pagination information such as total elements, total pages, and current page details.

### Part 3: Sorting

**What is Sorting?**

Sorting is the process of arranging database records according to a particular field.

In this experiment, student records are sorted alphabetically according to their names.

**Step 1: Add Sort Import**

Open `HelloController.java` and add:

```java
import org.springframework.data.domain.Sort;
```

**Step 2: Create Sorting Endpoint**

Add the following method inside the controller class:

```java
// GET students sorted by name
@GetMapping("/students/sort/name")
public List<Student> getStudentsSortedByName() {
    return studentRepository.findAll(Sort.by("name"));
}
```

**Explanation:**

- `Sort.by("name")` specifies the field used for sorting.
- `findAll(Sort.by("name"))` retrieves all students in ascending alphabetical order of their names.

**Step 3: Test Sorting**

Run the Spring Boot application and open:

```text
http://localhost:8081/students/sort/name
```

Expected alphabetical order:

1. Amit
2. Neha
3. Priya
4. Rahul
5. Ravi

## 7. REST API Summary

| HTTP Method | Endpoint | Description |
|---|---|---|
| GET | `/students/search/name/{name}` | Search students by exact name |
| GET | `/students/search/name/contains/{keyword}` | Search students by partial name |
| GET | `/students/search/email/{email}` | Search students by email |
| GET | `/students/page?page=0&size=2` | Retrieve students using pagination |
| GET | `/students/sort/name` | Retrieve students sorted by name |

## 8. Project Structure

```text
student-management/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/example/ucs067/studentmanagement/
│       │       ├── Student.java
│       │       ├── StudentManagementApplication.java
│       │       ├── controller/
│       │       │   └── HelloController.java
│       │       └── repository/
│       │           └── StudentRepository.java
│       │
│       └── resources/
│           └── application.properties
│
└── pom.xml
```

## 9. Important Concepts Learned

1. **JpaRepository:** Provides ready-made database operations.
2. **Derived Query Methods:** Generate database queries automatically from method names.
3. **findByName():** Retrieves students using an exact name.
4. **findByNameContaining():** Searches students using partial name matching.
5. **Pageable:** Provides pagination information.
6. **Page:** Represents a page of database records.
7. **Sort:** Arranges database records according to a specified field.
8. **REST API:** Makes repository operations accessible through HTTP endpoints.

## 10. Learning Outcomes

After completing this experiment, I learned how to:

- Create and extend a Spring Data JPA repository.
- Implement derived query methods without writing SQL manually.
- Search student records by name and email.
- Implement pagination using `Page` and `Pageable`.
- Sort student records alphabetically using `Sort`.
- Connect repository methods with Spring Boot REST APIs.

## 11. Result

Successfully implemented Spring Data JPA repository features, including derived query methods, pagination, and sorting. Student records were searched using repository methods, retrieved in pages, and displayed in alphabetical order through REST endpoints without writing manual SQL queries.

## 12. Author

**Name:** Dilkesh Meena  
**Course:** B.Tech – Computer Science and Engineering  
**Institute:** Indian Institute of Information Technology, Sonepat
