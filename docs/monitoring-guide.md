# Руководство по мониторингу TripMate

## Обзор стека

| Компонент | Назначение | URL |
|-----------|-----------|-----|
| Prometheus | Сбор метрик | http://localhost:9090 |
| Grafana | Визуализация метрик | http://localhost:3000 |
| GlitchTip | Сбор ошибок (Sentry-совместимый) | http://localhost:8000 |

## Быстрый старт

### 1. Запуск мониторинга

```bash
# Запустить все сервисы
docker-compose up -d

# Проверить статус
docker-compose ps
```

### 2. Запуск Spring Boot приложения

```bash
cd tripmate-backend
./mvnw spring-boot:run
```

### 3. Доступ к сервисам

- **Grafana**: http://localhost:3000 (admin / admin)
- **Prometheus**: http://localhost:9090
- **GlitchTip**: http://localhost:8000
- **Метрики приложения**: http://localhost:8080/actuator/prometheus

---

## Метрики (Prometheus + Grafana)

### Доступные метрики

| Метрика | Описание |
|---------|----------|
| `http_server_requests_seconds_count` | Количество HTTP запросов |
| `http_server_requests_seconds_sum` | Суммарное время ответов |
| `jvm_memory_used_bytes` | Использование памяти JVM |
| `jvm_threads_live_threads` | Количество активных потоков |
| `process_cpu_usage` | Загрузка CPU |

### Дашборд Grafana

При запуске автоматически создаётся дашборд **"TripMate Dashboard"** с панелями:

1. **RPS** — запросов в секунду
2. **Latency** — среднее время ответа
3. **HTTP Requests Over Time** — график запросов
4. **JVM Heap Memory** — использование памяти
5. **Application Status** — статус приложения (UP/DOWN)
6. **Response Time Percentiles** — p95 и p99 время ответа

### Полезные PromQL запросы

```promql
# RPS (requests per second)
rate(http_server_requests_seconds_count[1m])

# Среднее время ответа
rate(http_server_requests_seconds_sum[1m]) / rate(http_server_requests_seconds_count[1m])

# 95-й перцентиль времени ответа
histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m]))

# Количество ошибок (5xx)
sum(rate(http_server_requests_seconds_count{status=~"5.."}[1m]))
```

---

## Сбор ошибок (GlitchTip)

GlitchTip — open-source альтернатива Sentry, полностью совместимая с Sentry SDK.

### Первоначальная настройка GlitchTip

1. Откройте http://localhost:8000
2. Создайте аккаунт администратора
3. Создайте организацию и проект (Java)
4. Скопируйте DSN проекта

### Подключение к Spring Boot 3.x

> **Примечание:** Sentry Spring Boot Starter пока не совместим с Spring Boot 4.0.
> Для Spring Boot 3.x добавьте в pom.xml:

```xml
<dependency>
    <groupId>io.sentry</groupId>
    <artifactId>sentry-spring-boot-starter-jakarta</artifactId>
    <version>7.6.0</version>
</dependency>
```

И в `application.properties`:
```properties
sentry.dsn=http://your-key@localhost:8000/1
```

### Альтернатива: Ручная интеграция (для Spring Boot 4.0)

Создайте GlobalExceptionHandler:

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception e) {
        // Логируем ошибку (можно отправлять в GlitchTip через REST API)
        log.error("Unhandled exception: {}", e.getMessage(), e);
        return ResponseEntity.status(500).body("Internal Server Error");
    }
}
```

### Тестирование

Создайте эндпоинт для тестирования:

```java
@GetMapping("/test-error")
public void testError() {
    throw new RuntimeException("Test error!");
}
```

Вызовите: `curl http://localhost:8080/api/trips/test-error`

---

## Архитектура

```
┌─────────────────┐     ┌─────────────────┐
│  Spring Boot    │────▶│   Prometheus    │
│  (TripMate)     │     │   :9090         │
│  :8080          │     └────────┬────────┘
└────────┬────────┘              │
         │                       ▼
         │              ┌─────────────────┐
         │              │    Grafana      │
         │              │    :3000        │
         │              └─────────────────┘
         │
         ▼
┌─────────────────┐
│   GlitchTip     │
│   :8000         │
└─────────────────┘
```

---

## Остановка сервисов

```bash
# Остановить все
docker-compose down

# Остановить и удалить данные
docker-compose down -v
```
