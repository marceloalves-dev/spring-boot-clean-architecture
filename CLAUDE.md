# Spring Boot Project — Claude Code Context

## Stack

- **Java 17+** (records, sealed classes, pattern matching)
- **Spring Boot 3.x**
- **Spring Data JPA** + Hibernate
- **Spring Security** (JWT)
- **PostgreSQL** + **Flyway** (migrations)
- **Maven** multi-module
- **JUnit 5** + **Mockito** + **Testcontainers**

## Architecture — Clean Architecture (4 módulos Maven)

```
project-root/
├── pom.xml                        # parent pom — gerencia dependências dos módulos
│
├── domain/                        # zero dependências externas (nem Spring)
│   └── src/main/java/com/example/domain/
│       ├── entity/                # Entidades de domínio (POJO puro, sem @Entity JPA)
│       ├── valueobject/           # Value objects imutáveis (records)
│       ├── repository/            # Interfaces de repositório (contratos)
│       ├── service/               # Domain services (regra de negócio pura)
│       └── exception/             # Exceções de domínio (DomainException, etc.)
│
├── application/                   # Depende de: domain
│   └── src/main/java/com/example/application/
│       ├── usecase/               # Um arquivo por use case (CreateProduct, FindProduct...)
│       ├── port/
│       │   ├── in/                # Input ports — interfaces que a API chama
│       │   └── out/               # Output ports — interfaces que Infra implementa
│       └── dto/                   # Command/Query objects (records)
│
├── infrastructure/                # Depende de: domain, application
│   └── src/main/java/com/example/infrastructure/
│       ├── persistence/
│       │   ├── entity/            # Entidades JPA (@Entity) — mapeadas do domínio
│       │   ├── repository/        # Implementações JPA dos repositórios do domínio
│       │   └── mapper/            # Domínio ↔ JPA entity
│       ├── security/              # Filtros JWT, UserDetailsService
│       ├── config/                # Beans de infra (DataSource, etc.)
│       └── migration/             # Flyway — resources em db/migration/
│
└── api/                           # Depende de: application (nunca domain ou infra diretamente)
    └── src/main/java/com/example/api/
        ├── controller/            # @RestController — chama input ports
        ├── dto/                   # Request/Response records HTTP
        ├── mapper/                # DTO HTTP ↔ Command/Query da application
        ├── exception/             # @RestControllerAdvice — mapeia exceções de domínio
        └── config/                # SecurityConfig, SwaggerConfig, etc.
```

### Regra de dependência

```
api → application → domain
infrastructure → application → domain
```

- `domain` não conhece ninguém
- `application` só conhece `domain`
- `infrastructure` implementa as interfaces definidas em `application/port/out/`
- `api` chama as interfaces definidas em `application/port/in/`

### Equivalência com .NET Clean Arch

| .NET | Java/Spring |
|---|---|
| `Domain` project | módulo `domain` |
| `Application` project | módulo `application` |
| `Infrastructure` project | módulo `infrastructure` |
| `WebApi` project | módulo `api` |
| `IRepository<T>` em Application | interface em `application/port/out/` |
| `IUseCase` / `ICommandHandler` | interface em `application/port/in/` |
| `MediatR` handler | classe `*UseCase` em `application/usecase/` |

## Conventions

### Domain entity (puro, sem JPA)
```java
// domain/entity/Product.java
public class Product {
    private final ProductId id;
    private String name;
    private Money price;

    public static Product create(String name, Money price) {
        if (name == null || name.isBlank()) throw new DomainException("Name is required");
        return new Product(ProductId.generate(), name, price);
    }
    // getters, comportamentos de domínio
}
```

### Output port (contrato definido em application)
```java
// application/port/out/ProductRepository.java
public interface ProductRepository {
    Optional<Product> findById(ProductId id);
    Product save(Product product);
}
```

### Input port
```java
// application/port/in/CreateProductUseCase.java
public interface CreateProductUseCase {
    ProductResult execute(CreateProductCommand command);
}
```

### Use case (application)
```java
// application/usecase/CreateProductUseCaseImpl.java
@Component
@RequiredArgsConstructor
public class CreateProductUseCaseImpl implements CreateProductUseCase {

    private final ProductRepository repository; // porta de saída — injetada pela infra

    @Override
    @Transactional
    public ProductResult execute(CreateProductCommand command) {
        var product = Product.create(command.name(), command.price());
        return ProductResult.from(repository.save(product));
    }
}
```

### JPA entity (infrastructure)
```java
// infrastructure/persistence/entity/ProductJpaEntity.java
@Entity
@Table(name = "products")
public class ProductJpaEntity {
    @Id UUID id;
    String name;
    BigDecimal price;
    // sem lógica de domínio aqui
}
```

### Repositório JPA implementando a porta
```java
// infrastructure/persistence/repository/ProductRepositoryImpl.java
@Repository
@RequiredArgsConstructor
public class ProductRepositoryImpl implements ProductRepository {

    private final ProductJpaRepository jpa; // Spring Data JPA
    private final ProductPersistenceMapper mapper;

    @Override
    public Optional<Product> findById(ProductId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public Product save(Product product) {
        return mapper.toDomain(jpa.save(mapper.toJpa(product)));
    }
}
```

### Controller (api)
```java
// api/controller/ProductController.java
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final CreateProductUseCase createProduct;
    private final FindProductUseCase findProduct;
    private final ProductHttpMapper mapper;

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProductRequest req) {
        var result = createProduct.execute(mapper.toCommand(req));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(mapper.toResponse(findProduct.execute(new FindProductQuery(id))));
    }
}
```

### Exception handling (api)
```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DomainException.class)
    public ProblemDetail handleDomain(DomainException ex) {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
        problem.setTitle("Domain Rule Violation");
        return problem;
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException ex) {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Resource Not Found");
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        var problem = ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_ENTITY);
        problem.setTitle("Validation Error");
        problem.setProperty("errors", ex.getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .toList());
        return problem;
    }
}
```

### Flyway Migrations
Arquivos em `infrastructure/src/main/resources/db/migration/`:
- Nomenclatura: `V{versão}__{descrição}.sql`
- Exemplo: `V1__create_products_table.sql`
- **Nunca editar** uma migration já aplicada em produção — criar nova

## .NET → Spring Mapping (referência rápida)

| .NET / ASP.NET Core | Spring Boot / Java |
|---|---|
| `Program.cs` + `builder.Services` | `@SpringBootApplication` + `@Configuration` |
| `IConfiguration` / `appsettings.json` | `@Value` / `application.yml` |
| `[ApiController]` + `ControllerBase` | `@RestController` |
| `IActionResult` / `ActionResult<T>` | `ResponseEntity<T>` |
| `AddScoped` / `AddTransient` / `AddSingleton` | `@Scope("prototype")` / `@Component` (singleton default) |
| `[FromBody]` / `[FromRoute]` | `@RequestBody` / `@PathVariable` |
| `DataAnnotations` / `FluentValidation` | `Bean Validation` (`@Valid`, `@NotBlank`, etc.) |
| `IExceptionHandler` middleware | `@RestControllerAdvice` |
| `ProblemDetails` | `ProblemDetail` (Spring 6+, built-in) |
| `EF Core Migrations` | `Flyway` |
| `DbContext` / `DbSet<T>` | `JpaRepository<T, ID>` (só na infra) |
| `LINQ` | `JPQL` / `Spring Data Specifications` |
| `[Authorize(Roles="Admin")]` | `@PreAuthorize("hasRole('ADMIN')")` |
| `UseAuthentication` middleware | `SecurityFilterChain` bean |
| `JwtBearerHandler` | `OncePerRequestFilter` customizado |
| `MediatR` | Use cases como `@Component` com interface própria |
| `Moq` | `Mockito` |
| `WebApplicationFactory<T>` | `@SpringBootTest` + `MockMvc` |
| `xUnit` / `[Fact]` / `[Theory]` | `JUnit 5` / `@Test` / `@ParameterizedTest` |

## Testing Patterns

### Unit test — domain (sem Spring)
```java
class ProductTest {

    @Test
    void create_shouldThrow_whenNameIsBlank() {
        assertThatThrownBy(() -> Product.create("", Money.of(100)))
                .isInstanceOf(DomainException.class);
    }
}
```

### Unit test — use case (Mockito, sem Spring)
```java
@ExtendWith(MockitoExtension.class)
class CreateProductUseCaseTest {

    @Mock ProductRepository repository;
    @InjectMocks CreateProductUseCaseImpl useCase;

    @Test
    void execute_shouldPersistAndReturnResult() {
        var command = new CreateProductCommand("Notebook", Money.of(4999));
        given(repository.save(any())).willAnswer(inv -> inv.getArgument(0));

        var result = useCase.execute(command);

        assertThat(result.name()).isEqualTo("Notebook");
        verify(repository).save(any());
    }
}
```

### Integration test — api (Testcontainers)
```java
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ProductControllerIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired MockMvc mockMvc;

    @Test
    void createProduct_shouldReturn201() throws Exception {
        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name": "Notebook", "price": 4999.99}
                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists());
    }
}
```

## Code Style Rules

- `domain` não importa nada do Spring — se ver `@Component` em `domain/`, está errado
- `application` pode usar `@Component`, `@Transactional` — mas nunca JPA, HTTP ou Security
- `infrastructure` implementa portas — nomes seguem o padrão `*RepositoryImpl`, `*AdapterImpl`
- `api` só conhece ports de entrada (`application/port/in/`) — nunca chama use case impl diretamente
- DTOs HTTP ficam em `api/dto/`, commands/queries ficam em `application/dto/` — não misturar
- Usar `@RequiredArgsConstructor` + campos `final` — nunca `@Autowired` em campo
- `@Transactional(readOnly = true)` na classe do use case, sobrescrever nos métodos de escrita
- Mappers como `@Component` por camada: `ProductPersistenceMapper` (infra), `ProductHttpMapper` (api)

## Common Pitfalls

- **LazyInitializationException**: entidades JPA lazy por default — `@Transactional` no use case resolve; alternativamente `@EntityGraph` no repositório JPA
- **N+1 queries**: `JOIN FETCH` no JPQL ou `@EntityGraph` — nunca deixar coleção carregar implicitamente
- **`@Transactional` em métodos privados não funciona** — Spring AOP exige chamada externa ao bean
- **Circular dependency entre módulos**: se `infrastructure` precisar de algo de `api`, a arquitetura está errada — revisar as portas
- **Vazar entidade JPA para fora da infra**: mapper deve converter para domínio antes de retornar — jamais retornar `ProductJpaEntity` de um repositório
- **SecurityFilterChain**: ordem dos filtros importa. CSRF desabilitado por default em APIs stateless com JWT

## Build & Run

```bash
# Build de todos os módulos
mvn clean package -DskipTests

# Rodar (a partir do módulo api ou de um módulo boot separado)
mvn spring-boot:run -pl api

# Testes unitários (rápidos, sem Spring)
mvn test

# Testes de integração
mvn verify -P integration-tests
```
