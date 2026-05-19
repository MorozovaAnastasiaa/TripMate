package com.example.TripMate.model;

import lombok.Data;

/**
 * Модель поездки.
 * @Data от Lombok автоматически создаёт getter/setter/toString/equals/hashCode
 */
@Data
public class Trip {
    private Long id;           // Уникальный идентификатор
    private String title;      // Название поездки (например, "Поездка в Сочи")
    private String destination; // Куда едем
    private String description; // Описание
}
