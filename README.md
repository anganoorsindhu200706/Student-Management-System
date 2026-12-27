<<<<<<< HEAD
# Student Management System - Advanced JPA Practice Project

A small REST API for practising JPA relationships, DTO mapping, pagination and sorting.

## Technology
- Java 17+
- Spring Boot 4.2.0
- Spring MVC, Spring Data JPA, Hibernate
- MySQL 8+
- Maven

## 1. Create the database

```sql
CREATE DATABASE student_management;
```

Update `src/main/resources/application.properties` with your MySQL username and password. Replace `CHANGE_ME`; do not commit real credentials to source control.

## 2. Run the application

From this project folder:

```bash
mvn spring-boot:run
```

Or build and run:

```bash
mvn clean package
java -jar target/student-management-system-0.0.1-SNAPSHOT.jar
```

The API runs on `http://localhost:8080`.

## 3. Try the APIs

### Create a student
`POST /api/students`

```json
{
  "name": "Ananya Rao",
  "email": "ananya@example.com"
}
```

### Add or update the student's one-to-one profile
`PUT /api/students/1/profile`

```json
{
  "address": "Tirupati, Andhra Pradesh",
  "phoneNumber": "9876543210"
}
```

### Create a course
`POST /api/courses`

```json
{
  "title": "Java Full Stack",
  "fee": 12500.00
}
```

### Enroll a student in a course (one-to-many through Enrollment)
`POST /api/students/1/enrollments/1`

```json
{
  "enrolledOn": "2026-12-15",
  "grade": "A"
}
```

The `enrolledOn` property can be omitted; the service then uses today's date.

### Create a club and link a student (many-to-many)
`POST /api/clubs`

```json
{
  "name": "Coding Club"
}
```

Then link the student:
`POST /api/clubs/1/students/1`

### List students with pagination and sorting
`GET /api/students?page=0&size=5&sortBy=name&direction=asc`

Search by partial name:
`GET /api/students?name=ana&page=0&size=3&sortBy=id&direction=desc`

Allowed sort fields are `id`, `name`, and `email`.

### Other student endpoints
- `GET /api/students/{id}`
- `PUT /api/students/{id}`
- `DELETE /api/students/{id}`
- `GET /api/courses`

Use Postman, curl, or the VS Code REST Client extension to send requests.

## Relationship summary
- `Student` ↔ `StudentProfile`: one-to-one; `StudentProfile` owns the foreign key.
- `Student` → `Enrollment`: one-to-many; `Enrollment` owns `student_id`.
- `Course` → `Enrollment`: one-to-many; `Enrollment` owns `course_id`.
- `Club` ↔ `Student`: many-to-many; `Club` owns the `student_clubs` join table.

Why Enrollment is an entity: a student can enrol in many courses and a course can have many students. Enrollment also stores `enrolledOn` and `grade`, so a join entity is more suitable than a plain `@ManyToMany` association.

## Notes
- `spring.jpa.hibernate.ddl-auto=update` is for local classroom practice only. Production systems should use schema migration tools such as Flyway or Liquibase and normally set Hibernate DDL handling to `validate`.
- DTOs are returned instead of JPA entities to avoid exposing persistence details and bidirectional JSON recursion.
- `spring.jpa.open-in-view=false` is enabled. Service methods use transactions and map entities to DTOs while the persistence context is active.
- The pagination endpoint uses an allowlist for sortable fields and validates the page size.
- The many-to-many association is not cascaded to Student because students are shared entities. Deleting a student removes the join-table association first.
=======
# Student-Management-System
A Student Management System using Spring Boot, MySQL and JavaScript
>>>>>>> 857ecbf80983950dc6b1438240aef160cac62867
