# Blog Application REST API


A full-featured Blog REST API built with Spring Boot, Spring Security, and JWT authentication. Supports complete CRUD operations for Posts, Comments, Categories, and Users — with role-based access control (ADMIN vs USER), pagination/sorting, input validation, and auto-generated Swagger/OpenAPI documentation.


---


## Table of Contents


- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Architecture Overview](#architecture-overview)
- [Security & Authentication](#security--authentication)
- [API Endpoints](#api-endpoints)
- [Data Models](#data-models)
- [Exception Handling](#exception-handling)
- [API Versioning](#api-versioning)
- [Database Configuration](#database-configuration)
- [Getting Started](#getting-started)
- [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)


---


## Tech Stack


| Technology               | Version          |
|--------------------------|------------------|
| Java                     | 21               |
| Spring Boot              | 4.0.5            |
| Spring Security          | -                |
| Spring Data JPA          | -                |
| Spring Validation        | -                |
| MySQL                    | -                |
| JWT (JJWT)               | 0.13.0           |
| ModelMapper              | 3.2.6            |
| Lombok                   | -                |
| SpringDoc OpenAPI (Swagger) | 3.0.3         |
| Maven                    | Wrapper included |


---


## Project Structure


```
src/
└── main/
    └── java/
        └── com/blogApp/RestApi/
            ├── config/
            │   └── SecurityConfig.java              # Spring Security config, filter chain
            ├── controller/
            │   ├── AuthController.java              # Login & Register endpoints
            │   ├── PostController.java              # Post CRUD + pagination + category filter
            │   ├── CommentController.java           # Comment CRUD (nested under posts)
            │   └── CategoryController.java          # Category CRUD
            ├── dto/
            │   ├── PostDto.java                     # Post request/response DTO
            │   ├── PostDtoV2.java                   # Versioned post DTO
            │   ├── PostResponse.java                # Paginated post response wrapper
            │   ├── CommentDto.java                  # Comment DTO
            │   ├── CategoryDto.java                 # Category DTO
            │   ├── LoginDto.java                    # Login request payload
            │   ├── RegisterDto.java                 # Register request payload
            │   ├── JWTAuthResponse.java             # JWT token response
            │   └── ErrorDetails.java               # Standardized error response
            ├── entity/
            │   ├── Post.java                        # Post entity (@OneToMany comments, @ManyToOne category)
            │   ├── Comment.java                     # Comment entity (@ManyToOne post)
            │   ├── Category.java                    # Category entity
            │   ├── User.java                        # User entity (@ManyToMany roles)
            │   └── Role.java                        # Role entity (ADMIN / USER)
            ├── exception/
            │   ├── ResourceNotFoundException.java  # 404 handler
            │   ├── BlogAPIException.java            # Custom API exception
            │   └── GlobalExceptionHandler.java     # @ControllerAdvice — centralized error handling
            ├── respository/
            │   └── (JPA repositories for all entities)
            ├── security/
            │   ├── JwtTokenProvider.java            # JWT generate / validate / extract username
            │   ├── JwtAuthenticationFilter.java    # OncePerRequestFilter — validates JWT on each request
            │   ├── JwtAuthenticationEntryPoint.java # 401 Unauthorized entry point
            │   └── CustomUserDetailsService.java   # Loads user from DB for Spring Security
            ├── service/
            │   ├── PostService.java                 # Post service interface
            │   ├── CommentService.java              # Comment service interface
            │   ├── CategoryService.java             # Category service interface
            │   ├── AuthService.java                 # Auth service interface
            │   └── impl/                            # Service implementations
            ├── utils/
            │   ├── AppConstants.java               # Default pagination constants
            │   └── PasswordGeneratorEncoder.java   # BCrypt password encoder utility
            └── RestApiApplication.java
```


---


## Architecture Overview


```
HTTP Client
    │
    ▼
JwtAuthenticationFilter        (validates Bearer token on every request)
    │
    ▼
Controller Layer               (PostController / CommentController / CategoryController / AuthController)
    │
    ▼
Service Layer                  (business logic, DTO ↔ Entity mapping via ModelMapper)
    │
    ▼
Repository Layer               (Spring Data JPA)
    │
    ▼
MySQL Database
```


---


## Security & Authentication


This API uses **JWT (JSON Web Token)** based stateless authentication.


### Flow


1. Register via `POST /api/auth/register`
2. Login via `POST /api/auth/login` — returns a JWT token
3. Include the token in the `Authorization` header for protected endpoints:
   ```
   Authorization: Bearer <your-jwt-token>
   ```


### Role-Based Access Control


| Role    | Permissions                                         |
|---------|-----------------------------------------------------|
| `ADMIN` | Create, Update, Delete posts / categories           |
| `USER`  | Read all posts/comments; create/update/delete own comments |


`@PreAuthorize("hasRole('ADMIN')")` guards write operations on posts and categories.


### JWT Configuration


Add to `application.properties`:
```properties
app.jwt-secret=your-secret-key
app.jwt-expiration-milliseconds=604800000
```


---


## API Endpoints


### Auth — `/api/auth`


| Method | Endpoint           | Description                      | Auth Required |
|--------|--------------------|----------------------------------|---------------|
| POST   | `/api/auth/login`  | Login and receive JWT token      | No            |
| POST   | `/api/auth/signup` | Register a new user              | No            |


**Login Request:**
```json
{ "usernameOrEmail": "admin", "password": "password" }
```
**Login Response:**
```json
{ "accessToken": "eyJ...", "tokenType": "Bearer" }
```


**Register Request:**
```json
{ "name": "Hemanth", "username": "hemanth", "email": "h@example.com", "password": "pass123" }
```


---


### Posts — `/api`


| Method | Endpoint                              | Description                           | Auth Required  |
|--------|---------------------------------------|---------------------------------------|----------------|
| POST   | `/api/posts`                          | Create a new post                     | ADMIN          |
| GET    | `/api/getPosts`                       | Get all posts (no pagination)         | No             |
| GET    | `/api/getPostsWithPagination`         | Get posts with pagination & sorting   | No             |
| GET    | `/api/getPosts/{id}`                  | Get post by ID                        | No             |
| PUT    | `/api/updatePost/{id}`                | Update a post                         | ADMIN          |
| DELETE | `/api/deletePost/{id}`                | Delete a post                         | ADMIN          |
| GET    | `/api/getPosts/category/{categoryId}` | Get all posts by category             | No             |


**Pagination Query Parameters:**


| Param      | Default | Description         |
|------------|---------|---------------------|
| `pageNo`   | 0       | Page number         |
| `pageSize` | 10      | Records per page    |
| `sortBy`   | `id`    | Field to sort by    |
| `sortDir`  | `asc`   | Sort direction      |


---


### Comments — `/api/posts/{postId}/comments`


| Method | Endpoint                                       | Description              | Auth Required |
|--------|------------------------------------------------|--------------------------|---------------|
| POST   | `/api/posts/{postId}/comments`                 | Add a comment to a post  | Yes           |
| GET    | `/api/posts/{postId}/comments`                 | Get all comments on post | No            |
| GET    | `/api/posts/{postId}/comments/{id}`            | Get comment by ID        | No            |
| PUT    | `/api/posts/{postId}/comments/{commentId}`     | Update a comment         | Yes           |
| DELETE | `/api/posts/{postId}/comments/{commentId}`     | Delete a comment         | Yes           |


---


### Categories — `/api/categories`


| Method | Endpoint                                | Description            | Auth Required |
|--------|-----------------------------------------|------------------------|---------------|
| POST   | `/api/categories`                       | Create a category      | ADMIN         |
| GET    | `/api/categories/{id}`                  | Get category by ID     | No            |
| GET    | `/api/categories`                       | Get all categories     | No            |
| PUT    | `/api/categories/updateCategory/{id}`   | Update a category      | ADMIN         |
| DELETE | `/api/categories/deleteCategory/{id}`   | Delete a category      | ADMIN         |


---


## Data Models


### Post Entity


| Field         | Type           | Constraint                    |
|---------------|----------------|-------------------------------|
| `id`          | `Long`         | Auto-generated PK             |
| `title`       | `String`       | Not null, unique              |
| `description` | `String`       | Not null                      |
| `content`     | `String`       | Not null                      |
| `comments`    | `Set<Comment>` | OneToMany, cascade all        |
| `category`    | `Category`     | ManyToOne, lazy fetch         |


### Comment Entity


| Field | Type     | Constraint                  |
|-------|----------|-----------------------------|
| `id`  | `Long`   | Auto-generated PK           |
| `post`| `Post`   | ManyToOne — belongs to post |


### User Entity


| Field      | Type         | Constraint         |
|------------|--------------|--------------------|
| `id`       | `Long`       | Auto-generated PK  |
| `name`     | `String`     | -                  |
| `username` | `String`     | Not null, unique   |
| `email`    | `String`     | Not null, unique   |
| `password` | `String`     | Not null (BCrypt)  |
| `roles`    | `Set<Role>`  | ManyToMany, eager  |


---


## Exception Handling


A `@ControllerAdvice` (`GlobalExceptionHandler`) catches and formats all errors into a consistent `ErrorDetails` response:


```json
{
  "timestamp": "2024-01-01T10:00:00",
  "message": "Resource not found",
  "details": "uri=/api/getPosts/999"
}
```


| Exception                   | HTTP Status |
|-----------------------------|-------------|
| `ResourceNotFoundException` | 404 Not Found |
| `BlogAPIException`          | 400 Bad Request |
| Validation errors           | 400 Bad Request |


---


## API Versioning


The `PostController` includes commented examples of four versioning strategies:
- **URI Path versioning** — `/api/v1/posts`, `/api/v2/posts`
- **Query parameter versioning** — `?version=1`
- **Custom header versioning** — `X-API-VERSION: 1`
- **Content negotiation** — `Accept: application/vnd.app.v1+json`


`PostDtoV2` exists as the versioned response model for v2.


---


## Database Configuration


Add to `src/main/resources/application.properties`:


```properties
spring.datasource.url=jdbc:mysql://localhost:3306/blogdb
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true


app.jwt-secret=your-very-long-secret-key
app.jwt-expiration-milliseconds=604800000
```


---


## Getting Started


### Prerequisites


- Java 21+
- MySQL 8+
- Maven (or use the included `mvnw` wrapper)


### Clone the Repository


```bash
git clone https://github.com/HemanthkumarS0120/BlogApplication_RestAPI.git
cd BlogApplication_RestAPI
```


---


## Running the Application


**Linux/Mac:**
```bash
./mvnw spring-boot:run
```


**Windows:**
```bash
mvnw.cmd spring-boot:run
```


The application starts on **http://localhost:8080**.


---


## API Documentation


Swagger UI is auto-generated via SpringDoc OpenAPI and available at:


```
http://localhost:8080/swagger-ui.html
```


All endpoints are documented with operation summaries and response codes via `@Tag` and `@Operation` annotations. Protected endpoints require the JWT Bearer token to be set in the Swagger UI "Authorize" button.


# Blog Application REST API


A full-featured Blog REST API built with Spring Boot, Spring Security, and JWT authentication. Supports complete CRUD operations for Posts, Comments, Categories, and Users — with role-based access control (ADMIN vs USER), pagination/sorting, input validation, and auto-generated Swagger/OpenAPI documentation.


---


## Table of Contents


- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Architecture Overview](#architecture-overview)
- [Security & Authentication](#security--authentication)
- [API Endpoints](#api-endpoints)
- [Data Models](#data-models)
- [Exception Handling](#exception-handling)
- [API Versioning](#api-versioning)
- [Database Configuration](#database-configuration)
- [Getting Started](#getting-started)
- [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)


---


## Tech Stack


| Technology               | Version          |
|--------------------------|------------------|
| Java                     | 21               |
| Spring Boot              | 4.0.5            |
| Spring Security          | -                |
| Spring Data JPA          | -                |
| Spring Validation        | -                |
| MySQL                    | -                |
| JWT (JJWT)               | 0.13.0           |
| ModelMapper              | 3.2.6            |
| Lombok                   | -                |
| SpringDoc OpenAPI (Swagger) | 3.0.3         |
| Maven                    | Wrapper included |


---


## Project Structure


```
src/
└── main/
    └── java/
        └── com/blogApp/RestApi/
            ├── config/
            │   └── SecurityConfig.java              # Spring Security config, filter chain
            ├── controller/
            │   ├── AuthController.java              # Login & Register endpoints
            │   ├── PostController.java              # Post CRUD + pagination + category filter
            │   ├── CommentController.java           # Comment CRUD (nested under posts)
            │   └── CategoryController.java          # Category CRUD
            ├── dto/
            │   ├── PostDto.java                     # Post request/response DTO
            │   ├── PostDtoV2.java                   # Versioned post DTO
            │   ├── PostResponse.java                # Paginated post response wrapper
            │   ├── CommentDto.java                  # Comment DTO
            │   ├── CategoryDto.java                 # Category DTO
            │   ├── LoginDto.java                    # Login request payload
            │   ├── RegisterDto.java                 # Register request payload
            │   ├── JWTAuthResponse.java             # JWT token response
            │   └── ErrorDetails.java               # Standardized error response
            ├── entity/
            │   ├── Post.java                        # Post entity (@OneToMany comments, @ManyToOne category)
            │   ├── Comment.java                     # Comment entity (@ManyToOne post)
            │   ├── Category.java                    # Category entity
            │   ├── User.java                        # User entity (@ManyToMany roles)
            │   └── Role.java                        # Role entity (ADMIN / USER)
            ├── exception/
            │   ├── ResourceNotFoundException.java  # 404 handler
            │   ├── BlogAPIException.java            # Custom API exception
            │   └── GlobalExceptionHandler.java     # @ControllerAdvice — centralized error handling
            ├── respository/
            │   └── (JPA repositories for all entities)
            ├── security/
            │   ├── JwtTokenProvider.java            # JWT generate / validate / extract username
            │   ├── JwtAuthenticationFilter.java    # OncePerRequestFilter — validates JWT on each request
            │   ├── JwtAuthenticationEntryPoint.java # 401 Unauthorized entry point
            │   └── CustomUserDetailsService.java   # Loads user from DB for Spring Security
            ├── service/
            │   ├── PostService.java                 # Post service interface
            │   ├── CommentService.java              # Comment service interface
            │   ├── CategoryService.java             # Category service interface
            │   ├── AuthService.java                 # Auth service interface
            │   └── impl/                            # Service implementations
            ├── utils/
            │   ├── AppConstants.java               # Default pagination constants
            │   └── PasswordGeneratorEncoder.java   # BCrypt password encoder utility
            └── RestApiApplication.java
```


---


## Architecture Overview


```
HTTP Client
    │
    ▼
JwtAuthenticationFilter        (validates Bearer token on every request)
    │
    ▼
Controller Layer               (PostController / CommentController / CategoryController / AuthController)
    │
    ▼
Service Layer                  (business logic, DTO ↔ Entity mapping via ModelMapper)
    │
    ▼
Repository Layer               (Spring Data JPA)
    │
    ▼
MySQL Database
```


---


## Security & Authentication


This API uses **JWT (JSON Web Token)** based stateless authentication.


### Flow


1. Register via `POST /api/auth/register`
2. Login via `POST /api/auth/login` — returns a JWT token
3. Include the token in the `Authorization` header for protected endpoints:
   ```
   Authorization: Bearer <your-jwt-token>
   ```


### Role-Based Access Control


| Role    | Permissions                                         |
|---------|-----------------------------------------------------|
| `ADMIN` | Create, Update, Delete posts / categories           |
| `USER`  | Read all posts/comments; create/update/delete own comments |


`@PreAuthorize("hasRole('ADMIN')")` guards write operations on posts and categories.


### JWT Configuration


Add to `application.properties`:
```properties
app.jwt-secret=your-secret-key
app.jwt-expiration-milliseconds=604800000
```


---


## API Endpoints


### Auth — `/api/auth`


| Method | Endpoint           | Description                      | Auth Required |
|--------|--------------------|----------------------------------|---------------|
| POST   | `/api/auth/login`  | Login and receive JWT token      | No            |
| POST   | `/api/auth/signup` | Register a new user              | No            |


**Login Request:**
```json
{ "usernameOrEmail": "admin", "password": "password" }
```
**Login Response:**
```json
{ "accessToken": "eyJ...", "tokenType": "Bearer" }
```


**Register Request:**
```json
{ "name": "Hemanth", "username": "hemanth", "email": "h@example.com", "password": "pass123" }
```


---


### Posts — `/api`


| Method | Endpoint                              | Description                           | Auth Required  |
|--------|---------------------------------------|---------------------------------------|----------------|
| POST   | `/api/posts`                          | Create a new post                     | ADMIN          |
| GET    | `/api/getPosts`                       | Get all posts (no pagination)         | No             |
| GET    | `/api/getPostsWithPagination`         | Get posts with pagination & sorting   | No             |
| GET    | `/api/getPosts/{id}`                  | Get post by ID                        | No             |
| PUT    | `/api/updatePost/{id}`                | Update a post                         | ADMIN          |
| DELETE | `/api/deletePost/{id}`                | Delete a post                         | ADMIN          |
| GET    | `/api/getPosts/category/{categoryId}` | Get all posts by category             | No             |


**Pagination Query Parameters:**


| Param      | Default | Description         |
|------------|---------|---------------------|
| `pageNo`   | 0       | Page number         |
| `pageSize` | 10      | Records per page    |
| `sortBy`   | `id`    | Field to sort by    |
| `sortDir`  | `asc`   | Sort direction      |


---


### Comments — `/api/posts/{postId}/comments`


| Method | Endpoint                                       | Description              | Auth Required |
|--------|------------------------------------------------|--------------------------|---------------|
| POST   | `/api/posts/{postId}/comments`                 | Add a comment to a post  | Yes           |
| GET    | `/api/posts/{postId}/comments`                 | Get all comments on post | No            |
| GET    | `/api/posts/{postId}/comments/{id}`            | Get comment by ID        | No            |
| PUT    | `/api/posts/{postId}/comments/{commentId}`     | Update a comment         | Yes           |
| DELETE | `/api/posts/{postId}/comments/{commentId}`     | Delete a comment         | Yes           |


---


### Categories — `/api/categories`


| Method | Endpoint                                | Description            | Auth Required |
|--------|-----------------------------------------|------------------------|---------------|
| POST   | `/api/categories`                       | Create a category      | ADMIN         |
| GET    | `/api/categories/{id}`                  | Get category by ID     | No            |
| GET    | `/api/categories`                       | Get all categories     | No            |
| PUT    | `/api/categories/updateCategory/{id}`   | Update a category      | ADMIN         |
| DELETE | `/api/categories/deleteCategory/{id}`   | Delete a category      | ADMIN         |


---


## Data Models


### Post Entity


| Field         | Type           | Constraint                    |
|---------------|----------------|-------------------------------|
| `id`          | `Long`         | Auto-generated PK             |
| `title`       | `String`       | Not null, unique              |
| `description` | `String`       | Not null                      |
| `content`     | `String`       | Not null                      |
| `comments`    | `Set<Comment>` | OneToMany, cascade all        |
| `category`    | `Category`     | ManyToOne, lazy fetch         |


### Comment Entity


| Field | Type     | Constraint                  |
|-------|----------|-----------------------------|
| `id`  | `Long`   | Auto-generated PK           |
| `post`| `Post`   | ManyToOne — belongs to post |


### User Entity


| Field      | Type         | Constraint         |
|------------|--------------|--------------------|
| `id`       | `Long`       | Auto-generated PK  |
| `name`     | `String`     | -                  |
| `username` | `String`     | Not null, unique   |
| `email`    | `String`     | Not null, unique   |
| `password` | `String`     | Not null (BCrypt)  |
| `roles`    | `Set<Role>`  | ManyToMany, eager  |


---


## Exception Handling


A `@ControllerAdvice` (`GlobalExceptionHandler`) catches and formats all errors into a consistent `ErrorDetails` response:


```json
{
  "timestamp": "2024-01-01T10:00:00",
  "message": "Resource not found",
  "details": "uri=/api/getPosts/999"
}
```


| Exception                   | HTTP Status |
|-----------------------------|-------------|
| `ResourceNotFoundException` | 404 Not Found |
| `BlogAPIException`          | 400 Bad Request |
| Validation errors           | 400 Bad Request |


---


## API Versioning


The `PostController` includes commented examples of four versioning strategies:
- **URI Path versioning** — `/api/v1/posts`, `/api/v2/posts`
- **Query parameter versioning** — `?version=1`
- **Custom header versioning** — `X-API-VERSION: 1`
- **Content negotiation** — `Accept: application/vnd.app.v1+json`


`PostDtoV2` exists as the versioned response model for v2.


---


## Database Configuration


Add to `src/main/resources/application.properties`:


```properties
spring.datasource.url=jdbc:mysql://localhost:3306/blogdb
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true


app.jwt-secret=your-very-long-secret-key
app.jwt-expiration-milliseconds=604800000
```


---


## Getting Started


### Prerequisites


- Java 21+
- MySQL 8+
- Maven (or use the included `mvnw` wrapper)


### Clone the Repository


```bash
git clone https://github.com/HemanthkumarS0120/BlogApplication_RestAPI.git
cd BlogApplication_RestAPI
```


---


## Running the Application


**Linux/Mac:**
```bash
./mvnw spring-boot:run
```


**Windows:**
```bash
mvnw.cmd spring-boot:run
```


The application starts on **http://localhost:8080**.


---


## API Documentation


Swagger UI is auto-generated via SpringDoc OpenAPI and available at:


```
http://localhost:8080/swagger-ui.html
```


All endpoints are documented with operation summaries and response codes via `@Tag` and `@Operation` annotations. Protected endpoints require the JWT Bearer token to be set in the Swagger UI "Authorize" button.



