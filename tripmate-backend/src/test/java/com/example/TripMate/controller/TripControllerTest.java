package com.example.TripMate.controller;

import com.example.TripMate.model.Trip;
import com.example.TripMate.service.TripService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit-тесты для TripController.
 * Тестируем контроллер изолированно, без запуска Spring контекста.
 */
class TripControllerTest {

    private TripController tripController;
    private TripService tripService;

    private Trip testTrip;

    @BeforeEach
    void setUp() {
        // Создаём mock сервиса
        tripService = mock(TripService.class);
        tripController = new TripController(tripService);

        // Подготавливаем тестовые данные
        testTrip = new Trip();
        testTrip.setId(1L);
        testTrip.setTitle("Поездка в Сочи");
        testTrip.setDestination("Сочи");
        testTrip.setDescription("Летний отдых на море");
    }

    @Test
    @DisplayName("getAllTrips() — должен вернуть список всех поездок")
    void getAllTrips_ReturnsListOfTrips() {
        // Arrange
        Trip trip2 = new Trip();
        trip2.setId(2L);
        trip2.setTitle("Поездка в Москву");

        when(tripService.findAll()).thenReturn(Arrays.asList(testTrip, trip2));

        // Act
        List<Trip> result = tripController.getAllTrips();

        // Assert
        assertEquals(2, result.size());
        assertEquals("Поездка в Сочи", result.get(0).getTitle());
        assertEquals("Поездка в Москву", result.get(1).getTitle());
    }

    @Test
    @DisplayName("getTripById() — должен вернуть поездку по id")
    void getTripById_WhenExists_ReturnsTrip() {
        // Arrange
        when(tripService.findById(1L)).thenReturn(Optional.of(testTrip));

        // Act
        ResponseEntity<Trip> response = tripController.getTripById(1L);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Поездка в Сочи", response.getBody().getTitle());
    }

    @Test
    @DisplayName("getTripById() — должен вернуть 404 если поездка не найдена")
    void getTripById_WhenNotExists_Returns404() {
        // Arrange
        when(tripService.findById(999L)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Trip> response = tripController.getTripById(999L);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    @DisplayName("createTrip() — должен создать новую поездку")
    void createTrip_ReturnsCreatedTrip() {
        // Arrange
        Trip newTrip = new Trip();
        newTrip.setTitle("Новая поездка");
        newTrip.setDestination("Казань");

        Trip savedTrip = new Trip();
        savedTrip.setId(3L);
        savedTrip.setTitle("Новая поездка");
        savedTrip.setDestination("Казань");

        when(tripService.create(any(Trip.class))).thenReturn(savedTrip);

        // Act
        Trip result = tripController.createTrip(newTrip);

        // Assert
        assertEquals(3L, result.getId());
        assertEquals("Новая поездка", result.getTitle());
        verify(tripService).create(newTrip);
    }

    @Test
    @DisplayName("deleteTrip() — должен удалить существующую поездку")
    void deleteTrip_WhenExists_Returns204() {
        // Arrange
        when(tripService.delete(1L)).thenReturn(true);

        // Act
        ResponseEntity<Void> response = tripController.deleteTrip(1L);

        // Assert
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(tripService).delete(1L);
    }
}
