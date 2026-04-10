# ECI-SportLife 🏃‍♂️

Sistema de ecommerce deportivo con implementación de **5 patrones de software** aplicados a un flujo de compra real.

---

## 📋 PUNTO 1 — Matriz de Trazabilidad

### Módulo: USUARIOS

| # | Funcionalidad | Módulo | Prioridad | Depende de | Bloquea a | Razón de prioridad |
|----|---|---|---|---|---|---|
| F-01 | Registro de usuario | Usuarios | **Alta** | — | F-02, F-03, F-05, F-06, F-08 | Base del sistema. Sin registro no hay autenticación ni compras. |
| F-02 | Autenticación (login) | Usuarios | **Alta** | F-01 | F-05, F-06, F-07, F-08, F-09 | Todas las operaciones privadas requieren token JWT. |

### Módulo: PRODUCTOS

| # | Funcionalidad | Módulo | Prioridad | Depende de | Bloquea a | Razón de prioridad |
|----|---|---|---|---|---|---|
| F-03 | Listar productos | Productos | **Alta** | — | F-04, F-05 | Flujo de compra arranca con ver el catálogo. Sin auth (puede ser público). |
| F-04 | Ver detalle de producto | Productos | **Alta** | F-03 | F-05 | El usuario necesita ver descripción y stock antes de agregar al carrito. |
| F-10 | Crear / editar producto (admin) | Productos | **Media** | F-02 | F-03, F-04 | Necesario para poblar el catálogo, pero no es parte del flujo del cliente. |

### Módulo: CARRITO

| # | Funcionalidad | Módulo | Prioridad | Depende de | Bloquea a | Razón de prioridad |
|----|---|---|---|---|---|---|
| F-05 | Agregar producto al carrito | Carrito | **Alta** | F-02, F-04 | F-06, F-07 | Primer paso del flujo de compra. Valida stock. |
| F-06 | Ver resumen del carrito | Carrito | **Alta** | F-05 | F-08 | El usuario debe revisar su carrito antes de pagar. |
| F-07 | Actualizar / eliminar ítem del carrito | Carrito | **Media-Alta** | F-05 | F-06, F-08 | Derivada del carrito. Mejora la UX pero no bloquea el pago. |

### Módulo: ÓRDENES Y PAGOS

| # | Funcionalidad | Módulo | Prioridad | Depende de | Bloquea a | Razón de prioridad |
|----|---|---|---|---|---|---|
| F-08 | Iniciar proceso de pago / crear orden | Pagos | **Alta** | F-02, F-06 | F-09 | Core del MVP. Genera la orden y llama al gateway. |
| F-09 | Confirmar/rechazar pago | Pagos | **Alta** | F-08 | — | Cierra el flujo. Actualiza stock (PAID) o permite reintento (REJECTED). |

---

## 🔌 PUNTO 2 — Especificación de Endpoints

### F-01 · Registro de usuario

**a. Verbo HTTP:** `POST`

**b. ¿Idempotente?** No

**c. Razón técnica:** Cada llamada crea un nuevo recurso (usuario). Dos peticiones idénticas generarían duplicados o error de unicidad. POST no garantiza idempotencia por diseño REST.

**d. Datos de entrada y salida:**

| Campo | Tipo | Obligatorio | Ubicación | Descripción |
|-------|------|-----------|-----------|------------|
| name | String | ✅ | Body | Nombre del usuario |
| email | String (email) | ✅ | Body | Correo electrónico único |
| password | String (min 8) | ✅ | Body | Contraseña segura |
| **Salida** | | | | |
| id | UUID | | | Identificador generado |
| name | String | | | Nombre registrado |
| email | String | | | Correo registrado |
| createdAt | ISO DateTime | | | Timestamp de creación |

**e. Ejemplo entrada/salida:**
```json
// POST /api/v1/auth/register
// REQUEST
{
  "name": "Carlos Pérez",
  "email": "carlos@email.com",
  "password": "Segura123!"
}

// RESPONSE 201 Created
{
  "id": "a1b2c3d4-...",
  "name": "Carlos Pérez",
  "email": "carlos@email.com",
  "createdAt": "2025-04-09T10:00:00Z"
}
```

**f. Validaciones:**
- `email` formato válido RFC 5322 y único en BD
- `password` mínimo 8 caracteres, al menos 1 mayúscula, 1 número
- `name` no vacío, máximo 100 caracteres
- Contraseña debe almacenarse con BCrypt (nunca en texto plano)

**g. Códigos HTTP:**

| Caso | Código | Mensaje |
|------|--------|---------|
| Happy Path | 201 Created | Usuario registrado exitosamente |
| Email duplicado | 409 Conflict | El correo ya está registrado |
| Validación fallida | 400 Bad Request | Campos inválidos: {detalle} |
| Error servidor | 500 Internal Server Error | Error interno |

---

### F-02 · Autenticación (Login)

**a. Verbo HTTP:** `POST`

**b. ¿Idempotente?** No

**c. Razón técnica:** Genera un token JWT nuevo en cada llamada. El resultado varía (nuevo token, timestamp diferente); no es seguro ni correcto que dos peticiones iguales produzcan el mismo token.

**e. Ejemplo entrada/salida:**
```json
// POST /api/v1/auth/login
// REQUEST
{
  "email": "carlos@email.com",
  "password": "Segura123!"
}

// RESPONSE 200 OK
{
  "accessToken": "eyJhbGci...",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "user": {
    "id": "a1b2c3d4-...",
    "name": "Carlos Pérez",
    "email": "carlos@email.com",
    "role": "CUSTOMER"
  }
}
```

**f. Validaciones:**
- Credenciales deben coincidir
- No exponer si falla el email o la contraseña (mensaje genérico por seguridad)
- Rate limiting recomendado (máx 5 intentos/min)

**g. Códigos HTTP:**

| Caso | Código | Mensaje |
|------|--------|---------|
| Happy Path | 200 OK | Login exitoso |
| Credenciales incorrectas | 401 Unauthorized | Credenciales inválidas |
| Validación | 400 Bad Request | Campos requeridos faltantes |

---

### F-03 · Listar productos

**a. Verbo HTTP:** `GET`

**b. ¿Idempotente?** Sí

**c. Razón técnica:** Solo lee datos. Múltiples llamadas con los mismos parámetros devuelven el mismo resultado (mientras no cambie el estado del servidor). GET es idempotente y seguro por definición REST.

**e. Ejemplo entrada/salida:**
```json
// GET /api/v1/products?category=running&name=nike&page=0&size=10

// RESPONSE 200 OK
{
  "content": [
    {
      "id": "prod-001",
      "name": "Nike Air Zoom",
      "category": "running",
      "price": 180000,
      "stock": 15,
      "status": "ACTIVE",
      "images": ["https://cdn.../img1.jpg"]
    }
  ],
  "totalElements": 42,
  "totalPages": 5,
  "currentPage": 0
}
```

**f. Validaciones:**
- Solo mostrar productos con `status = ACTIVE`
- `category` debe ser un valor del enum permitido
- Paginación obligatoria (size máx 50)

**g. Códigos HTTP:**

| Caso | Código | Mensaje |
|------|--------|---------|
| Happy Path | 200 OK | Lista de productos |
| Sin resultados | 200 OK | content: [] |
| Categoría inválida | 400 Bad Request | Categoría no válida |

---

### F-04 · Ver detalle de producto

**a. Verbo HTTP:** `GET`

**b. ¿Idempotente?** Sí

**c. Razón técnica:** Solo lectura, sin efectos secundarios.

**e. Ejemplo entrada/salida:**
```json
// GET /api/v1/products/{id}

// RESPONSE 200 OK
{
  "id": "prod-001",
  "name": "Nike Air Zoom",
  "description": "Zapatilla ligera para running de alto rendimiento",
  "category": "running",
  "price": 180000,
  "stock": 15,
  "status": "ACTIVE",
  "images": ["https://cdn.../img1.jpg", "https://cdn.../img2.jpg"]
}
```

**f. Validaciones:**
- El `id` debe ser UUID válido
- Solo mostrar si `status = ACTIVE`

**g. Códigos HTTP:**

| Caso | Código | Mensaje |
|------|--------|---------|
| Happy Path | 200 OK | Producto encontrado |
| Producto no existe | 404 Not Found | Producto no existe o inactivo |
| UUID malformado | 400 Bad Request | ID inválido |

---

### F-05 · Agregar producto al carrito

**a. Verbo HTTP:** `POST`

**b. ¿Idempotente?** No

**c. Razón técnica:** Crear o actualizar un ítem en el carrito modifica estado del servidor. Si el producto ya existe en el carrito podría sumar cantidad (no idempotente: llamar dos veces duplica la cantidad).

**e. Ejemplo entrada/salida:**
```json
// POST /api/v1/cart/items  (requiere Authorization: Bearer {token})
// REQUEST
{
  "productId": "prod-001",
  "quantity": 2
}

// RESPONSE 200 OK
{
  "cartId": "cart-xyz",
  "items": [
    {
      "productId": "prod-001",
      "productName": "Nike Air Zoom",
      "quantity": 2,
      "unitPrice": 180000,
      "subtotal": 360000
    }
  ],
  "total": 360000
}
```

**f. Validaciones:**
- `quantity >= 1`
- `quantity <= stock disponible`
- Producto debe existir y estar activo
- Usuario debe estar autenticado

**g. Códigos HTTP:**

| Caso | Código | Mensaje |
|------|--------|---------|
| Happy Path | 200 OK | Producto agregado al carrito |
| Sin stock suficiente | 422 Unprocessable Entity | Stock insuficiente. Disponible: {n} |
| Producto no encontrado | 404 Not Found | Producto no existe |
| No autenticado | 401 Unauthorized | Token requerido |

---

### F-06 · Ver resumen del carrito

**a. Verbo HTTP:** `GET`

**b. ¿Idempotente?** Sí

**c. Razón técnica:** Solo lectura.

**e. Ejemplo entrada/salida:**
```json
// GET /api/v1/cart  (requiere auth)

// RESPONSE 200 OK
{
  "cartId": "cart-xyz",
  "userId": "a1b2c3d4",
  "items": [
    {
      "productId": "prod-001",
      "productName": "Nike Air Zoom",
      "quantity": 2,
      "unitPrice": 180000,
      "subtotal": 360000
    }
  ],
  "totalItems": 2,
  "total": 360000
}
```

**g. Códigos HTTP:**

| Caso | Código | Mensaje |
|------|--------|---------|
| Happy Path | 200 OK | Carrito obtenido |
| No autenticado | 401 Unauthorized | Token requerido |
| Carrito no existe | 404 Not Found | Carrito vacío |

---

### F-07 · Actualizar / eliminar ítem del carrito

**a. Verbo HTTP:** `PUT` (actualizar cantidad) · `DELETE` (eliminar)

**b. ¿Idempotente?** Sí (ambos)

**c. Razón técnica:** PUT con `quantity=3` siempre deja el ítem en 3, sin importar cuántas veces se llame. DELETE del mismo recurso repetido devuelve el mismo estado final (ítem eliminado).

**e. Ejemplo entrada/salida:**
```json
// PUT /api/v1/cart/items/{productId}  (requiere auth)
// REQUEST
{ "quantity": 3 }

// RESPONSE 200 OK
{
  "cartId": "cart-xyz",
  "items": [...],
  "total": 540000
}

// DELETE /api/v1/cart/items/{productId}  (requiere auth)
// RESPONSE 204 No Content
```

**g. Códigos HTTP:**

| Caso | Código | Mensaje |
|------|--------|---------|
| Actualización exitosa | 200 OK | Cantidad actualizada |
| Eliminación exitosa | 204 No Content | Ítem eliminado |
| Producto no en carrito | 404 Not Found | Producto no encontrado |
| Stock insuficiente | 422 Unprocessable Entity | Cantidad mayor al stock |

---

### F-08 · Iniciar proceso de pago / crear orden

**a. Verbo HTTP:** `POST`

**b. ¿Idempotente?** No

**c. Razón técnica:** Crea una orden única, llama al gateway de pago, genera un ID de transacción. Cada llamada produce un nuevo recurso y efectos secundarios. No puede repetirse sin generar cobros duplicados.

**e. Ejemplo entrada/salida:**
```json
// POST /api/v1/orders  (requiere auth)
// REQUEST
{
  "cartId": "cart-xyz",
  "paymentMethod": {
    "type": "CREDIT_CARD",
    "cardNumber": "4111111111111111",
    "expiryDate": "12/27",
    "cvv": "123"
  }
}

// RESPONSE 201 Created
{
  "orderId": "order-001",
  "status": "PENDING",
  "total": 360000,
  "createdAt": "2025-04-09T10:15:00Z",
  "items": [...],
  "transactionId": "txn-abc-123"
}
```

**f. Validaciones:**
- Carrito no puede estar vacío
- Re-validar stock al momento del pago (puede haber cambiado)
- Los datos de tarjeta deben ser válidos (Luhn, fecha no expirada)
- Usuario autenticado

**g. Códigos HTTP:**

| Caso | Código | Mensaje |
|------|--------|---------|
| Orden creada | 201 Created | Orden generada, procesando pago |
| Carrito vacío | 422 Unprocessable Entity | El carrito está vacío |
| Stock insuficiente | 422 Unprocessable Entity | Stock insuficiente para {producto} |
| No autenticado | 401 Unauthorized | Token requerido |
| Error gateway | 502 Bad Gateway | Error al procesar el pago |

---

### F-09 · Confirmar / rechazar pago

**a. Verbo HTTP:** `PATCH`

**b. ¿Idempotente?** Sí

**c. Razón técnica:** Cambia el estado de una orden a PAID o REJECTED. Llamar múltiples veces con el mismo resultado no genera efectos adicionales (una orden PAID ya pagada no se vuelve a cobrar). PATCH es apropiado porque modifica parcialmente el recurso (solo el estado).

**e. Ejemplo entrada/salida:**
```json
// PATCH /api/v1/orders/{orderId}/payment  (callback del gateway)
// REQUEST
{
  "transactionId": "txn-abc-123",
  "status": "APPROVED",
  "gatewayResponse": { "code": "00", "message": "Approved" }
}

// RESPONSE 200 OK - PAGO APROBADO
{
  "orderId": "order-001",
  "status": "PAID",
  "transactionId": "txn-abc-123",
  "paidAt": "2025-04-09T10:16:00Z",
  "summary": {
    "items": [...],
    "total": 360000
  }
}

// RESPONSE 200 OK - PAGO RECHAZADO
{
  "orderId": "order-001",
  "status": "REJECTED",
  "transactionId": "txn-abc-123",
  "reason": "Fondos insuficientes",
  "canRetry": true
}
```

**f. Validaciones:**
- La orden debe existir y estar en estado PENDING
- El `transactionId` debe coincidir
- Si pago aprobado → actualizar stock restando las cantidades
- Si rechazado → no afectar stock

**g. Códigos HTTP:**

| Caso | Código | Mensaje |
|------|--------|---------|
| Pago aprobado | 200 OK | Orden pagada exitosamente |
| Pago rechazado | 200 OK | Pago rechazado. Razón: {motivo} |
| Orden no existe | 404 Not Found | Orden no encontrada |
| Orden ya procesada | 409 Conflict | La orden ya ha sido procesada |
| Estado inválido | 400 Bad Request | Estado de pago inválido |

---

## 🎯 Patrones Implementados

| # | Patrón | Problema | Solución | Por qué |
|----|--------|----------|----------|---------|
| 1 | **Factory** | Múltiples tipos de pago | PaymentFactory crea estrategias | Desacopla creación de lógica de negocio |
| 2 | **Builder** | Order con 10+ atributos opcionales | OrderBuilder con validación | Garantiza estado válido, código limpio |
| 3 | **Observer** | Stock cambia → múltiples servicios reaccionan | ProductObserver notifica listeners | Bajo acoplamiento, fácil extensión |
| 4 | **Repository** | Services acoplados a BD | GenericRepository abstrae persistencia | Cambiar BD sin tocar Services |
| 5 | **Strategy** | Diferente algoritmo por tipo de pago | PaymentStrategy encapsula lógica | Polimorfismo, extensible |

---

## 💻 Ejemplos Prácticos

### 1️⃣ Factory Pattern - Crear Procesadores de Pago

**Problema:** Múltiples tipos de pago (Tarjeta, PayPal, PSE). Si el Service crea directamente, está acoplado.

**Solución - Uso:**
```java
// Antes (MAL - acoplamiento):
if (method == CREDIT_CARD) strategy = new CreditCardStrategy();
else if (method == PAYPAL) strategy = new PayPalStrategy();
else if (method == PSE) strategy = new PSEStrategy();

// Después (BIEN - Factory):
PaymentFactory factory = new PaymentFactory();
PaymentStrategy strategy = factory.createStrategy(PaymentMethod.CREDIT_CARD);
```

**Código:**
```java
public class PaymentFactory {
    public PaymentStrategy createStrategy(PaymentMethod method) {
        return switch(method) {
            case CREDIT_CARD -> new CreditCardStrategy();
            case PAYPAL -> new PayPalStrategy();
            case PSE -> new PSEStrategy();
            default -> throw new IllegalArgumentException("Método no soportado");
        };
    }
}
```

---

### 2️⃣ Builder Pattern - Construir Órdenes Validadas

**Problema:** Order con userId, items, paymentMethod, discountCode, shippingAddress, notes, metadata. Constructor tendría 7 parámetros.

**Solución - Uso:**
```java
// Antes (MAL - constructor confuso):
Order order = new Order("user1", items, CREDIT_CARD, 
                        "address", "SUMMER20", 50000, "notes", metadata);

// Después (BIEN - Builder):
Order order = new OrderBuilder()
    .userId("user1")
    .addItem("prod1", "Nike Air", 2, new BigDecimal("180000"))
    .paymentMethod(PaymentMethod.CREDIT_CARD)
    .shippingAddress("Calle 123, Bogotá")
    .discountCode("SUMMER20")
    .discountAmount(new BigDecimal("50000"))
    .build(); // ← Valida aquí
```

**Ventajas:**
- ✅ Legible y autodocumentado
- ✅ Validación garantizada en `build()`
- ✅ Campos opcionales sin confusión

---

### 3️⃣ Observer Pattern - Notificaciones de Stock

**Problema:** Cuando cambia el stock:
- AlertService debe enviar notificación
- ReportService debe actualizar reportes
- AnalyticsService debe registrar evento

Si todo está en ProductService, se vuelve acoplado.

**Solución - Uso:**
```java
// Configurar listeners
ProductService service = new ProductService();
service.subscribe(new AlertService());      // Envía alertas
service.subscribe(new ReportService());     // Actualiza BD
service.subscribe(new AnalyticsService());  // Registra eventos

// Cuando cambia stock, todos reaccionan automáticamente:
Product product = new Product("prod1", "Nike Air", ..., 10);
service.updateStock(product, 5);  // → Notifica a los 3 listeners
```

**Stdout (Automático):**
```
[AlertService] 🔔 ENVIANDO alertas: Nike Air tiene 5 unidades
[ReportService] 📝 REGISTRANDO: cambio de 10 → 5
[AnalyticsService] 📊 TRACKING: STOCK_DECREASED event
```

**Ventajas:**
- ✅ ProductService desacoplado de AlertService, ReportService, AnalyticsService
- ✅ Fácil agregar nuevos listeners sin modificar ProductService
- ✅ Menos if/else, más escalable

---

### 4️⃣ Repository Pattern - Abstracción de Persistencia

**Problema:** OrderService accede directamente a JDBC/JPA. Si cambio de BD, modifico el Service.

**Solución - Uso:**
```java
// Antes (MAL - Service acoplado a BD):
public class OrderService {
    public Order findOrder(String id) {
        // Código JDBC/JPA directamente aquí
        return db.query("SELECT * FROM orders WHERE id = ?", id);
    }
}

// Después (BIEN - Repository abstrae):
public class OrderService {
    private OrderRepository repository; // Inyectado
    
    public Order findOrder(String id) {
        return repository.findById(id).orElse(null);
    }
}

// Uso:
Order order = orderRepository.findById("ord-123");
orderRepository.save(order);
List<Order> userOrders = orderRepository.findByUserId("user-1");
```

**Ventajas:**
- ✅ Cambiar de JPA a MongoDB cambiando solo la implementación
- ✅ Mockear fácilmente en tests
- ✅ Lógica de negocio separada de persistencia

---

### 5️⃣ Strategy Pattern - Algoritmos de Pago Intercambiables

**Problema:** Tarjeta, PayPal y PSE tienen algoritmos completamente diferentes.

**Solución - Uso:**
```java
// Antes (MAL - switch gigante con 50+ líneas por caso):
public PaymentResponse processPay(PaymentRequest req, PaymentMethod method) {
    if (method == CREDIT_CARD) {
        // 50 líneas: validar tarjeta, llamar gateway, etc
    } else if (method == PAYPAL) {
        // 50 líneas: crear sesión, webhooks, etc
    } else if (method == PSE) {
        // 50 líneas: redirectTo banco, polling, etc
    }
}

// Después (BIEN - Strategy):
PaymentStrategy strategy = factory.createStrategy(method);
PaymentResponse response = strategy.process(request);
```

**Interfaz:**
```java
public interface PaymentStrategy {
    PaymentResponse process(PaymentRequest request);
    PaymentResponse validateWebhook(String payload);
    PaymentResponse getTransactionStatus(String id);
}
```

**Implementaciones:**
```java
public class CreditCardStrategy implements PaymentStrategy {
    public PaymentResponse process(PaymentRequest request) {
        // Lógica específica de tarjeta
        return new PaymentResponse.Builder()
            .transactionId("TRX-" + System.currentTimeMillis())
            .status(PaymentResponse.PaymentStatus.APPROVED)
            .build();
    }
}

public class PayPalStrategy implements PaymentStrategy {
    public PaymentResponse process(PaymentRequest request) {
        // Lógica específica de PayPal (webhooks, redirección)
        return new PaymentResponse.Builder()
            .status(PaymentResponse.PaymentStatus.PENDING)
            .build();
    }
}

public class PSEStrategy implements PaymentStrategy {
    public PaymentResponse process(PaymentRequest request) {
        // Lógica específica de PSE (bancos, polling)
        return new PaymentResponse.Builder()
            .status(PaymentResponse.PaymentStatus.PENDING)
            .build();
    }
}
```

**Ventajas:**
- ✅ Cada estrategia encapsulada
- ✅ Fácil agregar nuevas estrategias
- ✅ Código limpio sin switch/if masivo

---

## 🔄 Flujo Completo Integrando Todos los Patrones

```
Cliente hace compra
    ↓
[1] BUILDER: OrderBuilder.build()
    ├─ Valida: userId, items, paymentMethod, shippingAddress
    └─ Retorna: Order validada
    ↓
[2] FACTORY: PaymentFactory.createStrategy()
    ├─ Recibe: PaymentMethod.CREDIT_CARD
    └─ Retorna: CreditCardStrategy (instancia correcta)
    ↓
[3] STRATEGY: PaymentStrategy.process(PaymentRequest)
    ├─ Si CREDIT_CARD: llama gateway
    ├─ Si PAYPAL: crea sesión + webhook
    └─ Si PSE: redirecciona a banco
    ↓
[4] REPOSITORY: OrderRepository.save(order)
    ├─ Persiste en BD (abstracto)
    └─ No importa si es JPA, SQL, MongoDB
    ↓
[5] OBSERVER: ProductService.updateStock()
    ├─ AlertService.onStockChanged() → envía notificación
    ├─ ReportService.onStockChanged() → actualiza reportes
    └─ AnalyticsService.onStockChanged() → registra evento
```

---

## 📁 Estructura del Proyecto

```
src/main/java/com/eci/sportlife/
├── payment/
│   ├── PaymentMethod.java (enum CREDIT_CARD, PAYPAL, PSE)
│   ├── PaymentRequest.java (DTO entrada)
│   ├── PaymentResponse.java (DTO salida)
│   ├── factory/
│   │   └── PaymentFactory.java ⭐ Factory Pattern
│   └── strategy/
│       ├── PaymentStrategy.java ⭐ Strategy Pattern (interface)
│       ├── CreditCardStrategy.java
│       ├── PayPalStrategy.java
│       └── PSEStrategy.java
├── order/
│   ├── builder/
│   │   └── OrderBuilder.java ⭐ Builder Pattern
│   ├── entity/
│   │   └── Order.java (inmutable tras creación)
│   └── service/
│       └── OrderService.java (orquestador)
├── product/
│   ├── entity/
│   │   └── Product.java (nombre, precio, stock)
│   ├── observer/
│   │   ├── ProductObserver.java ⭐ Observer Pattern (interface)
│   │   ├── AlertService.java (implements ProductObserver)
│   │   ├── ReportService.java (implements ProductObserver)
│   │   └── AnalyticsService.java (implements ProductObserver)
│   └── service/
│       └── ProductService.java (mantiene y notifica observers)
└── persistence/repository/
    ├── GenericRepository.java ⭐ Repository Pattern (interface)
    ├── UserRepository.java
    ├── ProductRepository.java
    └── OrderRepository.java
```

---

## ✅ Cómo Elegir Patrones

### ¿Necesito FACTORY?
- Tengo múltiples tipos de objetos a crear
- La creación es compleja (múltiples pasos, validaciones)
- Agrego nuevos tipos frecuentemente
- **Respuesta:** Sí a 3+ → Usa FACTORY ✓

### ¿Necesito BUILDER?
- Mi clase tiene 5+ atributos
- Muchos atributos son opcionales
- La creación requiere validaciones
- El constructor tendría 5+ parámetros
- **Respuesta:** Sí a 3+ → Usa BUILDER ✓

### ¿Necesito OBSERVER?
- Cuando X cambia, Y y Z deben reaccionar
- Quiero evitar acoplamiento entre Y y Z
- Agrego nuevos listeners frecuentemente
- No quiero if/else para notificar
- **Respuesta:** Sí a 3+ → Usa OBSERVER ✓

### ¿Necesito REPOSITORY?
- Accedo a datos (BD, API, archivos)
- Quiero cambiar de BD sin afectar lógica
- Tengo múltiples operaciones CRUD similares
- Quiero mockear fácilmente en tests
- **Respuesta:** Sí a 3+ → Usa REPOSITORY ✓

### ¿Necesito STRATEGY?
- Misma tarea, diferentes algoritmos
- El algoritmo se elige en runtime
- Quiero evitar if/else/switch gigante
- Los algoritmos cambian/se agregan frecuentemente
- **Respuesta:** Sí a 3+ → Usa STRATEGY ✓

---

## 🧪 Ejemplos de Testeo

### Test Builder - Valida campos requeridos
```java
@Test
void builderValidatesRequiredFields() {
    assertThrows(IllegalArgumentException.class, () -> {
        new OrderBuilder()
            .addItem("prod1", "Nike", 1, BigDecimal.valueOf(100))
            // Falta: userId, paymentMethod, shippingAddress
            .build();
    });
}
```

### Test Factory - Crea instancias correctas
```java
@Test
void factoryCreatesCorrectStrategy() {
    PaymentFactory factory = new PaymentFactory();
    
    PaymentStrategy credit = factory.createStrategy(PaymentMethod.CREDIT_CARD);
    assertInstanceOf(CreditCardStrategy.class, credit);
    
    PaymentStrategy paypal = factory.createStrategy(PaymentMethod.PAYPAL);
    assertInstanceOf(PayPalStrategy.class, paypal);
}
```

### Test Observer - Notifica correctamente
```java
@Test
void observerNotifiesListeners() {
    ProductService service = new ProductService();
    MockObserver observer = new MockObserver();
    service.subscribe(observer);
    
    Product product = new Product("p1", "Nike", ..., 10);
    service.updateStock(product, 5);
    
    assertTrue(observer.wasNotified());
    assertEquals(10, observer.previousStock);
    assertEquals(5, observer.newStock);
}
```

---

## 🔍 Comparación: CON vs SIN Patrones

### SIN Factory (😞 Acoplado)
```java
public class OrderService {
    public void processOrder(Order order, PaymentMethod method) {
        PaymentStrategy strategy;
        
        if (method == CREDIT_CARD) {
            strategy = new CreditCardStrategy();
        } else if (method == PAYPAL) {
            strategy = new PayPalStrategy();
        } else if (method == PSE) {
            strategy = new PSEStrategy();
        } else if (method == NEQUI) {  // ← Cambié OrderService
            strategy = new NEQUIStrategy();
        }
        
        strategy.process(order);
    }
}
```
❌ Problema: Agregar NEQUI requiere modificar OrderService

### CON Factory (🎉 Desacoplado)
```java
public class OrderService {
    private PaymentFactory paymentFactory = new PaymentFactory();
    
    public void processOrder(Order order, PaymentMethod method) {
        PaymentStrategy strategy = paymentFactory.createStrategy(method);
        strategy.process(order);
    }
}
```
✅ Ventaja: Agregar NEQUI solo cambia PaymentFactory

---

## SIN Observer (😞 Acoplado)
```java
public class ProductService {
    public void updateStock(Product product, int newStock) {
        product.setStock(newStock);
        
        // AlertService acoplado aquí
        alertService.sendAlert(product);
        
        // ReportService acoplado aquí
        reportService.updateReport(product);
        
        // AnalyticsService acoplado aquí
        analyticsService.trackEvent(product);
        
        // Si agrego SlackService, modifico esto de nuevo
    }
}
```
❌ Problema: Acoplamiento fuerte, difícil de mantener

### CON Observer (🎉 Desacoplado)
```java
public class ProductService {
    private List<ProductObserver> observers = new ArrayList<>();
    
    public void subscribeObserver(ProductObserver observer) {
        observers.add(observer);
    }
    
    public void updateStock(Product product, int newStock) {
        product.setStock(newStock);
        
        // Notifica automáticamente a todos
        for (ProductObserver obs : observers) {
            obs.onStockChanged(product, previousStock, newStock);
        }
    }
}
```
✅ Ventaja: Agregar SlackService = solo crear clase nueva, sin modificar ProductService

---

## 📚 Resumen SOLID

| Patrón | SOLID | Beneficio |
|--------|-------|-----------|
| Factory | D (Dependency Inversion) | No conocer tipos concretos |
| Builder | S (Single Responsibility) | Solo construye, no hace lógica |
| Observer | S + D | Desacoplamiento total |
| Repository | D + L (Liskov) | Independencia de BD |
| Strategy | O (Open/Closed) | Fácil extensión |

---

## 🚀 Extensión Futura

Para agregar **NEQUI** como nuevo método de pago:

1. **Crear clase:** `src/main/java/com/eci/sportlife/payment/strategy/NEQUIStrategy.java`
2. **Implementar:** `implements PaymentStrategy`
3. **Agregar a Factory:**
```java
case NEQUI -> new NEQUIStrategy();
```

**¡Listo!** Sin modificar OrderService, ni ProductService, ni nada más.

---

## 🔐 PUNTO 7 — Seguridad en SportLife

Se deben implementar tres capas de seguridad:

### 1️⃣ Autenticación con JWT (JSON Web Tokens)

El usuario recibe un token firmado tras el login. Cada request privado debe enviar `Authorization: Bearer {token}`. El token tiene expiración (ej. 1 hora) y no requiere estado en el servidor (stateless), lo que escala horizontalmente.

```java
// Filtro de autorización
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            // Validar token JWT
            if (jwtUtil.isTokenValid(token)) {
                String userId = jwtUtil.extractUserId(token);
                // Establecer autenticación en el contexto
                SecurityContextHolder.getContext()
                    .setAuthentication(new UsernamePasswordAuthenticationToken(userId, null));
            }
        }
        filterChain.doFilter(request, response);
    }
}
```

### 2️⃣ Autorización basada en roles (RBAC)

Spring Security con `@PreAuthorize` permite restringir endpoints según el rol (CUSTOMER, ADMIN). Un cliente no puede acceder a endpoints de gestión de productos.

```java
@RestController
@RequestMapping("/api/v1/products")
public class ProductController {
    
    // Endpoint público
    @GetMapping
    public ResponseEntity<Page<ProductDTO>> listProducts(Pageable pageable) {
        return ResponseEntity.ok(productService.list(pageable));
    }
    
    // Solo ADMIN puede crear
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductDTO> createProduct(@RequestBody ProductDTO dto) {
        return ResponseEntity.status(201).body(productService.create(dto));
    }
    
    // Solo ADMIN puede editar
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductDTO> updateProduct(@PathVariable String id, 
                                                     @RequestBody ProductDTO dto) {
        return ResponseEntity.ok(productService.update(id, dto));
    }
}
```

### 3️⃣ Cifrado y buenas prácticas adicionales

- **Contraseñas con BCrypt** (salt automático, costo configurable)
```java
@Configuration
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12); // costo 12
    }
}
```

- **Comunicación cifrada con TLS/SSL** (ver Punto 9)
- **Protección contra inyección SQL** mediante JPA Prepared Statements (automático con Spring Data JPA)
- **Validación de inputs** con Bean Validation:
```java
public class UserRegistrationDTO {
    @NotNull(message = "Name is required")
    @Size(min = 1, max = 100)
    private String name;
    
    @NotNull
    @Email(message = "Must be a valid email")
    private String email;
    
    @NotNull
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;
}
```

- **CORS configurado** para solo aceptar el origen del frontend (ver Punto 10)
- **Rate limiting** en endpoints de autenticación para prevenir fuerza bruta

---

## 👥 PUNTO 8 — Roles y permisos

| Rol | F-01 | F-02 | F-03 | F-04 | F-05 | F-06 | F-07 | F-08 | F-09 | F-10 |
|-----|------|------|------|------|------|------|------|------|------|------|
| **Anónimo** | ✅ Registro | ✅ Login | ✅ Ver lista | ✅ Ver detalle | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| **CUSTOMER** | — | — | ✅ Ver lista | ✅ Ver detalle | ✅ Agregar carrito | ✅ Ver carrito | ✅ Actualizar carrito | ✅ Crear orden | ✅ Pagar | ❌ |
| **ADMIN** | — | — | ✅ Ver lista | ✅ Ver detalle | ✅ Agregar carrito | ✅ Ver carrito | ✅ Actualizar carrito | ✅ Crear orden | ✅ Pagar | ✅ Crear/editar/inactivar |

**Roles identificados:**
- **Anónimo**: No registrado. Acceso solo a catálogo y registro/login.
- **CUSTOMER**: Cliente registrado y autenticado. Acceso a carrito, órdenes y pagos.
- **ADMIN**: Administrador de la tienda. Acceso total incluyendo gestión de productos.

---

## 🔒 PUNTO 9 — TLS/SSL en una API REST

### Implementación en Spring Boot:

```yaml
# application.yml
server:
  ssl:
    enabled: true
    key-store: classpath:keystore.p12
    key-store-password: ${SSL_KEYSTORE_PASSWORD}
    key-store-type: PKCS12
    key-alias: sportlife
  port: 8443
```

**En producción** con Azure/Nginx se termina el SSL en el balanceador de carga y se comunica internamente por HTTP, lo cual es la práctica estándar.

### Ventajas para SportLife:

| Ventaja | Descripción |
|---------|------------|
| **Confidencialidad** | Datos de tarjeta, contraseñas y tokens JWT viajan cifrados. Sin TLS, cualquier intermediario en la red puede leerlos. |
| **Integridad** | Garantiza que los datos no fueron modificados en tránsito (protección contra ataques man-in-the-middle). |
| **Autenticidad** | El certificado digital prueba que el servidor es legítimo (no un sitio falso). |
| **Confianza del usuario** | El navegador muestra el candado verde, aumentando la conversión en e-commerce. |
| **Cumplimiento normativo** | PCI-DSS (estándar de seguridad para pagos con tarjeta) exige TLS para cualquier transmisión de datos de pago. |

---

## 🌐 PUNTO 10 — Importancia de CORS en una API REST

CORS (Cross-Origin Resource Sharing) es un mecanismo del navegador que bloquea por defecto las peticiones HTTP que vienen de un origen diferente al del servidor. Sin configurarlo explícitamente, el frontend de SportLife (ej. `https://sportlife.com`) no podría consumir la API (ej. `https://api.sportlife.com`).

### Por qué es importante:

| Aspecto | Descripción |
|--------|------------|
| **Seguridad contra CSRF** | Sin CORS bien configurado, un sitio malicioso podría hacer peticiones a la API de SportLife usando las cookies o tokens del usuario autenticado. |
| **Separación frontend/backend** | En arquitecturas modernas donde el frontend y el API viven en dominios distintos, CORS es la única forma de habilitarles comunicación de forma controlada. |
| **Control de acceso por origen** | Permite definir exactamente qué dominios, métodos HTTP y headers están autorizados, evitando que APIs de terceros o scripts maliciosos consuman los endpoints. |

### Implementación en Spring Boot:

```java
@Configuration
public class CorsConfig {
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        // Solo el dominio del frontend autorizado
        config.setAllowedOrigins(List.of("https://sportlife.com"));
        // Métodos HTTP permitidos
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE"));
        // Headers permitidos
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        // Permitir credenciales (cookies, tokens)
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
```

### ⚠️ Regla de oro:

**En producción NUNCA usar `allowedOrigins("*")` con `allowCredentials(true)`** — es una vulnerabilidad grave. Siempre especificar el dominio exacto del frontend.
