package com.example.TripMate.controller;

import com.example.TripMate.model.Trip;
import com.example.TripMate.service.TripService;
import io.sentry.Sentry;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST контроллер для управления поездками.
 *
 * Эндпоинты:
 * - GET  /api/trips      — получить все поездки
 * - GET  /api/trips/{id} — получить одну поездку
 * - POST /api/trips      — создать поездку
 * - DELETE /api/trips/{id} — удалить поездку
 */
@RestController
@RequestMapping("/api/trips")
public class TripController {

    private final TripService tripService;

    // Spring автоматически подставит TripService (constructor injection)
    public TripController(TripService tripService) {
        this.tripService = tripService;
    }

    /**
     * Получить список всех поездок
     */
    @GetMapping
    public List<Trip> getAllTrips() {
        return tripService.findAll();
    }

    /**
     * Получить поездку по id
     */
    @GetMapping("/{id}")
    public ResponseEntity<Trip> getTripById(@PathVariable Long id) {
        return tripService.findById(id)
                .map(ResponseEntity::ok)  // Если нашли — вернуть 200 OK
                .orElse(ResponseEntity.notFound().build());  // Иначе 404
    }

    /**
     * Создать новую поездку
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)  // Вернёт статус 201 Created
    public Trip createTrip(@RequestBody Trip trip) {
        return tripService.create(trip);
    }

    /**
     * Удалить поездку
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTrip(@PathVariable Long id) {
        if (tripService.delete(id)) {
            return ResponseEntity.noContent().build();  // 204 No Content
        }
        return ResponseEntity.notFound().build();  // 404 Not Found
    }

    /**
     * Тестовый endpoint для проверки GlitchTip
     */
    @GetMapping("/error")
    public String testError() {
        Sentry.init(options -> {
            options.setDsn("http://68a4b9f6c66c455982d16066dc370075@localhost:8000/1");
        });

        try {
            throw new RuntimeException("Test error for GlitchTip!");
        } catch (Exception e) {
            Sentry.captureException(e);
            return "Error sent to GlitchTip: " + e.getMessage();
        }
    }
}
