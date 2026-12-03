# Real-Time Chat Application – Backend

A backend service for a room-based real-time chat application, built with **Java 21 and Spring Boot**. It exposes REST APIs for room operations and uses **WebSocket with STOMP/SockJS** for real-time messaging. **Spring Data JPA and Hibernate** provide persistence with **MySQL 8**.

> **Documentation note:** This README uses the implementation details shared for this project. Verify controller-specific routes, response bodies, and message payload fields against your current source code before treating them as a formal API contract.

## Features

- Create chat rooms using a room name.
- Look up rooms by room name.
- Establish WebSocket connections using SockJS/STOMP.
- Publish and subscribe to room-specific message destinations.
- Persist application data in MySQL using Spring Data JPA/Hibernate.
- Configure the server port, database connection, and frontend origin through environment variables.
- Containerize the application with Docker.
- Support deployment using Amazon ECR, ECS Fargate, and Amazon RDS for MySQL.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming language |
| Spring Boot 4.1.1 | Application framework |
| Spring Web | REST API development |
| Spring Data JPA | Database access and persistence |
| Hibernate | ORM / JPA implementation |
| MySQL 8 | Relational database |
| WebSocket | Full-duplex real-time communication |
| STOMP | Messaging protocol over WebSocket |
| SockJS | WebSocket fallback support |
| Docker | Containerization |
| Amazon ECR | Container image registry |
| Amazon ECS Fargate | Container runtime |
| Amazon RDS | Managed MySQL database |

## Architecture

The backend acts as the central service between the React frontend and the MySQL database.

```text
                 React Frontend
                       |
             ----------------------
             |                    |
          REST API             WebSocket
             |                (SockJS/STOMP)
             |                    |
             -----------+----------
                        |
                Spring Boot Backend
                        |
          -----------------------------
          |                           |
     Room / Message              WebSocket
       Controllers              Configuration
          |                           |
          -----------+-----------------
                     |
              Service / Repository
                     |
              Spring Data JPA
                     |
                  MySQL 8
```

### Backend folder structure

The following tree reflects the packages and files visible in the backend project in Eclipse. The Java package is `com.chat.app.Real_Time_Chat_Application`.

```text
Real_Time_Chat_Application/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/chat/app/Real_Time_Chat_Application/
│   │   │       ├── RealTimeChatApplication.java
│   │   │       ├── config/
│   │   │       │   └── WebSocketConfig.java
│   │   │       ├── controller/
│   │   │       │   ├── ChatController.java
│   │   │       │   └── RoomController.java
│   │   │       ├── dto/
│   │   │       │   └── MessageRequestDTO.java
│   │   │       ├── entity/
│   │   │       │   ├── Message.java
│   │   │       │   └── Room.java
│   │   │       ├── repository/
│   │   │       │   ├── MessageRepository.java
│   │   │       │   └── RoomRepository.java
│   │   │       └── service/
│   │   │           ├── MessageService.java
│   │   │           └── RoomService.java
│   │   └── resources/
│   └── test/
│       └── java/
├── .mvn/                         # Maven Wrapper configuration
├── .settings/                    # Eclipse project settings
├── .classpath                    # Eclipse classpath metadata
├── .factorypath                  # Eclipse annotation-processing metadata
├── .project                      # Eclipse project metadata
├── .dockerignore                 # Files excluded from Docker build context
├── .env.docker                   # Docker environment configuration (keep secrets out)
├── .gitattributes                # Git attributes
├── .gitignore                    # Git ignore rules
├── Dockerfile                    # Docker image definition
├── mvnw                          # Maven Wrapper (Unix/macOS)
├── mvnw.cmd                      # Maven Wrapper (Windows)
└── pom.xml                       # Maven dependencies and build configuration
```

> **Generated folders:** Eclipse may also show `bin/` and Maven may generate `target/` during builds. These are build outputs, not application source packages; they should normally remain excluded from Git through `.gitignore`.

#### Package responsibilities

| Package / file | Responsibility |
|---|---|
| `config` | WebSocket endpoint, broker, and messaging configuration. |
| `controller` | Handles room REST operations and incoming chat messages. |
| `dto` | Defines request/transfer objects used by the API and messaging layer. |
| `entity` | JPA entities mapped to database tables, including `Message` and `Room`. |
| `repository` | Spring Data JPA interfaces for database access. |
| `service` | Application logic for room and message operations. |
| `RealTimeChatApplication.java` | Spring Boot application entry point. |
| `src/main/resources` | Application configuration and runtime resources. |
| `src/test/java` | Automated tests. |

### REST communication

REST APIs handle room-related operations, including room creation and room lookup.

### WebSocket communication

The shared WebSocket configuration uses `/topic` as the simple-broker destination prefix and `/app` as the application destination prefix. The frontend sends messages to an application destination handled by a backend message mapping, while clients subscribe to the relevant room topic.

The exact `@MessageMapping` destination and message payload are defined by the backend message controller. Keep these values aligned with the frontend STOMP configuration.

## Project Configuration

The application is configured to use port `8081` by default. Database settings are supplied through environment variables rather than hard-coded credentials.

Example `application.properties` pattern:

```properties
server.port=${PORT:8081}

spring.datasource.url=${SPRING_DATASOURCE_URL}
spring.datasource.username=${SPRING_DATASOURCE_USERNAME}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD}

app.frontend-url=${APP_FRONTEND_URL:http://localhost:5173}
```

Use the property names found in your actual `application.properties` file. Never commit database passwords, AWS credentials, or production secrets to GitHub.

## Environment Variables

| Variable | Description | Local example / default |
|---|---|---|
| `PORT` | HTTP server port | `8081` |
| `SPRING_DATASOURCE_URL` | JDBC URL for MySQL | `jdbc:mysql://localhost:3306/real_time_chat_app` |
| `SPRING_DATASOURCE_USERNAME` | MySQL application username | `chat_app_user` |
| `SPRING_DATASOURCE_PASSWORD` | MySQL application password | Set privately; do not commit |
| `APP_FRONTEND_URL` | Allowed frontend origin used by application configuration | `http://localhost:5173` |

For ECS, configure these values in the task definition or inject secrets using a secrets manager. Use the actual RDS endpoint and credentials only in the secure deployment configuration.

## Database Setup

The database name used for this project is `real_time_chat_app`.

1. Install and start MySQL 8, or use an accessible MySQL instance.
2. Create the database:

```sql
CREATE DATABASE real_time_chat_app;
```

3. Create a dedicated application user and grant only the permissions required by the application. Example for local development:

```sql
CREATE USER 'chat_app_user'@'localhost' IDENTIFIED BY 'REPLACE_WITH_A_STRONG_PASSWORD';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
ON real_time_chat_app.* TO 'chat_app_user'@'localhost';
FLUSH PRIVILEGES;
```

If the application connects from a container or remote host, configure the MySQL account host pattern and network rules appropriately. Do not use the MySQL root account for the application.

## API Documentation

### REST API

The room API base path used by the project is:

```text
/api/v1/rooms
```

| Method | Endpoint | Description | Notes |
|---|---|---|---|
| `POST` | `/api/v1/rooms?roomName={roomName}` | Create a room using its name | Confirm response body and status in the controller |
| — | Room lookup by room name | Find an existing room by its name | Verify the HTTP method and exact route in the room controller |

Example room creation request:

```http
POST http://localhost:8081/api/v1/rooms?roomName=general
```

The response format and HTTP status depend on the controller implementation. Add a response example after verifying the actual code.

### WebSocket / STOMP Configuration

The shared backend configuration includes these settings:

| Setting | Value |
|---|---|
| SockJS endpoint | `/chat` |
| Additional configured endpoint | `/chat-ws` (confirm whether this endpoint is used by the current frontend) |
| Application destination prefix | `/app` |
| Simple broker destination prefix | `/topic` |

The frontend must connect to the enabled SockJS endpoint and use the destinations declared by the backend message controller. Destination names, including room identifiers, must match exactly.

**Verify in source before publishing:** the exact `@MessageMapping` path, room topic naming convention, message JSON fields, and whether both `/chat` and `/chat-ws` are actively used. These details are not established by the configuration summary alone.

## Run Locally

### Prerequisites

- JDK 21
- MySQL 8
- Git
- Maven, if the repository uses `pom.xml` (or the build tool configured by your project)

### 1. Clone the repository

```bash
git clone YOUR_BACKEND_GITHUB_URL
cd Real_Time_Chat_Application
```

Replace `YOUR_BACKEND_GITHUB_URL` with your actual backend repository URL.

### 2. Configure MySQL

Create the `real_time_chat_app` database and set the datasource environment variables described above.

### 3. Start the application

If your repository includes the Maven Wrapper, run the matching command.

**Windows PowerShell:**

```powershell
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**

```bash
./mvnw spring-boot:run
```

If Maven is installed globally:

```bash
mvn spring-boot:run
```

The application is expected to listen at:

```text
http://localhost:8081
```

If the repository uses Gradle rather than Maven, replace these commands with the Gradle Wrapper commands.

## Build

For a Maven project:

```bash
./mvnw clean package
```

On Windows PowerShell:

```powershell
.\mvnw.cmd clean package
```

The executable JAR is normally generated in the `target/` directory. Its filename depends on the build configuration.

## Docker

The backend has been built and run in a Docker container during the deployment work. A typical workflow is:

```bash
docker build -t realtime-chat-backend:1.0 .

docker run --name realtime-chat-backend \
  -p 8081:8081 \
  -e PORT=8081 \
  -e SPRING_DATASOURCE_URL="jdbc:mysql://HOST:3306/real_time_chat_app" \
  -e SPRING_DATASOURCE_USERNAME="chat_app_user" \
  -e SPRING_DATASOURCE_PASSWORD="REPLACE_WITH_SECRET" \
  -e APP_FRONTEND_URL="http://localhost:5173" \
  realtime-chat-backend:1.0
```

Replace `HOST` and the credentials with your database details. Do not place production credentials in shell history, source control, or public documentation.

Useful container commands:

```bash
docker ps
docker logs -f realtime-chat-backend
docker stop realtime-chat-backend
docker rm realtime-chat-backend
```

## AWS Deployment

The deployment approach used for this project is:

```text
Developer / GitHub
       |
       v
Docker Image
       |
       v
Amazon ECR
       |
       v
Amazon ECS Fargate
       |
       v
Spring Boot Backend
       |
       v
Amazon RDS for MySQL
```

AWS resources and configuration details shared during setup:

| Resource | Purpose |
|---|---|
| Region `ap-south-1` | AWS deployment region (Mumbai) |
| ECR repository `realtime-chat-backend` | Stores the backend Docker image |
| ECS cluster `realtime-chat-cluster` | ECS cluster for the workload |
| ECS Fargate task definition | Runs the container without managing EC2 hosts |
| Amazon RDS for MySQL | Managed relational database |
| Security groups | Control network access between the backend and database |

Before deploying, verify that:

1. The ECS task receives the correct datasource URL, username, and password securely.
2. The ECS task security group can reach the RDS security group on MySQL port `3306`.
3. RDS allows inbound MySQL traffic only from the backend security group, not from the entire internet.
4. The container listens on port `8081` and the ECS container-port configuration matches it.
5. The frontend's production origin is permitted by the backend CORS and WebSocket origin configuration.
6. The frontend uses the deployed backend's HTTPS/WSS-compatible endpoints in production.

This section documents the deployment approach and resources shared during setup; it does not imply that a public production service is currently running.

## Frontend Integration

Local development values shared for this project:

| Purpose | Local URL |
|---|---|
| Backend HTTP base | `http://localhost:8081` |
| Room API base | `http://localhost:8081/api/v1/rooms` |
| SockJS endpoint | `http://localhost:8081/chat` |

For production, replace the local host with the actual backend domain or load balancer address. Use secure WebSocket transport through the production HTTPS endpoint as supported by your deployment.

## Troubleshooting

| Issue | What to check |
|---|---|
| Backend fails to start | Java 21, port availability, environment variables, and application logs |
| MySQL connection fails | JDBC URL, credentials, database name, RDS status, and security-group rules |
| Room API returns an error | API base path, request parameter, controller logs, and database connectivity |
| WebSocket does not connect | SockJS endpoint, allowed frontend origin, proxy/load-balancer support, and browser console |
| Messages are not delivered | STOMP connection, application destination, `@MessageMapping`, broker prefix, room topic, and message payload fields |
| Works locally but not in AWS | ECS task logs, environment variables, container port, health checks, and VPC/security-group connectivity |

## Security Notes

- Keep database credentials and other secrets out of GitHub.
- Use a dedicated database account with least-privilege permissions.
- Restrict RDS access to the backend security group.
- Allow only trusted frontend origins in CORS and WebSocket configuration.
- Use HTTPS/WSS in production.
- Do not expose the database port publicly unless there is a deliberate and secured operational requirement.

## Future Enhancements

- User registration and authentication.
- Private one-to-one conversations.
- Group membership and room access control.
- Message pagination and search.
- Message delivery and read receipts.
- Typing indicators and online presence.
- File and image sharing.
- Automated tests and API documentation with OpenAPI/Swagger.
- Centralized logs, monitoring, and health checks.

## Author

**Brijesh Shaw**  
Java Developer | Spring Boot | REST APIs | MySQL

- GitHub: [Brijesh8000](https://github.com/Brijesh8000)
- LeetCode: [Brijesh8000](https://leetcode.com/u/Brijesh8000/)

## License

No license has been specified yet. Add a `LICENSE` file and update this section if you intend to distribute the project under an open-source license.
