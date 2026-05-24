# Demo CRUD — Product Manager

Pełnostackowa aplikacja CRUD do zarządzania produktami. Backend: Spring Boot 4 + Java 21 + H2 + JWT + RabbitMQ. Frontend: Angular 21.

## Stack

| Warstwa | Technologia |
|---|---|
| Backend | Spring Boot 4.0.3, Java 21, Spring Web, Spring Data JPA, Spring Security, Spring AMQP, Bean Validation |
| Baza | H2 (in-memory) |
| Messaging | RabbitMQ 3.x |
| Auth | JWT (jjwt 0.11.5) |
| Frontend | Angular 21, TypeScript 5.9, RxJS, Vite dev-server |
| Build | Maven Wrapper (`mvnw`), npm |

---

## Wymagania wstępne

- **Java 21** (np. Eclipse Temurin / Oracle JDK)
- **Node.js 20+** i **npm 11+**
- **RabbitMQ** uruchomiony lokalnie na porcie `5672` (np. przez Docker — patrz niżej)

### Uruchomienie RabbitMQ przez Docker (opcjonalnie)

```bash
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management
```

Panel zarządzania: <http://localhost:15672> (guest/guest)

---

## Uruchomienie krok po kroku

### 1. Backend (port 8080)

W katalogu głównym projektu:

```powershell
.\mvnw.cmd spring-boot:run
```

Po starcie:
- API: <http://localhost:8080/api>
- H2 console: <http://localhost:8080/h2-console> (JDBC URL: `jdbc:h2:mem:demodb`, user: `sa`, brak hasła)
- Domyślny administrator jest seedowany automatycznie ([DataInitializer.java](src/main/java/pl/edu/pk/demo/config/DataInitializer.java)): **`admin` / `admin12345`**

### 2. Frontend (port 4200)

W osobnym terminalu:

```powershell
cd frontend
npm install     # tylko za pierwszym razem
npm start
```

Otwórz <http://localhost:4200>.

### 3. Testy jednostkowe

```powershell
.\mvnw.cmd test
```

---

## Endpointy API

| Metoda | Endpoint | Auth | Opis |
|---|---|---|---|
| POST | `/api/auth/register` | brak | Rejestracja nowego konta (rola `ROLE_USER`) |
| POST | `/api/auth/login` | brak | Logowanie, zwraca JWT |
| GET | `/api/products` | JWT | Lista produktów |
| GET | `/api/products/{id}` | JWT | Szczegóły produktu |
| POST | `/api/products` | JWT | Dodanie produktu |
| DELETE | `/api/products/{id}` | JWT | Usunięcie produktu |
| GET | `/api/admin/test` | JWT + `ROLE_ADMIN` | Endpoint testowy dla admina |

Token JWT przekazywany w nagłówku: `Authorization: Bearer <token>`.

---

## Architektura

```
backend (Spring Boot)            frontend (Angular)
├── controller/                  ├── components/
│   ├── AuthController           │   ├── login/
│   ├── ProductController        │   └── products/
│   └── HelloController          ├── services/
├── service/                     │   ├── auth.service.ts
│   └── ProductService           │   └── product.service.ts
├── repository/                  ├── interceptors/
│   ├── ProductRepository        │   └── auth.interceptor.ts
│   └── UserRepository           ├── guards/
├── model/                       │   └── auth.guard.ts
│   ├── Product                  └── models/
│   └── User                         └── product.model.ts
├── dto/
│   ├── ProductRequest
│   ├── ProductResponse
│   ├── RegisterRequest
│   ├── LoginRequest
│   └── ErrorResponse
├── exception/
│   ├── GlobalExceptionHandler
│   ├── ResourceNotFoundException
│   └── UsernameAlreadyTakenException
├── security/
│   ├── SecurityConfig
│   ├── JwtUtil
│   └── JwtFilter
├── messaging/
│   ├── RabbitMQConfig
│   ├── ProductMessage
│   ├── ProductMessagePublisher
│   └── ProductMessageListener
└── config/
    ├── CorsConfig
    └── DataInitializer
```

---

## Realizacja wymagań

### Ocena 3.0 

| Wymaganie | Realizacja |
|---|---|
| Działający Spring Boot | [DemoApplication.java](src/main/java/pl/edu/pk/demo/DemoApplication.java) — Spring Boot 4.0.3 + Java 21 |
| Połączenie z bazą danych | H2 in-memory ([application.properties](src/main/resources/application.properties)), Spring Data JPA |
| CRUD dla 1 encji | Encja [Product](src/main/java/pl/edu/pk/demo/model/Product.java) — pełne CRUD (GET list / GET by id / POST / DELETE) w [ProductController](src/main/java/pl/edu/pk/demo/controller/ProductController.java) |
| Demo video | dołączone osobno |

### Ocena 4.0

| Wymaganie | Realizacja |
|---|---|
| Struktura warstwowa | Controller → Service → Repository: [ProductController](src/main/java/pl/edu/pk/demo/controller/ProductController.java) → [ProductService](src/main/java/pl/edu/pk/demo/service/ProductService.java) → [ProductRepository](src/main/java/pl/edu/pk/demo/repository/ProductRepository.java) |
| DTO + Walidacja | DTO w pakiecie [dto/](src/main/java/pl/edu/pk/demo/dto/) — `ProductRequest`, `ProductResponse`, `RegisterRequest`, `LoginRequest`, `ErrorResponse`. Walidacja Bean Validation: `@NotBlank`, `@NotNull`, `@Min`, `@Size`, `@Pattern` + `@Valid` w kontrolerach |
| Obsługa błędów | [GlobalExceptionHandler](src/main/java/pl/edu/pk/demo/exception/GlobalExceptionHandler.java) z `@RestControllerAdvice` obsługujący 400 (walidacja), 404 (ResourceNotFound), 409 (UsernameAlreadyTaken) — jednolity format `ErrorResponse` |
| Security (JWT) | JWT przez jjwt: [JwtUtil](src/main/java/pl/edu/pk/demo/security/JwtUtil.java), [JwtFilter](src/main/java/pl/edu/pk/demo/security/JwtFilter.java), [SecurityConfig](src/main/java/pl/edu/pk/demo/security/SecurityConfig.java) (stateless, BCrypt, ROLE_USER/ROLE_ADMIN, endpoint `/api/admin/**` chroniony rolą ADMIN) |

### Ocena 5.0 

| Wymaganie | Realizacja |
|---|---|
| Unit Testy | [ProductServiceTest](src/test/java/pl/edu/pk/demo/service/ProductServiceTest.java) — 9 testów JUnit 5 + Mockito (mocki `ProductRepository` i `ProductMessagePublisher`), happy path i przypadki błędów dla wszystkich metod serwisu |
| Events / Kolejki | RabbitMQ ([messaging/](src/main/java/pl/edu/pk/demo/messaging/)): `RabbitMQConfig` (exchange + queue + binding), `ProductMessagePublisher` (publikacja zdarzeń CREATED/DELETED, `@Async`), `ProductMessageListener` (konsument z logiem `[RABBIT]`) |
| Czysty kod | Spójne pakiety per warstwa, brak duplikacji walidacji (DTO + Bean Validation), jednolite DTO odpowiedzi błędów, brak business logic w kontrolerach, brak hardkodowanych literałów w testach |
| Frontend | Aplikacja Angular 21 w `frontend/` — standalone components, routing z guardem ([auth.guard.ts](frontend/src/app/guards/auth.guard.ts)), HTTP interceptor doklejający token ([auth.interceptor.ts](frontend/src/app/interceptors/auth.interceptor.ts)), walidacja klienta synchronizowana z backendem, inline-error per pole, ekrany: logowanie/rejestracja i lista produktów z dodawaniem/usuwaniem |

---
