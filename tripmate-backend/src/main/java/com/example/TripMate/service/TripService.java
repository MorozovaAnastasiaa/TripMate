package com.example.TripMate.service;

import com.example.TripMate.model.Trip;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Сервис для работы с поездками.
 * Хранит данные в памяти (без базы данных).
 */
@Service
public class TripService {

    // Хранилище поездок: ключ = id, значение = объект Trip
    private final Map<Long, Trip> trips = new HashMap<>();

    // Счётчик для генерации id
    private long nextId = 1;

    /**
     * Получить все поездки
     */
    public List<Trip> findAll() {
        return new ArrayList<>(trips.values());
    }

    /**
     * Найти поездку по id
     */
    public Optional<Trip> findById(Long id) {
        return Optional.ofNullable(trips.get(id));
    }

    /**
     * Создать новую поездку
     */
    public Trip create(Trip trip) {
        trip.setId(nextId++);  // Присваиваем уникальный id
        trips.put(trip.getId(), trip);
        return trip;
    }

    /**
     * Удалить поездку
     */
    public boolean delete(Long id) {
        return trips.remove(id) != null;
    }
}
