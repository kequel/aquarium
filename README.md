# Aquarium Manager

Jakarta EE web application developed as part of the Jakarta EE Tools and Applications laboratory course at Gdańsk University of Technology. It evolved step by step (one commit per laboratory) from a plain Java data model into a secured web application with Jakarta Faces views, a REST API, a JPA database and its own OpenID Connect identity provider.


## Author
- Karolina Glaza [GitHub](https://github.com/kequel)


## System Architecture
The project implements an Aquarium Management system consisting of:

**Aquariums:** Categories with name, volume, water temperature and water type.

**Fish:** Elements living in an aquarium and owned by a user, with optimistic locking, creation and update timestamps and Bean Validation (including a custom `@SpeciesName` validator).

**Users:** Accounts with BCrypt password hashes and roles (`ADMIN`, `USER`), plus avatars stored on disk.

**Jakarta Faces Views:** Aquarium and fish pages with role-based content, AJAX deletion, a dynamic fish filter (Criteria API) and Polish / English translations chosen from the browser language.

**Chat:** Messages sent with AJAX, delivered with WebSocket through CDI events (to everybody or to one user).

**REST API:** JAX-RS controllers for aquariums and fish (`/api`), user registration and avatars served by a servlet.

**Identity Provider:** Separate Spring Boot project (Spring Authorization Server) issuing JWT tokens for users from the shared database; the application logs users in with OpenID Connect.

**Persistence:** H2 database stored in a file, shared by the application and the identity provider.


## Laboratory History
1. Data model: aquarium, fish and user
2. Servlets: users and avatars
3. CDI and JPA with an H2 database
4. Jakarta Faces views
5. JAX-RS REST API
6. Bidirectional JPA relations and fish owners
7. Jakarta Security: JWT and identity provider
8. OpenID login, translations, AJAX, operation logging (CDI interceptor) and chat
9. Optimistic locking, timestamps, Criteria API, filtering and Bean Validation


## Prerequisites
- Java 17+
- Maven 3.9+
- IntelliJ IDEA (optional, run configurations are not committed)


## Running
Start the identity provider:
```bash
cd identity-provider
mvn spring-boot:run
```

Start the application on Payara Micro (in a second terminal):
```bash
mvn package payara-micro:start
```

Test users (password = login): `admin` (administrator), `kevin`, `alice`, `bob`.


## Access Points
Application: [http://localhost:8080/lab8](http://localhost:8080/lab8)

REST API: [http://localhost:8080/lab8/api](http://localhost:8080/lab8/api)

Identity Provider: [http://localhost:9000/.well-known/openid-configuration](http://localhost:9000/.well-known/openid-configuration)


## Technologies Used
- Jakarta EE 10 (Faces, CDI, JPA, EJB, JAX-RS, Servlet, Security, Bean Validation, WebSocket)
- Payara Micro 6
- EclipseLink, H2
- Spring Boot 3, Spring Authorization Server
