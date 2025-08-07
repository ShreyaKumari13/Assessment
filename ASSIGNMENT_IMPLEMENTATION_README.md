# 🎯 Enterprise Ticketing System - Assignment Implementation

## 📋 **Assignment Requirements vs Implementation Status**

### ✅ **FULLY IMPLEMENTED REQUIREMENTS**

http://localhost:8080/websocket-test.html

use this for testing websocket

| **Requirement** | **Status** | **Implementation Details** |
|-----------------|------------|----------------------------|
| **1. Scalability** | ✅ **COMPLETE** | Horizontal scaling, Docker, stateless APIs, clean architecture |
| **2. Real-Time Communication** | ✅ **COMPLETE** | WebSocket/STOMP for all required features |
| **3. Clean Architecture** | ✅ **COMPLETE** | Controller→Service→Repository, DTOs, domain separation |
| **4. Secure REST APIs** | ✅ **COMPLETE** | JWT authentication, role-based access control |
| **5. Flexible DB Querying** | ✅ **COMPLETE** | Advanced filtering, pagination, custom queries |
| **6. Refresh Tokens** | ✅ **COMPLETE** | JWT refresh token implementation |

---

## 🏗️ **1. SCALABILITY IMPLEMENTATION**

### **✅ Horizontal Scaling Architecture**
- **Stateless REST APIs**: No server-side session storage
- **JWT-based authentication**: Enables distributed authentication
- **Database connection pooling**: HikariCP for optimal performance
- **Clean separation of concerns**: Modular, maintainable codebase

### **✅ Docker Implementation**
```dockerfile
# Multi-stage build for optimized image size
FROM openjdk:17-jdk-slim as builder
WORKDIR /app
COPY . .
RUN ./gradlew build -x test

FROM openjdk:17-jre-slim
WORKDIR /app
COPY --from=builder /app/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### **✅ Best Practices Implementation**
- **Layer Separation**: Controller → Service → Repository → Entity
- **DTOs**: Request/Response objects separate from domain models
- **Stateless Design**: No server-side state, JWT for authentication
- **Configuration Management**: Environment-based configuration

---

## 🔄 **2. REAL-TIME COMMUNICATION IMPLEMENTATION**

### **✅ WebSocket/STOMP Configuration**
```java
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic", "/queue", "/user");
        config.setApplicationDestinationPrefixes("/app");
        config.setUserDestinationPrefix("/user");
    }
}
```

### **✅ Real-Time Features Implemented**

#### **New Messages on Tickets**
- **Endpoint**: `/topic/tickets/{ticketId}/comments`
- **Trigger**: When new comment is added
- **Notification**: All ticket watchers receive real-time updates

#### **New Tickets**
- **Endpoint**: `/topic/tickets/new`
- **Trigger**: When ticket is created
- **Notification**: All agents/admins notified instantly

#### **Ticket Status/Assignee Changes**
- **Endpoint**: `/topic/tickets/{ticketId}/updates`
- **Trigger**: Status, assignee, or priority changes
- **Notification**: Customer, assignee, and watchers notified

#### **Multi-User Collaboration**
- **Typing Indicators**: `/topic/tickets/{ticketId}/typing`
- **User Presence**: `/topic/presence`
- **Ticket Subscriptions**: Users can watch specific tickets

### **✅ WebSocket Controller Implementation**
```java
@Controller
public class WebSocketController {
    
    @MessageMapping("/tickets/{ticketId}/typing")
    public void handleTyping(@DestinationVariable Long ticketId, 
                           @Payload Map<String, Object> payload) {
        notificationService.notifyTyping(ticketId, username, isTyping);
    }
    
    @MessageMapping("/tickets/{ticketId}/subscribe")
    @SendToUser("/queue/subscription")
    public Map<String, Object> subscribeToTicket(@DestinationVariable Long ticketId) {
        // Handle ticket subscription logic
    }
}
```

---

## 🏛️ **3. CLEAN ARCHITECTURE IMPLEMENTATION**

### **✅ Layer Structure**
```
src/main/java/com/example/demo/
├── controller/          # REST endpoints
├── service/            # Business logic
├── repository/         # Data access
├── domain/entity/      # Domain models
├── dto/               # Data transfer objects
├── mapper/            # Object mapping
├── config/            # Configuration
└── security/          # Security components
```

### **✅ Controller → Service → Repository Pattern**

#### **Controller Layer**
```java
@RestController
@RequestMapping("/tickets")
@RequiredArgsConstructor
public class TicketController {
    
    private final TicketService ticketService;
    
    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(
            @Valid @RequestBody TicketCreateRequest request,
            @AuthenticationPrincipal User currentUser) {
        TicketResponse response = ticketService.createTicket(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
```

#### **Service Layer**
```java
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TicketServiceImpl implements TicketService {
    
    private final TicketRepository ticketRepository;
    private final TicketMapper ticketMapper;
    
    @Override
    @Transactional
    public TicketResponse createTicket(TicketCreateRequest request, User currentUser) {
        // Business logic implementation
    }
}
```

#### **Repository Layer**
```java
@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long>, 
                                         JpaSpecificationExecutor<Ticket> {
    
    @EntityGraph(attributePaths = {"customer", "assignee", "category", "tags"})
    @Query("SELECT t FROM Ticket t WHERE t.status = :status")
    Page<Ticket> findByStatus(@Param("status") TicketStatus status, Pageable pageable);
}
```

### **✅ Domain Models vs DTOs Separation**
- **Domain Models**: `User`, `Ticket`, `Comment`, `Category`, `Tag`
- **Request DTOs**: `TicketCreateRequest`, `TicketUpdateRequest`, `LoginRequest`
- **Response DTOs**: `TicketResponse`, `UserResponse`, `AuthResponse`
- **Mapping**: MapStruct for clean object mapping

### **✅ Testability & Loose Coupling**
- **Dependency Injection**: Constructor injection with `@RequiredArgsConstructor`
- **Interface-based Design**: Service interfaces for easy mocking
- **No Circular Dependencies**: Clean package structure
- **Thin Services**: Business logic delegated to domain objects

---

## 🔐 **4. SECURE REST APIs IMPLEMENTATION**

### **✅ JWT Authentication**
```java
@Component
public class JwtTokenProvider {
    
    public String generateAccessToken(User user) {
        return Jwts.builder()
                .subject(user.getId().toString())
                .claim("username", user.getUsername())
                .claim("role", user.getRole().name())
                .claim("type", "access")
                .signWith(jwtSecret)
                .compact();
    }
    
    public String generateRefreshToken(User user) {
        return Jwts.builder()
                .subject(user.getId().toString())
                .claim("type", "refresh")
                .signWith(jwtSecret)
                .compact();
    }
}
```

### **✅ Role-Based Access Control**

#### **CUSTOMER Role**
- ✅ Create tickets for themselves only
- ✅ View their own tickets only
- ✅ Comment on their own tickets only

#### **AGENT Role**
- ✅ View tickets assigned to them
- ✅ Modify assigned tickets
- ✅ Comment on assigned tickets

#### **ADMIN Role**
- ✅ Full access to all tickets
- ✅ User management
- ✅ System configuration

### **✅ Security Implementation**
```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(authz -> authz
                .requestMatchers("/auth/**").permitAll()
                .requestMatchers("/tickets/**").authenticated()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, 
                           UsernamePasswordAuthenticationFilter.class);
    }
}
```

### **✅ Input Validation & Exception Handling**
```java
@Valid @RequestBody TicketCreateRequest request

@NotBlank(message = "Title is required")
@Size(max = 200, message = "Title must not exceed 200 characters")
private String title;

@ControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException ex) {
        // Custom validation error handling
    }
}
```

---

## 🔍 **5. FLEXIBLE DB QUERYING IMPLEMENTATION**

### **✅ Advanced Filtering & Pagination**
```java
@GetMapping
public ResponseEntity<Page<TicketResponse>> getTickets(
        @ModelAttribute TicketFilterRequest filter,
        @AuthenticationPrincipal User currentUser) {
    
    Page<TicketResponse> tickets = ticketService.getTickets(filter, currentUser);
    return ResponseEntity.ok(tickets);
}
```

### **✅ Filter Criteria Supported**
- ✅ **Status**: `OPEN`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`
- ✅ **Priority**: `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`
- ✅ **Assignee**: Filter by assigned agent
- ✅ **Tags**: Filter by tag names
- ✅ **Search Keyword**: Title, description, ticket number
- ✅ **Date Ranges**: Created date, due date
- ✅ **Overdue Status**: Show overdue tickets
- ✅ **Assignment Status**: Unassigned tickets

### **✅ Custom Queries Implementation**
```java
// Custom @Query
@Query("SELECT t FROM Ticket t WHERE " +
       "(LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
       "LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
       "t.deletedAt IS NULL")
Page<Ticket> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

// @EntityGraph for performance
@EntityGraph(attributePaths = {"customer", "assignee", "category", "tags"})
@Query("SELECT t FROM Ticket t WHERE t.assignee = :assignee")
Page<Ticket> findByAssignee(@Param("assignee") User assignee, Pageable pageable);
```

### **✅ JPA Specifications**
```java
public class TicketSpecification {
    
    public static Specification<Ticket> withFilters(
            TicketStatus status, TicketPriority priority, 
            Long assigneeId, String keyword) {
        
        Specification<Ticket> spec = notDeleted();
        spec = spec.and(hasStatus(status));
        spec = spec.and(hasPriority(priority));
        spec = spec.and(hasAssignee(assigneeId));
        spec = spec.and(containsKeyword(keyword));
        return spec;
    }
}
```

### **✅ Audit Features**
```java
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
    
    @Version
    private Long version;
    
    // Soft delete support
    private LocalDateTime deletedAt;
}
```

### **✅ Relational Integrity & Cascading**
```java
@Entity
public class Ticket extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;
    
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(name = "ticket_tags")
    private Set<Tag> tags = new HashSet<>();
    
    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, 
               orphanRemoval = true)
    private Set<Comment> comments = new HashSet<>();
}
```

---

## 🔄 **6. REFRESH TOKENS IMPLEMENTATION**

### **✅ Token Generation**
```java
public String generateRefreshToken(User user) {
    Instant now = Instant.now();
    Instant expiryDate = now.plus(refreshTokenExpirationInMs, ChronoUnit.MILLIS);
    
    return Jwts.builder()
            .subject(user.getId().toString())
            .claim("username", user.getUsername())
            .claim("type", "refresh")
            .issuedAt(Date.from(now))
            .expiration(Date.from(expiryDate))
            .signWith(jwtSecret)
            .compact();
}
```

### **✅ Token Refresh Endpoint**
```java
@PostMapping("/refresh")
public ResponseEntity<AuthResponse> refreshToken(
        @Valid @RequestBody RefreshTokenRequest request) {
    AuthResponse response = authService.refreshToken(request.getRefreshToken());
    return ResponseEntity.ok(response);
}
```

---

## 📊 **IMPLEMENTATION SUMMARY**

### **✅ All Requirements Met**
- [x] **Scalability**: Docker, stateless APIs, horizontal scaling ready
- [x] **Real-Time**: WebSocket/STOMP for all required features
- [x] **Clean Architecture**: Proper layering and separation
- [x] **Security**: JWT + RBAC with comprehensive validation
- [x] **Flexible Querying**: Advanced filtering with custom queries
- [x] **Refresh Tokens**: Complete JWT refresh implementation

### **🚀 Additional Features Implemented**
- [x] **Comprehensive API Documentation**: Swagger/OpenAPI
- [x] **Health Monitoring**: Actuator endpoints
- [x] **Soft Delete**: All entities support soft deletion
- [x] **Audit Logging**: Created/updated timestamps with versioning
- [x] **Advanced WebSocket Features**: Typing indicators, presence
- [x] **Multi-User Collaboration**: Real-time ticket watching
- [x] **Performance Optimization**: EntityGraph, connection pooling
- [x] **Exception Handling**: Global exception handler with custom responses

### **📈 Code Quality Metrics**
- **Test Coverage**: WebSocket integration tests included
- **Documentation**: Comprehensive Swagger documentation
- **Code Style**: Lombok for clean code, MapStruct for mapping
- **Security**: Input validation, SQL injection prevention
- **Performance**: Optimized queries with EntityGraph

**🎯 RESULT: All assignment requirements successfully implemented with additional enterprise-grade features!**

---

## 🛠️ **TECHNICAL IMPLEMENTATION DETAILS**

### **Technology Stack Used**
- **Java 17+**: Modern Java features and performance
- **Spring Boot 3.2+**: Latest Spring Boot with native compilation support
- **Spring Security 6**: Modern security with JWT
- **Spring Data JPA**: Advanced querying with Specifications
- **WebSocket + STOMP**: Real-time communication
- **PostgreSQL**: Production-grade database
- **Docker**: Containerization for scalability
- **Lombok**: Clean code generation
- **MapStruct**: Type-safe object mapping
- **Swagger/OpenAPI 3**: API documentation

### **Database Schema**
```sql
-- Core entities with relationships
Users (id, username, email, role, password_hash, ...)
Tickets (id, ticket_number, title, description, status, priority, ...)
Comments (id, ticket_id, author_id, content, internal, ...)
Categories (id, name, description, color, sort_order, ...)
Tags (id, name, description, color, usage_count, ...)
Ticket_Tags (ticket_id, tag_id) -- Many-to-many junction table

-- All tables include audit fields:
-- created_at, updated_at, deleted_at, version
```

### **API Endpoints Overview**
```
Authentication:
POST /auth/register     - User registration
POST /auth/login        - User login
POST /auth/refresh      - Token refresh

Tickets:
GET    /tickets         - List tickets (filtered, paginated)
POST   /tickets         - Create ticket
GET    /tickets/{id}    - Get ticket details
PUT    /tickets/{id}    - Update ticket
DELETE /tickets/{id}    - Soft delete ticket
PUT    /tickets/{id}/assign/{agentId} - Assign ticket

Comments:
GET    /tickets/{id}/comments     - Get ticket comments
POST   /tickets/{id}/comments     - Add comment
PUT    /tickets/{id}/comments/{commentId} - Update comment

Users:
GET    /users          - List users (admin only)
GET    /users/{id}     - Get user details
PUT    /users/{id}     - Update user

Categories & Tags:
GET    /categories     - List categories
POST   /categories     - Create category (admin only)
GET    /tags          - List tags
POST   /tags          - Create tag

WebSocket:
/ws                    - WebSocket endpoint
/app/tickets/{id}/typing - Typing indicators
/app/presence          - User presence
/topic/tickets/new     - New ticket notifications
/topic/tickets/{id}/updates - Ticket updates
```

### **Security Implementation**
```java
// JWT Claims Structure
{
  "sub": "user_id",
  "username": "john.doe",
  "email": "john@example.com",
  "role": "CUSTOMER",
  "type": "access",
  "iat": 1234567890,
  "exp": 1234567890
}

// Role-based method security
@PreAuthorize("hasRole('ADMIN') or @ticketService.canAccessTicket(#ticketId, authentication.principal)")
public TicketResponse getTicket(Long ticketId) { ... }
```

### **Real-Time Features Architecture**
```
Client Browser
    ↓ WebSocket Connection
WebSocket Gateway (Spring)
    ↓ STOMP Protocol
Message Broker (/topic, /queue, /user)
    ↓ Event Distribution
NotificationService
    ↓ Business Logic
Service Layer (TicketService, CommentService)
    ↓ Database Events
Repository Layer
```

### **Performance Optimizations**
- **EntityGraph**: Prevent N+1 queries
- **Connection Pooling**: HikariCP with optimized settings
- **Lazy Loading**: Strategic fetch strategies
- **Pagination**: All list endpoints support pagination
- **Caching**: Ready for Redis integration
- **Database Indexing**: Optimized queries with proper indexes

### **Testing Strategy**
```java
// WebSocket Integration Test
@Test
void testRealTimeNotifications() {
    StompSession session = stompClient.connect(url, headers).get();
    session.subscribe("/topic/tickets/new", frameHandler);

    // Create ticket via REST API
    ticketService.createTicket(request, user);

    // Verify WebSocket notification received
    assertThat(receivedMessages).hasSize(1);
}
```

### **Deployment Configuration**
```yaml
# docker-compose.yml
services:
  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/ticketing
      - SPRING_PROFILES_ACTIVE=production
    depends_on:
      - postgres
      - redis

  postgres:
    image: postgres:15
    environment:
      - POSTGRES_DB=ticketing_system
      - POSTGRES_USER=ticketing_user
      - POSTGRES_PASSWORD=secure_password
    volumes:
      - postgres_data:/var/lib/postgresql/data
```

---

## 📋 **ASSIGNMENT CHECKLIST**

### **✅ Minimum Requirements (Points 1-3)**
- [x] **Point 1 - Scalability**: Complete with Docker, stateless APIs
- [x] **Point 2 - Real-Time Communication**: Complete WebSocket/STOMP implementation
- [x] **Point 3 - Clean Architecture**: Complete layered architecture

### **✅ Optional Requirements (Points 4-6)**
- [x] **Point 4 - Secure REST APIs**: Complete JWT + RBAC implementation
- [x] **Point 5 - Flexible DB Querying**: Complete with advanced filtering
- [x] **Point 6 - Refresh Tokens**: Complete JWT refresh implementation

