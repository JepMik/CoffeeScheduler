# Hexagonal Architecture Guide - CoffeeScheduler Backend

## 🏗️ Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                     EXTERNAL WORLD                           │
│  (HTTP Clients, Databases, Message Queues, etc.)           │
└───────────────────┬─────────────────┬───────────────────────┘
                    │                 │
            ┌───────▼───────┐ ┌───────▼───────┐
            │ INPUT ADAPTER │ │ OUTPUT ADAPTER│
            │  (REST API)   │ │  (JPA/H2 DB)  │
            └───────┬───────┘ └───────▲───────┘
                    │                 │
            ┌───────▼───────┐ ┌───────┴───────┐
            │  INPUT PORT   │ │  OUTPUT PORT  │
            │ (UserService) │ │(UserRepository)│
            └───────┬───────┘ └───────▲───────┘
                    │                 │
            ┌───────▼─────────────────┴───────┐
            │      APPLICATION CORE            │
            │  (Business Logic & Domain)       │
            │   - Use Cases                    │
            │   - Domain Models                │
            │   - Business Rules               │
            └──────────────────────────────────┘
```

## 📦 Package Structure

```
com.coffeescheduler.backend/
├── domain/                         # ❤️  CORE - Pure Business Logic
│   ├── model/                      # Domain entities (framework-free)
│   │   └── User.kt                # Business object representation
│   └── port/
│       └── output/                 # What domain NEEDS
│           └── UserRepository.kt  # Interface for data persistence
│
├── application/                    # 🎯 USE CASES - Business Operations
│   ├── port/
│   │   └── input/                  # What domain CAN DO
│   │       └── UserService.kt     # Interface defining use cases
│   └── service/
│       └── UserServiceImpl.kt     # Use case implementation
│
└── adapter/                        # 🔌 ADAPTERS - External Connections
    ├── input/                      # Driving adapters (trigger use cases)
    │   └── rest/
    │       └── UserController.kt  # REST API adapter
    └── output/                     # Driven adapters (fulfill domain needs)
        └── persistence/
            ├── UserEntity.kt      # JPA entity (DB representation)
            ├── UserJpaRepository.kt
            └── UserRepositoryAdapter.kt  # Maps domain ↔ JPA
```

## 🎭 The Layers Explained

### 1️⃣ Domain Layer (Core)

**Location:** `domain/model/`

**Purpose:** Pure business concepts with ZERO framework dependencies

**Example:** `User.kt`

```kotlin
data class User(
    val id: Long? = null,
    val name: String,
    val img: String,
    val likes: Set<String> = emptySet()
)
```

**Characteristics:**

- ✅ No `@Entity`, `@Table`, `@Column` - pure Kotlin
- ✅ No Spring annotations
- ✅ Can be tested without any framework
- ✅ Represents **business reality**, not database structure

### 2️⃣ Ports (Interfaces)

**Purpose:** Define boundaries between core and external world

#### Input Ports (Primary/Driving)

**Location:** `application/port/input/`

**What:** Defines what the application CAN DO (use cases)

**Example:** `UserService.kt`

```kotlin
interface UserService {
    fun getAllUsers(): List<User>
    fun createUser(user: User): User
    // ... business operations
}
```

**Who implements:** Application layer (`UserServiceImpl`)  
**Who calls:** Input adapters (REST Controller, CLI, GraphQL)

#### Output Ports (Secondary/Driven)

**Location:** `domain/port/output/`

**What:** Defines what the application NEEDS from external systems

**Example:** `UserRepository.kt`

```kotlin
interface UserRepository {
    fun findAll(): List<User>
    fun save(user: User): User
    // ... data operations
}
```

**Who implements:** Output adapters (`UserRepositoryAdapter`)  
**Who calls:** Application layer (`UserServiceImpl`)

### 3️⃣ Application Layer (Use Cases)

**Location:** `application/service/`

**Purpose:** Orchestrate business operations

**Example:** `UserServiceImpl.kt`

```kotlin
@Service
class UserServiceImpl(
    private val userRepository: UserRepository  // Depends on OUTPUT port
) : UserService {  // Implements INPUT port

    override fun createUser(user: User): User {
        // Business logic here
        // Could add: validation, authorization, events, etc.
        return userRepository.save(user)
    }
}
```

**Responsibilities:**

- ✅ Implement use cases
- ✅ Coordinate multiple domain objects
- ✅ Transaction boundaries
- ✅ Business rule enforcement
- ❌ NO HTTP concerns
- ❌ NO database queries

### 4️⃣ Adapters

#### Input Adapters (Driving)

**Location:** `adapter/input/rest/`

**Purpose:** Convert external requests → domain calls

**Example:** `UserController.kt`

```kotlin
@RestController
class UserController(
    private val userService: UserService  // Depends on INPUT port
) {
    @PostMapping
    fun createUser(@RequestBody user: User): ResponseEntity<User> {
        val created = userService.createUser(user)
        return ResponseEntity.status(HttpStatus.CREATED).body(created)
    }
}
```

**Translates:**

- HTTP request → Domain method call
- Domain result → HTTP response (status codes, JSON)

#### Output Adapters (Driven)

**Location:** `adapter/output/persistence/`

**Purpose:** Implement domain needs (data persistence)

**Example:** `UserRepositoryAdapter.kt`

```kotlin
@Component
class UserRepositoryAdapter(
    private val jpaRepository: UserJpaRepository
) : UserRepository {  // Implements OUTPUT port

    override fun save(user: User): User {
        val entity = user.toEntity()  // Domain → JPA
        val saved = jpaRepository.save(entity)
        return saved.toDomainModel()  // JPA → Domain
    }
}
```

**Translates:**

- Domain model (`User`) ↔ Database entity (`UserEntity`)

## 🔄 Request Flow Example

**POST /api/users with JSON body**

```
1. HTTP Request arrives
   ↓
2. UserController (Input Adapter)
   - Deserializes JSON → User domain object
   - Calls userService.createUser(user)
   ↓
3. UserServiceImpl (Application Core)
   - Executes business logic
   - Calls userRepository.save(user)  // OUTPUT port
   ↓
4. UserRepositoryAdapter (Output Adapter)
   - Converts User → UserEntity (JPA)
   - Calls jpaRepository.save(entity)
   ↓
5. Spring Data JPA
   - Executes SQL INSERT
   - Returns saved entity
   ↓
6. UserRepositoryAdapter
   - Converts UserEntity → User domain model
   - Returns to UserServiceImpl
   ↓
7. UserServiceImpl
   - Returns to UserController
   ↓
8. UserController
   - Wraps in ResponseEntity with 201 status
   - Spring serializes to JSON
   ↓
9. HTTP Response sent to client
```

## 🎯 Key Benefits

### 1. Dependency Inversion

```
❌ Traditional:
Controller → Service → JpaRepository
(Everything depends on frameworks)

✅ Hexagonal:
Controller → [UserService Port] ← UserServiceImpl → [UserRepository Port] ← Adapter
(Core depends on abstractions, adapters depend on core)
```

### 2. Testability

```kotlin
// Test core without any framework
val mockRepo = MockUserRepository()
val service = UserServiceImpl(mockRepo)
val user = service.createUser(User(name = "Test"))
assertEquals("Test", user.name)
```

### 3. Flexibility

- Swap H2 → PostgreSQL: Only change `UserRepositoryAdapter`
- Add GraphQL API: Create new input adapter, reuse `UserService`
- Replace JPA with MongoDB: Core unchanged, new output adapter

### 4. Clear Boundaries

- **REST concerns** stay in `UserController`
- **Business logic** stays in `UserServiceImpl`
- **Database details** stay in `UserRepositoryAdapter`

## 📝 Rules to Follow

1. **Domain models** NEVER import Spring/JPA
2. **Ports** are interfaces, define contracts
3. **Application layer** depends ONLY on ports and domain
4. **Adapters** depend on ports, implement them
5. **Dependencies** point INWARD (toward domain)

## 🚀 What We Built

✅ **Domain:** `User` model (pure Kotlin)  
✅ **Output Port:** `UserRepository` interface  
✅ **Input Port:** `UserService` interface  
✅ **Application:** `UserServiceImpl` (orchestration)  
✅ **Output Adapter:** `UserRepositoryAdapter` (JPA/H2)  
✅ **Input Adapter:** `UserController` (REST API)

**Result:** A flexible, testable, maintainable microservice! 🎉
