package fr.meetcheck.java_demo.api.dto.category;

import fr.meetcheck.java_demo.domain.model.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCategoryRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must not exceed 100 characters")
        String name,

        @Size(max = 500, message = "Description must not exceed 500 characters")
        String description
) {
    public Category toDomain() {
        return new Category(null, name, description);
    }
}
