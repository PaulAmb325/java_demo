package fr.meetcheck.java_demo.api.dto.todo;

import fr.meetcheck.java_demo.domain.model.Todo;
import fr.meetcheck.java_demo.api.dto.category.CategoryResponse;

import java.time.LocalDateTime;

public record TodoResponse(
        Long id,
        String title,
        String description,
        boolean completed,
        LocalDateTime createdAt,
        CategoryResponse category
) {
    public static TodoResponse fromDomain(Todo todo) {
        return new TodoResponse(
                todo.id(),
                todo.title(),
                todo.description(),
                todo.completed(),
                todo.createdAt(),
                CategoryResponse.fromDomain(todo.category())
        );
    }
}