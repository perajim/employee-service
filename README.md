# Employee Service — Arquitectura y Construcción del Proyecto

## 1. Guía Rápida: Instalación, Ejecución y Pruebas

Esta sección contiene todo lo necesario para poner a correr el servicio y verificarlo en tu máquina local.

### 1.1 Ejecución Local con IntelliJ / Maven
Asegúrate de tener instalado Java 17 y de habilitar el procesamiento de anotaciones (_Annotation Processors_ en Settings > Compiler) para que Lombok y MapStruct funcionen.

Pata ejecutar mediante Maven desde terminal:
```bash
mvn clean package -DskipTests
java -jar target/employee-service-1.0.0.jar
```
_(O desde tu IDE ejecutando directamente el método `main` en `EmployeeServiceApplication.java`)_

### 1.2 Ejecución con Docker Compose
Para ejecutar la aplicación localmente de forma contenerizada sin usar Java local:

```bash
# Construir imagen y levantar contenedor en background
docker-compose up -d --build

# Ver logs en vivo de la aplicación
docker-compose logs -f
```
Para detener y limpiar el entorno Docker después de probar:
```bash
docker-compose down
```

### 1.3 Pruebas Automatizadas y Cobertura
El proyecto incluye un robusto set de pruebas unitarias y de integración que puedes ejecutar así:

```bash
# Ejecutar pruebas y generar reporte de cobertura con JaCoCo
mvn test jacoco:report
```
El reporte HTML se generará en la ruta: `target/site/jacoco/index.html`.

### 1.4 Acceso a Documentación interactiva (Swagger / OpenAPI)
Una vez que el servidor esté corriendo exitosamente (puerto 8080), abre tu navegador de preferencia en:

👉 **[http://localhost:8080/api/v1/swagger-ui.html](http://localhost:8080/api/v1/swagger-ui.html)**

**Instrucciones de uso:**
1. Haz clic en el botón verde **Authorize** 🔒 (arriba a la derecha).
2. Ingresa las credenciales por defecto (Configuradas vía Spring Security):
   - **Username:** `admin`
   - **Password:** `admin123`
3. Dale "Authorize" y cierra la ventana flotante. Ya puedes dar clic en cualquier endpoint y usar el botón **"Try it out"** para probar la API en tiempo real.

---

## 2. Visión General

Employee Service es un **microservicio REST** para la gestión de empleados, construido con Java 17 y Spring Boot 2.7. Sigue una arquitectura de capas (Layered Architecture) con separación clara de responsabilidades, aplicando principios SOLID y patrones de diseño empresarial.

```
┌─────────────────────────────────────────────────────────┐
│                    Cliente (Postman / Frontend)         │
└─────────────────────┬───────────────────────────────────┘
                      │ HTTP (JSON)
┌─────────────────────▼───────────────────────────────────┐
│              Spring Security (HTTP Basic)                │
│              SecurityFilterChain                         │
└─────────────────────┬───────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────┐
│              Controller Layer (REST)                     │
│              EmployeeController                          │
│              - Validación de entrada (@Valid)             │
│              - Delegación al servicio                    │
│              - Logging de headers                        │
└─────────────────────┬───────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────┐
│              Service Layer (Lógica de negocio)           │
│              EmployeeService (Interface)                 │
│              EmployeeServiceImpl (Implementación)        │
│              - Transacciones (@Transactional)            │
│              - Orquestación de operaciones               │
└─────────────────────┬───────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────┐
│              Repository Layer (Acceso a datos)           │
│              EmployeeRepository (Spring Data JPA)        │
│              - CRUD automático                           │
│              - Queries personalizadas (@Query)           │
└─────────────────────┬───────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────┐
│              Base de Datos                               │
│              H2 (dev/test) │ MySQL (producción)          │
└─────────────────────────────────────────────────────────┘
```

---

## 3. Estructura de Paquetes

```
com.invex.employees/
├── EmployeeServiceApplication.java    ← Punto de entrada (main)
├── config/
│   ├── SecurityConfig.java            ← Seguridad HTTP Basic + SecurityFilterChain
│   └── OpenApiConfig.java             ← Configuración de Swagger/OpenAPI 3
├── constants/
│   └── EmployeeConstants.java         ← Constantes centralizadas (mensajes, formatos, headers)
├── controller/
│   └── EmployeeController.java        ← Endpoints REST (6 operaciones)
├── dto/
│   ├── ApiResponseDTO.java            ← Wrapper genérico de respuesta estándar
│   ├── EmployeeRequestDTO.java        ← DTO de entrada con validaciones
│   └── EmployeeResponseDTO.java       ← DTO de salida (desacopla la entidad)
├── exception/
│   ├── EmployeeNotFoundException.java ← Excepción custom (404)
│   └── GlobalExceptionHandler.java    ← Manejo centralizado de errores (@RestControllerAdvice)
├── model/
│   └── Employee.java                  ← Entidad JPA (tabla "employees")
├── repository/
│   └── EmployeeRepository.java        ← Interfaz Spring Data JPA
├── service/
│   ├── EmployeeService.java           ← Interfaz del servicio (contrato)
│   └── EmployeeServiceImpl.java       ← Implementación con lógica de negocio
└── util/
    └── EmployeeMapper.java            ← MapStruct mapper (Entity ↔ DTO)
```

---

## 4. Capa por Capa — Explicación Detallada

### 4.1 Punto de Entrada — `EmployeeServiceApplication.java`

```java
@SpringBootApplication
public class EmployeeServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(EmployeeServiceApplication.class, args);
    }
}
```

- `@SpringBootApplication` combina tres anotaciones: `@Configuration`, `@EnableAutoConfiguration` y `@ComponentScan`.
- Spring Boot autoconfigura todo: el servidor Tomcat embebido, JPA, Security, Actuator, etc.
- El server levanta en el puerto `8080` con context path `/api/v1` (definido en `application.yml`).

---

### 4.2 Modelo de Datos — `Employee.java`

```java
@Entity
@Table(name = "employees")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Employee {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "second_name", length = 100)
    private String secondName;                    // Nullable (opcional)

    @Column(name = "paternal_surname", nullable = false, length = 100)
    private String paternalSurname;

    @Column(name = "maternal_surname", length = 100)
    private String maternalSurname;               // Nullable (opcional)

    @Column(nullable = false)
    private Integer age;

    @Column(nullable = false, length = 1)
    private String gender;                        // "M" o "F"

    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;                  // formato dd-MM-yyyy

    @Column(nullable = false, length = 200)
    private String position;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;              // Timestamp automático

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;                // Default: activo
}
```

**Decisiones de diseño:**
- **Lombok** (`@Getter`, `@Setter`, `@Builder`, etc.) elimina boilerplate de getters/setters/constructores.
- **`@CreationTimestamp`** de Hibernate genera el timestamp cuando se persiste la entidad, no hace falta setearlo manualmente.
- **`@Builder.Default`** asegura que `active` sea `true` por defecto al usar el patrón Builder.
- Los nombres de columnas usan **snake_case** (convención SQL), mientras que los campos Java usan **camelCase**.

---

### 4.3 DTOs — Separación entre Entrada y Salida

#### `EmployeeRequestDTO.java` (Entrada)

```java
@NotBlank(message = "First name is required")
@Size(max = 100, message = "First name must not exceed 100 characters")
private String firstName;

@NotNull(message = "Age is required")
@Min(value = 18, message = "Employee must be at least 18 years old")
@Max(value = 100, message = "Age must not exceed 100")
private Integer age;

@NotBlank(message = "Gender is required")
@Pattern(regexp = "^[MF]$", message = "Gender must be M or F")
private String gender;

@NotNull(message = "Birth date is required")
@JsonFormat(pattern = "dd-MM-yyyy")
@Past(message = "Birth date must be in the past")
private LocalDate birthDate;
```

**Validaciones aplicadas:**
- `@NotBlank` para strings obligatorios (firstName, paternalSurname, gender, position)
- `@Size` para limitar longitud
- `@Min`/`@Max` para rango de edad (18-100)
- `@Pattern` para formato exacto de género (solo M o F)
- `@Past` para que la fecha de nacimiento sea en el pasado
- `@JsonFormat` para parsear la fecha en formato `dd-MM-yyyy`

#### `EmployeeResponseDTO.java` (Salida)

- Contiene los mismos campos + `id` y `createdAt`
- **No expone la entidad JPA directamente** al cliente → principio de encapsulación
- `@JsonFormat` formatea las fechas en la respuesta JSON

#### `ApiResponseDTO.java` (Wrapper Estándar)

```java
{
  "status": 200,
  "message": "Employees retrieved successfully",
  "timestamp": "2025-05-01T10:00:00",
  "data": [ ... ]   // Genérico <T>
}
```

- **Patrón Envelope**: Todas las respuestas tienen la misma estructura (`status`, `message`, `timestamp`, `data`).
- Métodos factory estáticos: `success()`, `created()`, `error()` → código limpio en el controller.
- `@JsonInclude(NON_NULL)` omite campos nulos del JSON.

---

### 4.4 Controller — `EmployeeController.java`

| Método | Endpoint | HTTP Status | Descripción |
|--------|----------|-------------|-------------|
| `GET` | `/employees` | 200 | Listar todos |
| `GET` | `/employees/{id}` | 200 / 404 | Buscar por ID |
| `POST` | `/employees` | 201 | Crear uno o más |
| `PUT` | `/employees/{id}` | 200 / 404 | Actualizar |
| `DELETE` | `/employees/{id}` | 200 / 404 | Eliminar |
| `GET` | `/employees/search?name=X` | 200 | Búsqueda parcial |

**Características clave:**
- `@Valid` activa las validaciones de Bean Validation en los DTOs de entrada.
- `@Valid @RequestBody List<@Valid EmployeeRequestDTO>` valida cada elemento de la lista individualmente.
- El controller **no contiene lógica de negocio** → solo delega al servicio y construye la respuesta HTTP.
- `logHeaders()` registra los headers `X-Request-Id` y `X-Correlation-Id` para trazabilidad.
- Documentado con anotaciones de **OpenAPI** (`@Operation`, `@ApiResponse`, `@Tag`).

---

### 4.5 Service — Interfaz + Implementación

#### `EmployeeService.java` (Contrato)

```java
public interface EmployeeService {
    List<EmployeeResponseDTO> getAllEmployees();
    EmployeeResponseDTO getEmployeeById(Long id);
    List<EmployeeResponseDTO> createEmployees(List<EmployeeRequestDTO> requestDTOs);
    EmployeeResponseDTO updateEmployee(Long id, EmployeeRequestDTO requestDTO);
    void deleteEmployee(Long id);
    List<EmployeeResponseDTO> searchByName(String name);
}
```

**¿Por qué usar una interfaz?**
- **Principio de Inversión de Dependencias (SOLID-D)**: El controller depende de la abstracción, no de la implementación concreta.
- Facilita el **mocking** en pruebas unitarias.
- Permite cambiar la implementación sin modificar el controller.

#### `EmployeeServiceImpl.java` (Implementación)

```java
@Transactional
public List<EmployeeResponseDTO> createEmployees(List<EmployeeRequestDTO> requestDTOs) {
    log.debug(EmployeeConstants.LOG_CREATE, requestDTOs.size());
    List<Employee> employees = requestDTOs.stream()
            .map(employeeMapper::toEntity)       // Programación funcional: method reference
            .toList();                           // Java 16+ idiomático
    List<Employee> saved = employeeRepository.saveAll(employees);
    return employeeMapper.toResponseDTOList(saved);
}
```

**Características:**
- `@Transactional` garantiza atomicidad (si falla un insert, se hace rollback de todos).
- `@Transactional(readOnly = true)` en queries de lectura optimiza rendimiento (no adquiere locks escritura).
- **Programación funcional**: Streams, lambdas y method references.
- Usa `findEmployeeOrThrow()` como helper privado para DRY (Don't Repeat Yourself).

---

### 4.6 Repository — `EmployeeRepository.java`

```java
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    @Query("SELECT e FROM Employee e WHERE " +
           "LOWER(e.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
           "LOWER(e.secondName) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
           "LOWER(e.paternalSurname) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
           "LOWER(e.maternalSurname) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Employee> findByNameContainingIgnoreCase(@Param("name") String name);
}
```

- **Spring Data JPA** genera automáticamente las implementaciones de `findAll()`, `findById()`, `save()`, `saveAll()`, `delete()`.
- La query custom busca de forma **parcial e insensible a mayúsculas** en los 4 campos de nombre.
- Usa **JPQL** (Java Persistence Query Language), no SQL nativo → portabilidad entre bases de datos.

---

### 4.7 Mapper — `EmployeeMapper.java` (MapStruct)

```java
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface EmployeeMapper {
    EmployeeResponseDTO toResponseDTO(Employee employee);
    List<EmployeeResponseDTO> toResponseDTOList(List<Employee> employees);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "active", defaultValue = "true")
    Employee toEntity(EmployeeRequestDTO requestDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntityFromDTO(EmployeeRequestDTO requestDTO, @MappingTarget Employee employee);
}
```

**¿Por qué MapStruct y no mapeo manual?**
- Genera código en tiempo de compilación (no reflexión en runtime → rendimiento).
- `componentModel = "spring"` lo registra como `@Component` para inyección de dependencias.
- `NullValuePropertyMappingStrategy.IGNORE` en `updateEntityFromDTO` permite **actualizaciones parciales** (PUT que solo envía algunos campos no sobreescribe los demás con null).

---

### 4.8 Excepciones — Manejo Centralizado

#### `EmployeeNotFoundException.java`
```java
@ResponseStatus(HttpStatus.NOT_FOUND)
public class EmployeeNotFoundException extends RuntimeException {
    public EmployeeNotFoundException(Long id) {
        super("Employee not found with id: " + id);
    }
}
```

#### `GlobalExceptionHandler.java`
```java
@RestControllerAdvice   // Intercepta excepciones de TODOS los controllers
public class GlobalExceptionHandler {
    // EmployeeNotFoundException     → 404
    // MethodArgumentNotValidException → 400 (validación fallida, retorna mapa de errores)
    // IllegalArgumentException       → 400
    // Exception (genérica)           → 500 con mensaje seguro
}
```

**Patrón**: El `@RestControllerAdvice` actúa como un **aspecto transversal** que intercepta cualquier excepción lanzada desde cualquier controller. Así se garantiza una estructura de error consistente en toda la API.

La excepción genérica (`Exception.class`) **no expone stacktraces al cliente** — retorna un mensaje genérico seguro.

---

### 4.9 Seguridad — `SecurityConfig.java`

```java
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .csrf().disable()                          // Desactivado (API stateless)
        .headers().frameOptions().disable()        // Para H2 console
        .sessionManagement()
            .sessionCreationPolicy(STATELESS)      // No almacena sesiones
        .authorizeRequests()
            .antMatchers(PUBLIC_ENDPOINTS).permitAll()  // Swagger, Actuator, H2
            .anyRequest().authenticated()              // Todo lo demás requiere auth
        .httpBasic();                              // HTTP Basic Authentication
    return http.build();
}
```

**Endpoints públicos** (sin auth): Swagger UI, API docs, H2 console, Actuator health/info.
**Todos los demás**: Requieren credenciales HTTP Basic (`admin` / `admin123`).

> Se usa `SecurityFilterChain` (bean-based) en vez del deprecated `WebSecurityConfigurerAdapter`, demostrando conocimiento de las APIs modernas de Spring Security 5.7+.

---

### 4.10 Configuración — `application.yml`

| Sección | Propósito |
|---------|-----------|
| `server.port` + `context-path` | Puerto 8080, base path `/api/v1` |
| `spring.datasource` | Conexión H2 (memory mode) |
| `spring.jpa` | Hibernate dialect, DDL auto, SQL logging |
| `spring.sql.init` | Carga automática de `data.sql` |
| `management` | Actuator: health, info, metrics |
| `springdoc` | Swagger UI path |
| `logging` | Niveles por paquete, patrón de consola y archivo |
| `app.security` | Credenciales de autenticación |

---

### 4.11 Constantes — `EmployeeConstants.java`

```java
public final class EmployeeConstants {
    private EmployeeConstants() { }  // Impide instanciación

    // Formatos de fecha
    public static final String DATE_FORMAT = "dd-MM-yyyy";
    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    // Mensajes de éxito/error/logs
    public static final String EMPLOYEES_RETRIEVED = "Employees retrieved successfully";
    // ...

    // Headers HTTP
    public static final String HEADER_REQUEST_ID = "X-Request-Id";
    public static final String HEADER_CORRELATION_ID = "X-Correlation-Id";
}
```

- Clase **final** con constructor privado → patrón Utility Class.
- **Todas las cadenas literales** están centralizadas aquí → si cambia un mensaje, se cambia en un solo lugar.

---

## 5. Testing Analítico

### Unit Tests (Mockito)

| Clase | Qué prueba | Mocks |
|-------|-----------|-------|
| `EmployeeControllerTest` | Endpoints REST vía MockMvc | `EmployeeService` |
| `EmployeeServiceImplTest` | Lógica de negocio | `EmployeeRepository`, `EmployeeMapper` |

### Integration Test (Spring Boot)

| Clase | Qué prueba | Base de Datos |
|-------|-----------|---------------|
| `EmployeeIntegrationTest` | Flujo completo E2E (CRUD + Security) | H2 real |

---

## 6. DevOps / CI-CD

### Dockerfile (Multi-stage)

```dockerfile
# Stage 1: Build con Maven
FROM maven:3.9.6-eclipse-temurin-17 AS builder
# ...copia pom.xml, cachea deps, compila

# Stage 2: Runtime ligero (Alpine JRE)
FROM eclipse-temurin:17-jre-alpine
# ...usuario no-root, healthcheck, entrypoint
```

- **Multi-stage** reduce el tamaño de la imagen final (solo JRE, no JDK+Maven).
- **Non-root user** (`appuser`) por seguridad.
- **HEALTHCHECK** integrado que consulta Actuator.

### Jenkinsfile

Pipeline de 6 stages:
1. **Checkout** — clona el repo
2. **Build** — `mvn clean compile`
3. **Unit Tests** — `mvn test` + JUnit + JaCoCo
4. **Package** — genera JAR
5. **Docker Build** — construye imagen
6. **Docker Push** — publica en registry (solo branch `main`)
7. **Deploy Dev** — `docker-compose up` (solo branch `develop`)

---

## 7. Principios SOLID Aplicados

| Principio | Aplicación en el proyecto |
|-----------|--------------------------|
| **S** — Single Responsibility | Cada clase tiene una sola responsabilidad (Controller=HTTP, Service=lógica, Repository=datos) |
| **O** — Open/Closed | `GlobalExceptionHandler` extiende el manejo de errores sin modificar controllers |
| **L** — Liskov Substitution | `EmployeeServiceImpl` puede sustituirse por cualquier implementación de `EmployeeService` |
| **I** — Interface Segregation | `EmployeeService` expone solo las operaciones necesarias |
| **D** — Dependency Inversion | Controller depende de `EmployeeService` (interfaz), no de `EmployeeServiceImpl` |

---

## 8. Flujo Completo de una Petición

```
1. Cliente envía: POST /api/v1/employees (JSON + Basic Auth)
2. SecurityFilterChain valida credenciales
3. EmployeeController recibe la petición
4. @Valid valida cada campo del EmployeeRequestDTO
5. Si falla → GlobalExceptionHandler retorna 400 con detalle de errores
6. Si pasa → EmployeeController delega a EmployeeService.createEmployees()
7. EmployeeServiceImpl mapea DTOs a Entities con EmployeeMapper
8. EmployeeRepository.saveAll() persiste en H2 vía Hibernate
9. EmployeeMapper convierte Entities guardadas a ResponseDTOs
10. EmployeeController envuelve en ApiResponseDTO con status 201
11. Response JSON regresa al cliente
```
