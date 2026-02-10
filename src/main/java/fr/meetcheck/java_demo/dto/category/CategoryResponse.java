
package fr.meetcheck.java_demo.dto.category;

import fr.meetcheck.java_demo.domain.Category;

public record CategoryResponse(
        Long id,
        String name,
        String description
) {
    public static CategoryResponse fromDomain(Category category) {
        return new CategoryResponse(category.id(), category.name(), category.description());
    }
}