# Authentication Guide - CoffeeScheduler Backend

## 🔐 Authentication Architecture Overview

This authentication system follows **Hexagonal Architecture** principles with JWT-based stateless authentication.

```
┌─────────────────────────────────────────────────────────────────┐
│                       CLIENT (Frontend)                          │
│                  Stores JWT in memory/localStorage               │
└───────────────────────────┬─────────────────────────────────────┘
                            │ HTTP + JWT Header
                ┌───────────▼───────────┐
                │   AuthController      │ (Input Adapter - REST)
                │   /api/auth/*         │
                └───────────┬───────────┘
                            │
                ┌───────────▼─────────────────────────┐
                │   AuthenticationService             │ (Application Layer)
                │   - register(user)                  │
                │   - authenticate(email, password)   │
                └───┬─────────────────────────┬───────┘
                    │                         │
        ┌───────────▼───────────┐   ┌────────▼──────────┐
        │   UserRepository      │   │   JwtService      │
        │   - findByEmail()     │   │   - generateToken()│
        │   - save()            │   │   - validateToken()│
        └───────────────────────┘   └───────────────────┘
                    │
        ┌───────────▼───────────┐
        │  JwtAuthenticationFilter │ (Security Filter)
        │  Validates JWT on every  │
        │  incoming request        │
        └──────────────────────────┘
```

## 📁 File Structure

```
backend/
├── domain/
│   └── model/
│       └── User.kt                          # Domain model with email & passwordHash
│
├── application/
│   └── service/
│       └── AuthenticationService.kt         # Authentication business logic
│
├── adapter/
│   ├── input/
│   │   └── rest/
│   │       ├── AuthController.kt            # REST endpoints for auth
│   │       ├── AuthenticationRequest.kt     # Login DTO
│   │       └── AuthenticationResponse.kt    # Response with JWT token
│   │
│   └── output/
│       ├── security/
│       │   ├── JwtService.kt                # JWT token generation/validation
│       │   ├── JwtAuthenticationFilter.kt   # Validates JWT per request
│       │   └── SecurityConfig.kt            # Spring Security configuration
│       │
│       └── persistence/
│           ├── UserEntity.kt                # JPA entity with email field
│           ├── UserJpaRepository.kt         # Added findByEmail()
│           └── UserRepositoryAdapter.kt     # Implements findByEmail()
│
└── resources/
    └── application.properties               # JWT secret & expiration config
```

## 🔄 Authentication Flow

### 1️⃣ **User Registration Flow**

```
POST /api/auth/register
{
  "name": "John Doe",
  "email": "john@example.com",
  "passwordHash": "plainPassword123",  // Will be hashed
  "img": "avatar.jpg",
  "likes": ["COFFEE", "TEA"]
}

Flow:
1. AuthController receives request
   ↓
2. AuthenticationService.register(user)
   - Validates password exists
   - Encodes password with BCrypt
   ↓
3. UserRepository.save(userWithEncodedPassword)
   - Stores in database with hashed password
   ↓
4. Returns User object (without password in response)
```

### 2️⃣ **Login Flow**

```
POST /api/auth/login
{
  "email": "john@example.com",
  "password": "plainPassword123"
}

Flow:
1. AuthController receives credentials
   ↓
2. AuthenticationService.authenticate(email, password)
   - Finds user by email
   - Validates password against hash (BCrypt)
   - Generates JWT token
   ↓
3. Returns AuthenticationResponse
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": 1,
  "email": "john@example.com",
  "name": "John Doe"
}

4. Client stores JWT token
```

### 3️⃣ **Authenticated Request Flow**

```
GET /api/users
Headers: { Authorization: "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." }

Flow:
1. Request arrives with JWT in Authorization header
   ↓
2. JwtAuthenticationFilter intercepts request
   - Extracts JWT from header
   - Validates token signature
   - Checks expiration
   - Extracts username/email
   ↓
3. Sets SecurityContext with authentication
   ↓
4. Request proceeds to UserController
   ↓
5. Returns requested data
```

### 4️⃣ **Logout Flow**

```
POST /api/auth/logout

Flow:
1. Client removes JWT token from storage
2. Server returns 204 No Content
   (JWT is stateless - no server-side session to destroy)
```

## 🔧 Key Components Explained

### **AuthenticationService.kt**

```kotlin
@Service
class AuthenticationService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService
)
```

**Responsibilities:**

- ✅ Register new users (encode password)
- ✅ Authenticate users (validate credentials)
- ✅ Generate JWT tokens
- ❌ NO HTTP concerns
- ❌ NO database queries directly

**Key Methods:**

- `register(user: User): User` - Creates user with hashed password
- `authenticate(email: String, password: String): AuthenticationResponse` - Validates credentials and returns JWT

### **JwtService.kt**

```kotlin
@Service
class JwtService {
    @Value("\${jwt.secret}")
    private lateinit var secret: String

    @Value("\${jwt.expiration}")
    private var expiration: Long = 86400000 // 24 hours
}
```

**Responsibilities:**

- ✅ Generate JWT tokens with email as subject
- ✅ Validate token signatures
- ✅ Check token expiration
- ✅ Extract claims from tokens

**Key Methods:**

- `generateToken(email: String): String`
- `validateToken(token: String, userDetails: UserDetails): Boolean`
- `extractUsername(token: String): String`

### **JwtAuthenticationFilter.kt**

Extends `OncePerRequestFilter` to validate JWT on every request.

**Flow:**

1. Extract JWT from `Authorization: Bearer <token>` header
2. Validate token and extract email
3. Load user details
4. Set authentication in `SecurityContextHolder`
5. Continue filter chain

### **SecurityConfig.kt**

Configures Spring Security:

```kotlin
@Bean
fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
    return http
        .authorizeHttpRequests { auth ->
            auth
                .requestMatchers("/api/auth/**").permitAll()  // Public endpoints
                .anyRequest().authenticated()                  // Everything else requires auth
        }
        .csrf { it.disable() }  // Disabled for stateless JWT
        .build()
}
```

**Key Beans:**

- `securityFilterChain` - Defines URL authorization rules
- `passwordEncoder()` - BCrypt password encoder
- `authenticationManager` - Configures authentication provider
- `userDetailsService()` - In-memory user for testing

## 🔑 JWT Token Structure

**Header:**

```json
{
  "alg": "HS256",
  "typ": "JWT"
}
```

**Payload (Claims):**

```json
{
  "sub": "john@example.com", // Subject (user email)
  "iat": 1705420800, // Issued at (timestamp)
  "exp": 1705507200 // Expiration (timestamp)
}
```

**Signature:**

```
HMACSHA256(
  base64UrlEncode(header) + "." +
  base64UrlEncode(payload),
  secret
)
```

## 🛡️ Security Features

### ✅ **Password Security**

- Passwords hashed with **BCrypt** (adaptive hashing)
- Never stored in plain text
- Salt automatically included in hash

### ✅ **JWT Security**

- Signed with **HS256** algorithm
- Secret key stored in configuration (256-bit)
- Token expiration (24 hours default)
- Signature validation prevents tampering

### ✅ **CSRF Protection**

- Disabled for stateless JWT authentication
- Not needed as JWT stored in header, not cookie

### ✅ **CORS Configuration**

- Configured in controllers for frontend access
- Only specific origins allowed

## 🧪 Testing

### **Test Files:**

- `UserServiceImplTest.kt` - Tests password encoding in user creation
- `AuthenticationServiceTests.kt` - Tests authentication logic

### **Test Coverage:**

- ✅ Password encoding before save
- ✅ User creation with encoded password
- ✅ Different passwords encoded differently
- ✅ Empty password handling

### **Running Tests:**

```bash
./gradlew test
```

## 📝 Configuration

### **application.properties**

```properties
# JWT Configuration
jwt.secret=5367566B59703373367639792F423F4528482B4D6251655468576D5A71347437
jwt.expiration=86400000  # 24 hours in milliseconds

# Database (H2 in-memory)
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.hibernate.ddl-auto=create-drop
```

**⚠️ Important for Production:**

- Move `jwt.secret` to environment variable
- Use PostgreSQL instead of H2
- Enable HTTPS
- Configure refresh tokens
- Set shorter token expiration
- Add rate limiting

## 🚀 API Endpoints

### **Register New User**

```http
POST /api/auth/register
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@example.com",
  "passwordHash": "mySecurePassword",
  "img": "avatar.jpg",
  "likes": ["COFFEE"]
}

Response: 201 Created
{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com",
  "img": "avatar.jpg",
  "likes": ["COFFEE"]
}
```

### **Login**

```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "john@example.com",
  "password": "mySecurePassword"
}

Response: 200 OK
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": 1,
  "email": "john@example.com",
  "name": "John Doe"
}
```

### **Logout**

```http
POST /api/auth/logout

Response: 204 No Content
```

### **Access Protected Endpoint**

```http
GET /api/users
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...

Response: 200 OK
[...]
```

## 🏗️ Hexagonal Architecture Benefits

### **1. Testability**

```kotlin
// Mock the ports, test the core
val userRepository: UserRepository = mockk()
val passwordEncoder: PasswordEncoder = mockk()
val authService = AuthenticationService(userRepository, passwordEncoder, jwtService)
```

### **2. Flexibility**

- Swap JWT for OAuth2 without touching business logic
- Change from H2 to PostgreSQL without touching core
- Replace REST with GraphQL without touching services

### **3. Clear Boundaries**

- **Domain Layer** - Pure business models (User)
- **Application Layer** - Use cases (AuthenticationService)
- **Input Adapters** - REST endpoints (AuthController)
- **Output Adapters** - Security, persistence (JwtService, UserRepository)

### **4. Dependencies Point Inward**

```
Controllers → Services → Repositories
   (Adapters) → (Ports) → (Domain)
```

## 🔄 Common Use Cases

### **Frontend Integration**

```typescript
// Login
const response = await fetch("http://localhost:8080/api/auth/login", {
  method: "POST",
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify({ email, password }),
});

const { token } = await response.json();
localStorage.setItem("jwt", token);

// Authenticated request
const users = await fetch("http://localhost:8080/api/users", {
  headers: {
    Authorization: `Bearer ${localStorage.getItem("jwt")}`,
  },
});
```

### **Token Refresh Strategy**

Current implementation uses single long-lived tokens. For production:

1. **Short-lived access tokens** (15 minutes)
2. **Long-lived refresh tokens** (7 days)
3. **Refresh endpoint** to get new access token
4. **Token rotation** for security

## 🐛 Troubleshooting

### **401 Unauthorized**

- Check JWT token is included in `Authorization` header
- Verify token hasn't expired
- Ensure token format is `Bearer <token>`

### **403 Forbidden**

- User authenticated but lacks required role/permission
- Check SecurityConfig rules

### **Invalid Credentials**

- Verify email exists in database
- Check password is correct
- Ensure password was hashed during registration

## 📚 Next Steps

### **Enhancements:**

- [ ] Add refresh token mechanism
- [ ] Implement role-based authorization (ADMIN, USER)
- [ ] Add email verification
- [ ] Implement "forgot password" flow
- [ ] Add rate limiting for login attempts
- [ ] Implement account lockout after failed attempts
- [ ] Add audit logging for authentication events
- [ ] Support for multiple authentication providers (OAuth2, SAML)

---

**Built with:** Spring Boot 4.0.1, Spring Security, JWT (jjwt 0.12.3), Kotlin 2.2.21
