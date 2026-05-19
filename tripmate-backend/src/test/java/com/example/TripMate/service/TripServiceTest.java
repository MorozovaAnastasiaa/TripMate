package com.example.TripMate.service;

import com.example.TripMate.model.Trip;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit-тесты для TripService.
 * Проверяем базовые операции: создание, поиск, удаление.
 */
class TripServiceTest {

    private TripService tripService;

    @BeforeEach
    void setUp() {
        // Перед каждым тестом создаём новый сервис (чистое состояние)
        tripService = new TripService();
    }

    @Test
    void createTrip_shouldAssignIdAndSave() {
        // Arrange (подготовка)
        Trip trip = new Trip();
        trip.setTitle("Поездка в Сочи");
        trip.setDestination("Сочи");

        // Act (действие)
        Trip created = tripService.create(trip);

        // Assert (проверка)
        assertNotNull(created.getId(), "Id должен быть присвоен");
        assertEquals("Поездка в Сочи", created.getTitle());
    }

    @Test
    void findById_shouldReturnTrip_whenExists() {
        // Arrange
        Trip trip = new Trip();
        trip.setTitle("Москва");
        Trip created = tripService.create(trip);

        // Act
        Optional<Trip> found = tripService.findById(created.getId());

        // Assert
        assertTrue(found.isPresent(), "Поездка должна быть найдена");
        assertEquals("Москва", found.get().getTitle());
    }

    @Test
    void findById_shouldReturnEmpty_whenNotExists() {
        // Act
        Optional<Trip> found = tripService.findById(999L);

        // Assert
        assertTrue(found.isEmpty(), "Должен вернуть пустой Optional");
    }

    @Test
    void delete_shouldRemoveTrip() {
        // Arrange
        Trip trip = new Trip();
        trip.setTitle("Удаляемая поездка");
        Trip created = tripService.create(trip);

        // Act
        boolean deleted = tripService.delete(created.getId());

        // Assert
        assertTrue(deleted, "Удаление должно вернуть true");
        assertTrue(tripService.findById(created.getId()).isEmpty(),
                "После удаления поездка не должна находиться");
    }
}
