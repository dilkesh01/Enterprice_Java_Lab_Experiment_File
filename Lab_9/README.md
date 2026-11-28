# Experiment 09: Basic Authentication to the API with Spring Security

## 1. Introduction

Spring Security is a powerful framework used to secure Spring Boot applications. It provides authentication and authorization mechanisms to protect REST APIs from unauthorized access.

In this experiment, we integrate Spring Security into the existing Student Management application and configure Basic Authentication. We first observe Spring Security's default security mechanism, configure our own username and password, and then create a custom `SecurityConfig.java` class to protect REST API endpoints.

We also test public and protected endpoints using cURL from Windows Command Prompt.

## 2. Aim

To implement Basic Authentication in a Spring Boot REST API using Spring Security and protect student management endpoints from unauthorized access.

## 3. Learning Outcomes

After completing this experiment, we will be able to:

- Understand the role of Spring Security in Spring Boot applications.
- Add Spring Security dependency using Maven.
- Understand default authentication provided by Spring Security.
- Configure a custom username and password.
- Implement HTTP Basic Authentication.
- Create a custom `SecurityConfig.java` configuration class.
- Configure public and protected REST API endpoints.
- Test authentication using cURL.
- Understand HTTP status codes `200 OK` and `401 Unauthorized`.

## 4. Software and Technologies Used

| Software / Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| IntelliJ IDEA | Development environment |
| Spring Boot | Backend framework |
| Spring Security | API authentication and security |
| Maven | Dependency management |
| MySQL | Database |
| Windows Command Prompt | API testing using cURL |
| Google Chrome | Browser-based testing |

## 5. Implementation Steps

### Step 1: Add Spring Security Dependency

Open the `pom.xml` file in the root `student-management` project folder.

Inside the `<dependencies>` section, add:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

Save the file using `Ctrl + S`.

Click **Load Maven Changes** in IntelliJ IDEA if the option appears.

Maven downloads the required Spring Security libraries.

### Step 2: Restart the Application and Observe Default Security

Run the `StudentManagementApplication` class.

After starting the application, check the IntelliJ Run console for a message similar to:

```text
Using generated security password:
xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx
```

Spring Security automatically generates a temporary password when its default user configuration is active.

Now open the browser and visit:

```text
http://localhost:8081/students
```

**Expected Result:**

Previously, the API displayed student records directly. After adding Spring Security, unauthenticated requests are blocked.

Depending on the browser and security configuration, a login page or authentication prompt may appear.

**Concept: Authentication**

Authentication is the process of verifying a user's identity before allowing access to protected resources.

### Step 3: Log In Using Default Credentials

Spring Security provides default credentials when no custom username and password are configured.

| Field | Value |
|---|---|
| Username | `user` |
| Password | Generated password from IntelliJ console |

Copy the generated password from the Run console and enter it on the browser authentication screen.

**Expected Result:**

After successful authentication, the browser displays the existing student records and their associated courses.

The actual response depends on the records stored in the MySQL database.

**Security Flow:**

Before adding Spring Security:

```text
Browser → Student API → Student Records
```

After adding Spring Security:

```text
Browser → Authentication → Student API → Student Records
```

Spring Security's default configuration provides form-based login for browser access.

### Step 4: Configure Our Own Username and Password

Instead of using a temporary generated password, we configure fixed credentials for classroom demonstration.

Open:

```text
src/main/resources/application.properties
```

Keep the existing database and server configurations unchanged.

Add the following properties at the bottom:

```properties
spring.security.user.name=admin
spring.security.user.password=admin123
```

Save the file using `Ctrl + S`.

Stop and restart the Spring Boot application.

**Configured Credentials:**

| Field | Value |
|---|---|
| Username | `admin` |
| Password | `admin123` |

Now open a new Incognito window using:

```text
Ctrl + Shift + N
```

Visit:

```text
http://localhost:8081/students
```

Enter the configured username and password.

**Expected Result:**

After successful authentication, the browser displays all existing student records.

**Important:** These credentials are only for local classroom demonstration. Never use simple fixed credentials in a deployed application.

### Step 5: Create SecurityConfig.java

Now we configure HTTP Basic Authentication explicitly using Spring Security.

#### 5.1 Create a config Package

Navigate to:

```text
src/main/java/com/example/ucs067/studentmanagement
```

Right-click the `studentmanagement` package and select:

```text
New → Package
```

Enter:

```text
config
```

#### 5.2 Create SecurityConfig.java

Right-click the newly created `config` package and select:

```text
New → Java Class
```

Enter:

```text
SecurityConfig
```

#### 5.3 Add Security Configuration Code

Replace the contents of `SecurityConfig.java` with:

```java
package com.example.ucs067.studentmanagement.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    HttpMethod.GET, "/hello"
                ).permitAll()

                .anyRequest().authenticated()
            )

            .httpBasic(withDefaults());

        return http.build();
    }
}
```

#### 5.4 Understanding the Configuration

| Annotation / Method | Purpose |
|---|---|
| `@Configuration` | Marks the class as a configuration class. |
| `@Bean` | Registers the security filter chain as a Spring Bean. |
| `SecurityFilterChain` | Defines the security rules for HTTP requests. |
| `HttpSecurity` | Used to configure web security. |
| `csrf.disable()` | Disables CSRF protection for this local API exercise. |
| `authorizeHttpRequests()` | Defines access rules for API endpoints. |
| `requestMatchers()` | Selects specific HTTP requests or endpoints. |
| `permitAll()` | Allows access without authentication. |
| `authenticated()` | Requires successful authentication. |
| `httpBasic()` | Enables HTTP Basic Authentication. |
| `http.build()` | Builds and returns the security filter chain. |

**Important Notes:**

- The `/hello` GET endpoint is publicly accessible.
- All other requests require authentication.
- HTTP Basic Authentication sends credentials through the HTTP `Authorization` header.
- Disabling CSRF is suitable for this local HTTP Basic API exercise. Do not blindly apply this configuration to browser applications that use cookie-based sessions.

#### 5.5 Save and Restart the Application

Save the file using `Ctrl + S`.

Run `StudentManagementApplication.java` again.

Wait until Spring Boot starts successfully on port `8081`.

The application continues using the credentials configured in `application.properties`:

```text
Username: admin
Password: admin123
```

### Step 6: Test Authentication Using cURL

Open Windows Command Prompt and execute the following commands individually.

#### Test 1: Access Public Endpoint

```bash
curl -i http://localhost:8081/hello
```

**Expected Result:**

```text
HTTP/1.1 200
Hello, Spring Boot!
```

No username or password is required because `/hello` is a public endpoint.

#### Test 2: Access Protected Endpoint Without Credentials

```bash
curl -i http://localhost:8081/students
```

**Expected Result:**

```text
HTTP/1.1 401
```

The request is rejected because authentication credentials were not provided.

#### Test 3: Access Protected Endpoint With Correct Credentials

```bash
curl -i -u admin:admin123 http://localhost:8081/students
```

**Expected Result:**

```text
HTTP/1.1 200
```

The response contains the student records stored in the database.

#### Test 4: Access Protected Endpoint With Incorrect Credentials

```bash
curl -i -u admin:wrong123 http://localhost:8081/students
```

**Expected Result:**

```text
HTTP/1.1 401
```

Access is denied because the supplied password is incorrect.

## 6. Final Security Configuration

After completing the experiment, the application follows these security rules:

| Endpoint | Authentication Required? | Expected Result |
|---|---|---|
| `GET /hello` | No | `200 OK` |
| `GET /students` | Yes | `200 OK` with valid credentials |
| `GET /students` | Yes | `401 Unauthorized` without credentials |
| `GET /courses` | Yes | `200 OK` with valid credentials |
| Other endpoints | Yes | Authentication required |

**Note:** The `/hello` endpoint is public only for the GET HTTP method. Other HTTP methods or endpoints remain protected unless additional rules are configured.

## 7. Project Structure

After completing Experiment 09, the relevant project structure is:

```text
student-management/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/ucs067/studentmanagement/
│   │   │       │
│   │   │       ├── config/
│   │   │       │   └── SecurityConfig.java
│   │   │       │
│   │   │       ├── controller/
│   │   │       │   └── HelloController.java
│   │   │       │
│   │   │       ├── repository/
│   │   │       │
│   │   │       ├── exception/
│   │   │       │
│   │   │       ├── Student.java
│   │   │       ├── Course.java
│   │   │       └── StudentManagementApplication.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│       └── java/
│
├── pom.xml
└── README.md
```

## 8. Important Concepts

### Authentication

Authentication verifies the identity of a user before allowing access to protected resources.

### HTTP Basic Authentication

HTTP Basic Authentication is an authentication mechanism in which the client sends a username and password through the HTTP Authorization header.

### Public Endpoint

A public endpoint allows access without requiring authentication.

Example:

```java
.requestMatchers(HttpMethod.GET, "/hello").permitAll()
```

### Protected Endpoint

A protected endpoint requires valid authentication credentials.

Example:

```java
.anyRequest().authenticated()
```

### HTTP Status Codes

| Status Code | Meaning |
|---|---|
| 200 OK | Request successful |
| 401 Unauthorized | Authentication is missing or invalid |

## 9. Result

Successfully integrated Spring Security into the Student Management Spring Boot application and implemented HTTP Basic Authentication.

Configured a custom username and password, created a `SecurityConfig.java` class, and secured REST API endpoints.

Verified that the public `/hello` endpoint is accessible without authentication, while protected endpoints such as `/students` and `/courses` require valid credentials.

The experiment demonstrates how Spring Security protects REST APIs from unauthorized access.

## 10. Screenshots for GitHub

Add screenshots of the following steps to demonstrate successful completion:

1. Spring Security dependency added in `pom.xml`.
2. Generated Spring Security password in IntelliJ console.
3. Default authentication screen in Chrome.
4. Successful login using default credentials.
5. Custom username and password in `application.properties`.
6. `SecurityConfig.java` source code.
7. Public `/hello` endpoint returning `200 OK`.
8. Protected `/students` endpoint returning `401 Unauthorized` without credentials.
9. Protected `/students` endpoint returning `200 OK` with correct credentials.
10. Incorrect credentials returning `401 Unauthorized`.

Suggested folder structure:

```text
Experiment-09/
│
├── README.md
│
├── student-management/
│   ├── src/
│   ├── pom.xml
│   └── .gitignore
│
└── screenshots/
    ├── security-dependency.png
    ├── generated-password.png
    ├── default-login.png
    ├── custom-credentials.png
    ├── security-config.png
    ├── public-endpoint.png
    ├── unauthorized-request.png
    ├── successful-authentication.png
    └── incorrect-credentials.png
```

---
**Experiment 09 Completed Successfully**
