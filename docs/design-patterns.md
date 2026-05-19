# Паттерны проектирования в TripMate

## Часть 1: Где можно использовать паттерны в нашем проекте

### 1. Builder (Строитель) — для создания Trip

**Проблема:** При создании Trip нужно задавать много полей. Конструктор с множеством параметров неудобен.

**Решение:** Lombok `@Builder` автоматически генерирует паттерн Builder.

```java
// Было (телескопический конструктор):
Trip trip = new Trip();
trip.setTitle("Сочи");
trip.setDestination("Сочи");
trip.setDescription("Отдых");

// Стало с Builder:
Trip trip = Trip.builder()
    .title("Поездка в Сочи")
    .destination("Сочи")
    .description("Летний отдых на море")
    .build();
```

### 2. Strategy (Стратегия) — для уведомлений

**Проблема:** Разные способы уведомления участников (email, push, telegram).

**Решение:** Интерфейс NotificationStrategy с разными реализациями.

```java
public interface NotificationStrategy {
    void notify(User user, String message);
}

@Component
public class EmailNotification implements NotificationStrategy {
    public void notify(User user, String message) {
        // отправка email
    }
}

@Component
public class TelegramNotification implements NotificationStrategy {
    public void notify(User user, String message) {
        // отправка в Telegram
    }
}
```

### 3. Observer (Наблюдатель) — для обновлений поездки

**Проблема:** Когда Trip изменяется, все участники должны получить уведомление.

**Решение:** Spring Events — встроенная реализация паттерна Observer.

```java
// Событие
public class TripUpdatedEvent extends ApplicationEvent {
    private final Trip trip;
    public TripUpdatedEvent(Trip trip) {
        super(trip);
        this.trip = trip;
    }
}

// Публикация события
@Service
public class TripService {
    @Autowired
    private ApplicationEventPublisher eventPublisher;

    public Trip update(Trip trip) {
        Trip saved = repository.save(trip);
        eventPublisher.publishEvent(new TripUpdatedEvent(saved));
        return saved;
    }
}

// Слушатель
@Component
public class TripNotificationListener {
    @EventListener
    public void onTripUpdated(TripUpdatedEvent event) {
        // уведомить всех участников
    }
}
```

### 4. Repository (Репозиторий) — для доступа к данным

**Уже используется:** Spring Data JPA Repository — это реализация паттерна Repository.

```java
public interface TripRepository extends JpaRepository<Trip, Long> {
    List<Trip> findByDestination(String destination);
    List<Trip> findByParticipantsContaining(User user);
}
```

---

## Часть 2: Примеры паттернов на GitHub

### Пример 1: Singleton — МОЖНО ЗАМЕНИТЬ современными средствами

**Репозиторий:** https://github.com/iluwatar/java-design-patterns/tree/master/singleton

**Классический Singleton:**
```java
public class Database {
    private static Database instance;

    private Database() {}

    public static synchronized Database getInstance() {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }
}
```

**Почему можно заменить:**
- В Spring любой `@Service`, `@Component`, `@Repository` — это singleton по умолчанию
- Dependency Injection управляет жизненным циклом объектов
- Не нужен ручной контроль над единственным экземпляром

**Современная альтернатива (Spring):**
```java
@Service  // Spring сам создаст один экземпляр
public class DatabaseService {
    // бизнес-логика
}
```

**Вывод:** В современных приложениях с DI-контейнером (Spring, Guice) паттерн Singleton избыточен. Контейнер сам управляет скоупом бинов.

---

### Пример 2: Strategy — УМЕСТЕН и имеет право на существование

**Репозиторий:** https://github.com/spring-projects/spring-framework/blob/main/spring-web/src/main/java/org/springframework/http/converter/HttpMessageConverter.java

**Описание:** Spring использует паттерн Strategy для конвертации HTTP-сообщений.

**Интерфейс стратегии:**
```java
public interface HttpMessageConverter<T> {
    boolean canRead(Class<?> clazz, MediaType mediaType);
    boolean canWrite(Class<?> clazz, MediaType mediaType);
    T read(Class<? extends T> clazz, HttpInputMessage inputMessage);
    void write(T t, MediaType contentType, HttpOutputMessage outputMessage);
}
```

**Реализации:**
- `MappingJackson2HttpMessageConverter` — для JSON
- `StringHttpMessageConverter` — для текста
- `ByteArrayHttpMessageConverter` — для бинарных данных

**Почему паттерн уместен:**
1. **Открыт для расширения** — можно добавить новый конвертер без изменения существующего кода
2. **Взаимозаменяемость** — разные стратегии конвертации для разных типов данных
3. **Чистое разделение ответственности** — каждая стратегия делает одну вещь
4. **Нельзя заменить синтаксическим сахаром** — нужна реальная полиморфная диспетчеризация во время выполнения

**Использование:**
```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        converters.add(new MappingJackson2HttpMessageConverter());
        converters.add(new StringHttpMessageConverter());
        // Spring выберет нужную стратегию на основе Content-Type
    }
}
```

---

## Сводная таблица

| Паттерн | Где используем | Современная альтернатива |
|---------|---------------|-------------------------|
| Builder | Создание Trip | Lombok @Builder |
| Strategy | Уведомления | Интерфейс + реализации |
| Observer | Обновления поездки | Spring Events |
| Repository | Доступ к данным | Spring Data JPA |
| Singleton | ~~Глобальный доступ~~ | Spring @Service (scope singleton) |

---

## Выводы

1. **Паттерны не устарели**, но многие из них встроены в современные фреймворки
2. **Creational паттерны** (Singleton, Factory) часто заменяются DI-контейнерами
3. **Behavioral паттерны** (Strategy, Observer, Command) остаются актуальными
4. **Structural паттерны** (Adapter, Decorator, Proxy) используются в AOP и middleware

**Ключевой принцип:** Не использовать паттерн ради паттерна. Применять когда есть реальная проблема, которую паттерн решает.
