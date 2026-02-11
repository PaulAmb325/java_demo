package fr.meetcheck.java_demo.api.dto.todo;

import fr.meetcheck.java_demo.domain.model.Category;
import fr.meetcheck.java_demo.domain.model.Todo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateTodoRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must not exceed 200 characters")
        String title,

        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        String description,

        @NotNull(message = "Completed status is required")
        Boolean completed,

        @NotNull(message = "Category ID is required")
        Long categoryId
) {
    public Todo toDomain(Category category) {
        return new Todo(null, title, description, completed, null, category);
    }
}