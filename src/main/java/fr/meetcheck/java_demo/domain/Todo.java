package fr.meetcheck.java_demo.domain;

import java.time.LocalDateTime;

public record Todo(
        Long id,
        String title,
        String description,
        boolean completed,
        LocalDateTime createdAt,
        Category category
) {
}
