# 📁 ECI-SportLife - Estructura del Proyecto MVC

```
sportlife/
│
├── .github/
│   └── workflows/
│       └── ci-cd.yml                          # Pipeline de CI/CD con GitHub Actions
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/eci/sportlife/
│   │   │       ├── SportLifeApplication.java  # Clase principal
│   │   │       │
│   │   │       ├── presentation/              # 🎯 PRESENTATION LAYER (MVC - Vista/Controlador)
│   │   │       │   ├── controller/
│   │   │       │   │   ├── ProductController.java
│   │   │       │   │   ├── UserController.java
│   │   │       │   │   ├── OrderController.java
│   │   │       │   │   └── PaymentController.java
│   │   │       │   └── dto/
│   │   │       │       ├── ApiResponse.java
│   │   │       │       ├── product/
│   │   │       │       │   ├── CreateProductRequest.java
│   │   │       │       │   └── ProductResponse.java
│   │   │       │       ├── order/
│   │   │       │       ├── user/
│   │   │       │       └── payment/
│   │   │       │
│   │   │       ├── application/               # 🔧 APPLICATION LAYER (MVC - Modelo/Lógica)
│   │   │       │   └── service/
│   │   │       │       ├── ProductService.java
│   │   │       │       ├── UserService.java
│   │   │       │       ├── OrderService.java
│   │   │       │       ├── PaymentService.java
│   │   │       │       └── impl/
│   │   │       │           ├── ProductServiceImpl.java
│   │   │       │           ├── UserServiceImpl.java
│   │   │       │           ├── OrderServiceImpl.java
│   │   │       │           └── PaymentServiceImpl.java
│   │   │       │
│   │   │       ├── domain/                    # 📦 DOMAIN LAYER (Entidades)
│   │   │       │   └── entity/
│   │   │       │       ├── Product.java
│   │   │       │       ├── User.java
│   │   │       │       ├── Order.java
│   │   │       │       ├── OrderItem.java
│   │   │       │       ├── Payment.java
│   │   │       │       ├── Address.java
│   │   │       │       ├── Supplier.java
│   │   │       │       └── Shipment.java
│   │   │       │
│   │   │       ├── repository/               # 💾 REPOSITORY LAYER (Acceso a datos)
│   │   │       │   ├── jpa/
│   │   │       │   │   ├── ProductJpaRepository.java
│   │   │       │   │   ├── UserJpaRepository.java
│   │   │       │   │   ├── OrderJpaRepository.java
│   │   │       │   │   ├── PaymentJpaRepository.java
│   │   │       │   │   └── SupplierJpaRepository.java
│   │   │       │   └── mongo/
│   │   │       │       ├── OrderHistoryRepository.java
│   │   │       │       └── AnalyticsRepository.java
│   │   │       │
│   │   │       ├── infrastructure/           # 🔌 INFRASTRUCTURE LAYER
│   │   │       │   ├── config/
│   │   │       │   │   ├── RelationalPersistenceConfig.java
│   │   │       │   │   ├── NoRelationalPersistenceConfig.java
│   │   │       │   │   ├── SecurityConfig.java
│   │   │       │   │   └── SwaggerConfig.java
│   │   │       │   ├── exception/
│   │   │       │   │   ├── GlobalExceptionHandler.java
│   │   │       │   │   ├── ResourceNotFoundException.java
│   │   │       │   │   └── BusinessException.java
│   │   │       │   └── security/
│   │   │       │       ├── JwtTokenProvider.java
│   │   │       │       └── SecurityUtil.java
│   │   │       │
│   │   │       └── util/
│   │   │           └── constants/
│   │   │               ├── ErrorCodes.java
│   │   │               └── Constants.java
│   │   │
│   │   └── resources/
│   │       ├── application.yml               # Configuración base
│   │       ├── application-dev.yml           # Perfil de desarrollo
│   │       ├── application-prod.yml          # Perfil de producción
│   │       └── db
│   │           └── migration/                # Scripts de migración Flyway/Liquibase
│   │
│   └── test/
│       └── java/
│           └── com/eci/sportlife/
│               ├── application/
│               │   └── service/
│               │       └── impl/
│               │           ├── ProductServiceImplTest.java
│               │           ├── UserServiceImplTest.java
│               │           └── OrderServiceImplTest.java
│               │
│               ├── presentation/
│               │   └── controller/
│               │       ├── ProductControllerTest.java
│               │       ├── UserControllerTest.java
│               │       └── OrderControllerTest.java
│               │
│               └── repository/
│                   ├── ProductRepositoryTest.java
│                   └── OrderRepositoryTest.java
│
├── pom.xml                                   # Configuración Maven
├── README.md
└── .gitignore
```

## 📋 Capas de la Arquitectura MVC

### 1. **PRESENTATION LAYER** 🎯
- **Controllers**: Reciben solicitudes HTTP y retornan respuestas
- **DTOs**: Data Transfer Objects para serialización/deserialización
- **Validaciones**: Validación de entrada@Valid, @NotNull, etc.)

### 2. **APPLICATION LAYER** 🔧
- **Services**: Lógica de negocio
- **Validaciones de negocio**: Reglas que validan integridad de datos
- **Orquestación**: Coordinación entre servicios
- **Transacciones**: @Transactional

### 3. **DOMAIN LAYER** 📦
- **Entidades JPA**: Objetos mapeados a base de datos relacional
- **Enumeraciones**: Estados y tipos
- **Lógica de dominio**: Métodos en entidades

### 4. **REPOSITORY LAYER** 💾
- **Interfaces JPA**: Acceso a PostgreSQL
- **Interfaces MongoDB**: Acceso a datos no relacionales
- **Queries personalizadas**: @Query, methods nativas

### 5. **INFRASTRUCTURE LAYER** 🔌
- **Configuraciones**: Spring Security, Swagger, Persistencia
- **Manejo de excepciones**: GlobalExceptionHandler
- **Utilities**: Funciones auxiliares

## 🔄 Flujo de Datos

```
HTTP Request
    ↓
Controller (Request DTO)
    ↓
Service (Validaciones de Negocio)
    ↓
Repository (Acceso a Datos)
    ↓
Database (JPA/MongoDB)
    ↓
Repository (Retorna Entity)
    ↓
Service (Mapeo a Response DTO)
    ↓
Controller (Response DTO)
    ↓
HTTP Response
```

## 📊 Base de Datos

### Relacional (PostgreSQL/H2)
- Transacciones ACID
- Consultas complejas con JOIN
- Integridad referencial

### No Relacional (MongoDB)
- Auditoría de órdenes
- Análisis y reportes
- Datos semi-estructurados

## ✅ Validaciones

### Input (Presentation Layer)
```java
@NotBlank(message = "...")
@Email(message = "...")
@Min(value = 0)
@Pattern(regexp = "...")
```

### Negocio (Application Layer)
```java
if (existeProducto) {
    throw new BusinessException("El producto ya existe");
}
```

### Salida (Response)
```java
ApiResponse.success(200, "Éxito", data)
ApiResponse.error(400, "Error", errors)
```

## 🚀 Códigos de Error Estandarizados

| Código | Descripción |
|--------|------------|
| 200 | OK - Éxito |
| 201 | Created - Recurso creado |
| 204 | No Content - Éxito sin contenido |
| 400 | Bad Request - Error de validación |
| 401 | Unauthorized - Autenticación requerida |
| 403 | Forbidden - Sin autorización |
| 404 | Not Found - Recurso no existe |
| 422 | Unprocessable Entity - Error de validación |
| 500 | Internal Server Error - Error del servidor |
