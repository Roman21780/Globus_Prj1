# Подробное руководство по основным вопросам Spring Boot

## 1. Что такое Spring Boot и чем он отличается от Spring Framework?

**Spring Boot** — это расширение Spring Framework, созданное для упрощения и ускорения разработки Spring-приложений.

### Основные отличия от Spring Framework:

**Spring Framework:**
- Требует обширной ручной конфигурации (XML или Java Config)
- Необходимо самостоятельно настраивать веб-серверы
- Требуется явное подключение множества зависимостей
- Больше времени на начальную настройку проекта

**Spring Boot:**
- Автоматическая конфигурация (Auto-Configuration) — Spring Boot анализирует classpath и автоматически настраивает компоненты
- Встроенные веб-серверы (Tomcat, Jetty, Undertow) — приложение запускается как standalone JAR
- Стартеры (Starters) — готовые наборы зависимостей для быстрого старта
- Production-ready функции (Actuator для мониторинга)
- Минимальная конфигурация — принцип "convention over configuration"

### Пример:
В Spring Framework для настройки веб-приложения нужно:
- Настроить DispatcherServlet
- Создать конфигурацию для ViewResolver
- Настроить веб-сервер (Tomcat/Jetty)
- Прописать множество XML или Java-конфигураций

В Spring Boot достаточно:
```java
@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

---

## 2. Как работает автоматическая конфигурация (Auto-Configuration)?

Автоконфигурация — это механизм Spring Boot, который автоматически настраивает компоненты на основе зависимостей в classpath.

### Принцип работы:

1. **Анализ classpath** — Spring Boot сканирует библиотеки в classpath
2. **Условная загрузка** — используются аннотации `@Conditional` для проверки условий
3. **Применение настроек** — если условия выполнены, создаются необходимые бины

### Основные аннотации:

- `@EnableAutoConfiguration` — включает автоконфигурацию
- `@ConditionalOnClass` — загружает бин, если класс присутствует
- `@ConditionalOnMissingBean` — создаёт бин, если аналогичный не существует
- `@ConditionalOnProperty` — загружает бин на основе свойства

### Пример:
Если в classpath есть `spring-boot-starter-web`, Spring Boot автоматически:
- Настроит встроенный Tomcat
- Создаст DispatcherServlet
- Настроит обработку JSON через Jackson

### Отключение автоконфигурации:
```java
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class Application { }
```

---

## 3. Что такое стартеры (starters) и как их использовать?

**Стартеры** — это готовые наборы зависимостей, упрощающие подключение функциональности.

### Популярные стартеры:

- `spring-boot-starter-web` — для веб-приложений (Spring MVC, Tomcat, JSON)
- `spring-boot-starter-data-jpa` — для работы с JPA и Hibernate
- `spring-boot-starter-security` — для безопасности
- `spring-boot-starter-test` — для тестирования
- `spring-boot-starter-actuator` — для мониторинга

### Преимущества:

- **Совместимость версий** — все зависимости протестированы вместе
- **Минимум настроек** — всё уже преднастроено
- **Быстрый старт** — одна зависимость вместо десятков

### Использование в Gradle:
```gradle
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
}
```

### Использование в Maven:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
```

---

## 4. Как создавать и управлять бинами (Bean lifecycle, Dependency Injection)?

**Бины** — это объекты, управляемые Spring контейнером.

### Способы создания бинов:

1. **Через аннотации на классах:**
```java
@Component
public class MyService { }

@Service  // для бизнес-логики
public class UserService { }

@Repository  // для работы с данными
public class UserRepository { }

@Controller  // для веб-контроллеров
public class HomeController { }
```

2. **Через конфигурационные методы:**
```java
@Configuration
public class AppConfig {
    @Bean
    public MyService myService() {
        return new MyService();
    }
}
```

### Внедрение зависимостей (Dependency Injection):

**Через конструктор (рекомендуется):**
```java
@Service
public class UserService {
    private final UserRepository repository;
    
    @Autowired  // можно опустить с Spring 4.3+
    public UserService(UserRepository repository) {
        this.repository = repository;
    }
}
```

**Через поле (не рекомендуется):**
```java
@Autowired
private UserRepository repository;
```

### Жизненный цикл бина:

1. **Создание (Instantiation)** — вызывается конструктор
2. **Внедрение зависимостей (Dependency Injection)** — заполняются поля
3. **Aware-интерфейсы** — BeanNameAware, ApplicationContextAware
4. **BeanPostProcessor.postProcessBeforeInitialization** — предварительная обработка
5. **Инициализация:**
   - `@PostConstruct`
   - `InitializingBean.afterPropertiesSet()`
   - Кастомный `init-method`
6. **BeanPostProcessor.postProcessAfterInitialization** — финальная обработка
7. **Готовность к использованию**
8. **Уничтожение:**
   - `@PreDestroy`
   - `DisposableBean.destroy()`
   - Кастомный `destroy-method`

### Пример с жизненным циклом:
```java
@Component
public class MyBean {
    
    @PostConstruct
    public void init() {
        System.out.println("Bean инициализирован");
    }
    
    @PreDestroy
    public void cleanup() {
        System.out.println("Bean уничтожается");
    }
}
```

---

## 5. Как настраиваются приложения через application.properties или application.yml?

Spring Boot использует эти файлы для централизованной конфигурации приложения.

### application.properties:
```properties
server.port=8080
spring.datasource.url=jdbc:mysql://localhost:3306/mydb
spring.datasource.username=root
spring.datasource.password=secret
spring.jpa.hibernate.ddl-auto=update
logging.level.root=INFO
```

### application.yml (более структурированный):
```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mydb
    username: root
    password: secret
  jpa:
    hibernate:
      ddl-auto: update

logging:
  level:
    root: INFO
```

### Внедрение значений в код:
```java
@Value("${server.port}")
private int serverPort;

@Value("${spring.datasource.url}")
private String dbUrl;
```

### Использование @ConfigurationProperties:
```java
@Configuration
@ConfigurationProperties(prefix = "app")
public class AppConfig {
    private String name;
    private String version;
    // геттеры и сеттеры
}
```

```yaml
app:
  name: MyApp
  version: 1.0.0
```

---

## 6. Что такое профили (Profiles) и как применять для разных сред?

**Профили** позволяют использовать разные конфигурации для различных окружений (dev, test, prod).

### Создание профилей:

**application-dev.yml:**
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:devdb
logging:
  level:
    root: DEBUG
```

**application-prod.yml:**
```yaml
spring:
  datasource:
    url: jdbc:mysql://prod-server:3306/proddb
logging:
  level:
    root: ERROR
```

### Активация профиля:

**В application.properties:**
```properties
spring.profiles.active=dev
```

**Через командную строку:**
```bash
java -jar app.jar --spring.profiles.active=prod
```

**Через переменную окружения:**
```bash
export SPRING_PROFILES_ACTIVE=prod
```

### Условные бины по профилю:
```java
@Configuration
@Profile("dev")
public class DevConfig {
    @Bean
    public DataSource devDataSource() {
        return new H2DataSource();
    }
}

@Configuration
@Profile("prod")
public class ProdConfig {
    @Bean
    public DataSource prodDataSource() {
        return new MySQLDataSource();
    }
}
```

---

## 7. Как использовать встроенные веб-серверы (Tomcat, Jetty)?

Spring Boot включает встроенные веб-серверы, что позволяет запускать приложение как standalone JAR.

### По умолчанию — Tomcat:
```gradle
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
}
```

### Переключение на Jetty:
```gradle
dependencies {
    implementation('org.springframework.boot:spring-boot-starter-web') {
        exclude group: 'org.springframework.boot', module: 'spring-boot-starter-tomcat'
    }
    implementation 'org.springframework.boot:spring-boot-starter-jetty'
}
```

### Переключение на Undertow:
```gradle
dependencies {
    implementation('org.springframework.boot:spring-boot-starter-web') {
        exclude group: 'org.springframework.boot', module: 'spring-boot-starter-tomcat'
    }
    implementation 'org.springframework.boot:spring-boot-starter-undertow'
}
```

### Настройка сервера:
```yaml
server:
  port: 9090
  servlet:
    context-path: /api
  tomcat:
    max-threads: 200
    connection-timeout: 5s
```

### Программная настройка:
```java
@Bean
public WebServerFactoryCustomizer<TomcatServletWebServerFactory> customizer() {
    return factory -> {
        factory.setPort(9090);
        factory.setContextPath("/api");
    };
}
```

---

## 8. Что такое Spring Boot Actuator и как он помогает мониторингу?

**Spring Boot Actuator** — модуль для мониторинга и управления приложением в продакшене.

### Подключение:
```gradle
implementation 'org.springframework.boot:spring-boot-starter-actuator'
```

### Основные эндпоинты:

| Эндпоинт | Описание |
|----------|----------|
| `/actuator/health` | Статус приложения (UP/DOWN) |
| `/actuator/info` | Информация о приложении |
| `/actuator/metrics` | Метрики производительности |
| `/actuator/env` | Переменные окружения |
| `/actuator/loggers` | Управление логированием |
| `/actuator/beans` | Список всех Spring бинов |
| `/actuator/httptrace` | HTTP запросы |

### Настройка доступа:
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: always
```

### Кастомные метрики:
```java
@Service
public class MyService {
    private final Counter counter;
    
    public MyService(MeterRegistry registry) {
        this.counter = registry.counter("my.custom.metric");
    }
    
    public void doSomething() {
        counter.increment();
    }
}
```

### Интеграция с Prometheus:
```gradle
implementation 'io.micrometer:micrometer-registry-prometheus'
```

```yaml
management:
  metrics:
    export:
      prometheus:
        enabled: true
```

---

## 9. Как реализовать обработку ошибок и логирование?

### Обработка ошибок:

**Глобальная обработка через @ControllerAdvice:**
```java
@ControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        ErrorResponse error = new ErrorResponse(404, ex.getMessage());
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        ErrorResponse error = new ErrorResponse(500, "Internal Server Error");
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
```

**Кастомные исключения:**
```java
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
```

### Логирование:

**Используя SLF4J + Logback (по умолчанию):**
```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    
    public void createUser(User user) {
        log.info("Creating user: {}", user.getName());
        try {
            // логика
            log.debug("User created successfully");
        } catch (Exception e) {
            log.error("Error creating user", e);
        }
    }
}
```

**Настройка уровней логирования:**
```yaml
logging:
  level:
    root: INFO
    com.myapp: DEBUG
    org.springframework.web: WARN
  file:
    name: app.log
    path: /var/logs
```

**Использование Lombok:**
```java
@Slf4j
@Service
public class UserService {
    public void createUser(User user) {
        log.info("Creating user: {}", user.getName());
    }
}
```

---

## 10. Как создавать REST API с помощью Spring MVC и контроллеров?

### Основной контроллер:
```java
@RestController
@RequestMapping("/api/users")
public class UserController {
    
    private final UserService userService;
    
    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    @GetMapping
    public List<User> getAllUsers() {
        return userService.findAll();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return userService.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody @Valid User user) {
        User created = userService.save(user);
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, 
                                          @RequestBody @Valid User user) {
        return userService.update(id, user)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
```

### Валидация:
```java
public class User {
    @NotNull
    @Size(min = 2, max = 50)
    private String name;
    
    @Email
    private String email;
    
    @Min(18)
    private Integer age;
}
```

### Параметры запроса:
```java
@GetMapping("/search")
public List<User> searchUsers(
    @RequestParam(required = false) String name,
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "10") int size) {
    return userService.search(name, page, size);
}
```

---

## 11. Как работать с базами данных через Spring Data JPA?

### Подключение зависимостей:
```gradle
implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
runtimeOnly 'com.h2database:h2'  // или MySQL, PostgreSQL
```

### Создание сущности:
```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    private String name;
    
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Order> orders;
    
    // конструкторы, геттеры, сеттеры
}
```

### Создание репозитория:
```java
public interface UserRepository extends JpaRepository<User, Long> {
    
    // Методы по имени (Query Methods)
    Optional<User> findByEmail(String email);
    List<User> findByNameContaining(String name);
    
    // Кастомные запросы
    @Query("SELECT u FROM User u WHERE u.age > :age")
    List<User> findUsersOlderThan(@Param("age") int age);
    
    @Query(value = "SELECT * FROM users WHERE status = ?1", nativeQuery = true)
    List<User> findByStatusNative(String status);
}
```

### Использование в сервисе:
```java
@Service
public class UserService {
    private final UserRepository repository;
    
    @Autowired
    public UserService(UserRepository repository) {
        this.repository = repository;
    }
    
    public List<User> findAll() {
        return repository.findAll();
    }
    
    public Optional<User> findById(Long id) {
        return repository.findById(id);
    }
    
    public User save(User user) {
        return repository.save(user);
    }
}
```

### Настройка БД:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mydb
    username: root
    password: secret
  jpa:
    hibernate:
      ddl-auto: update  # create, create-drop, validate, none
    show-sql: true
    properties:
      hibernate:
        format_sql: true
```

---

## 12. Как применять безопасность через Spring Security?

### Подключение:
```gradle
implementation 'org.springframework.boot:spring-boot-starter-security'
```

### Базовая конфигурация:
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/public/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .permitAll()
            )
            .logout(logout -> logout
                .permitAll()
            );
        return http.build();
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

### Аутентификация через БД:
```java
@Service
public class CustomUserDetailsService implements UserDetailsService {
    
    private final UserRepository userRepository;
    
    @Override
    public UserDetails loadUserByUsername(String username) {
        User user = userRepository.findByEmail(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        
        return org.springframework.security.core.userdetails.User
            .withUsername(user.getEmail())
            .password(user.getPassword())
            .roles(user.getRole())
            .build();
    }
}
```

### JWT аутентификация:
```java
@Component
public class JwtTokenProvider {
    
    public String createToken(String username, List<String> roles) {
        Claims claims = Jwts.claims().setSubject(username);
        claims.put("roles", roles);
        
        Date now = new Date();
        Date validity = new Date(now.getTime() + 3600000); // 1 час
        
        return Jwts.builder()
            .setClaims(claims)
            .setIssuedAt(now)
            .setExpiration(validity)
            .signWith(SignatureAlgorithm.HS256, "secretKey")
            .compact();
    }
}
```

---

## 13. Как запускать и планировать задачи с помощью @Scheduled?

### Включение планировщика:
```java
@SpringBootApplication
@EnableScheduling
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

### Примеры использования:
```java
@Component
public class ScheduledTasks {
    
    // Каждые 5 секунд
    @Scheduled(fixedRate = 5000)
    public void fixedRateTask() {
        System.out.println("Fixed rate task: " + new Date());
    }
    
    // Через 5 секунд после завершения предыдущего выполнения
    @Scheduled(fixedDelay = 5000)
    public void fixedDelayTask() {
        System.out.println("Fixed delay task: " + new Date());
    }
    
    // Cron выражение: каждый день в 10:00
    @Scheduled(cron = "0 0 10 * * ?")
    public void cronTask() {
        System.out.println("Cron task: " + new Date());
    }
    
    // С начальной задержкой 10 секунд, затем каждые 5 секунд
    @Scheduled(initialDelay = 10000, fixedRate = 5000)
    public void taskWithInitialDelay() {
        System.out.println("Task with initial delay: " + new Date());
    }
}
```

### Примеры cron выражений:
```
0 0 12 * * ?        - каждый день в 12:00
0 15 10 * * ?       - каждый день в 10:15
0 0/5 * * * ?       - каждые 5 минут
0 0 0 1 * ?         - 1-го числа каждого месяца в 00:00
0 0 8-10 * * ?      - каждый час с 8 до 10 утра
```

---

## 14. Как писать тесты для Spring Boot приложений?

### Зависимости:
```gradle
testImplementation 'org.springframework.boot:spring-boot-starter-test'
```

### Юнит-тесты:
```java
@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    
    @Mock
    private UserRepository repository;
    
    @InjectMocks
    private UserService service;
    
    @Test
    void testFindById() {
        User user = new User(1L, "test@example.com");
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        
        Optional<User> found = service.findById(1L);
        
        assertTrue(found.isPresent());
        assertEquals("test@example.com", found.get().getEmail());
    }
}
```

### Интеграционные тесты:
```java
@SpringBootTest
@AutoConfigureMockMvc
public class UserControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void testGetAllUsers() throws Exception {
        mockMvc.perform(get("/api/users"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$", hasSize(greaterThan(0))));
    }
    
    @Test
    void testCreateUser() throws Exception {
        String userJson = "{\"name\":\"John\",\"email\":\"john@example.com\"}";
        
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(userJson))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("John"));
    }
}
```

### Тесты с БД:
```java
@DataJpaTest
public class UserRepositoryTest {
    
    @Autowired
    private UserRepository repository;
    
    @Test
    void testSaveAndFind() {
        User user = new User("test@example.com", "Test User");
        repository.save(user);
        
        Optional<User> found = repository.findByEmail("test@example.com");
        
        assertTrue(found.isPresent());
        assertEquals("Test User", found.get().getName());
    }
}
```

---

## 15. Как управлять конфигурацией и секретами в приложении?

### Использование переменных окружения:
```yaml
spring:
  datasource:
    url: ${DB_URL:jdbc:h2:mem:testdb}
    username: ${DB_USER:sa}
    password: ${DB_PASSWORD:}
```

### Внешние конфигурационные файлы:
```bash
java -jar app.jar --spring.config.location=/etc/config/application.yml
```

### Spring Cloud Config Server:
```gradle
implementation 'org.springframework.cloud:spring-cloud-starter-config'
```

```yaml
spring:
  cloud:
    config:
      uri: http://config-server:8888
      name: myapp
      profile: prod
```

### Использование Vault для секретов:
```gradle
implementation 'org.springframework.cloud:spring-cloud-starter-vault-config'
```

```yaml
spring:
  cloud:
    vault:
      host: localhost
      port: 8200
      scheme: http
      authentication: TOKEN
      token: ${VAULT_TOKEN}
```

### Шифрование свойств:
```yaml
spring:
  datasource:
    password: '{cipher}AQA1B2C3...'
```

### Использование @ConfigurationProperties:
```java
@Configuration
@ConfigurationProperties(prefix = "app.security")
public class SecurityProperties {
    private String jwtSecret;
    private long jwtExpiration;
    
    // геттеры и сеттеры
}
```

```yaml
app:
  security:
    jwt-secret: ${JWT_SECRET}
    jwt-expiration: 3600000
```

### Best practices:
- Никогда не коммитьте секреты в Git
- Используйте переменные окружения для чувствительных данных
- Применяйте Spring Cloud Config или Vault для централизованного управления
- Разделяйте конфигурации по профилям
- Используйте шифрование для критичных данных

---

Это подробное руководство охватывает основные концепции Spring Boot, необходимые для разработки современных Java-приложений.
