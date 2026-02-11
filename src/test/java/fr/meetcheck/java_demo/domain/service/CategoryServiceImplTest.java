package fr.meetcheck.java_demo.domain.service;

import fr.meetcheck.java_demo.domain.model.Category;
import fr.meetcheck.java_demo.infrastructure.entity.CategoryEntity;
import fr.meetcheck.java_demo.domain.exception.ResourceNotFoundException;
import fr.meetcheck.java_demo.infrastructure.repository.CategoryRepository;
import fr.meetcheck.java_demo.domain.service.impl.CategoryServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    private CategoryEntity createEntity(Long id, String name, String description) {
        CategoryEntity entity = new CategoryEntity(name, description);
        entity.setId(id);
        return entity;
    }

    @Test
    void shouldCreateCategory() {
        CategoryEntity saved = createEntity(1L, "Work", "Work tasks");
        when(categoryRepository.save(any(CategoryEntity.class))).thenReturn(saved);

        Category result = categoryService.create(new Category(null, "Work", "Work tasks"));

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Work");
        assertThat(result.description()).isEqualTo("Work tasks");
    }

    @Test
    void shouldGetCategoryById() {
        CategoryEntity entity = createEntity(1L, "Work", "Work tasks");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(entity));

        Category result = categoryService.getById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Work");
    }

    @Test
    void shouldThrowWhenCategoryNotFound() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Category")
                .hasMessageContaining("99");
    }

    @Test
    void shouldGetAllCategories() {
        List<CategoryEntity> entities = List.of(
                createEntity(1L, "Work", "Work tasks"),
                createEntity(2L, "Personal", "Personal tasks")
        );
        when(categoryRepository.findAll()).thenReturn(entities);

        List<Category> result = categoryService.getAll();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).name()).isEqualTo("Work");
        assertThat(result.get(1).name()).isEqualTo("Personal");
    }

    @Test
    void shouldUpdateCategory() {
        CategoryEntity existing = createEntity(1L, "Work", "Work tasks");
        CategoryEntity updated = createEntity(1L, "Office", "Office tasks");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(categoryRepository.save(any(CategoryEntity.class))).thenReturn(updated);

        Category result = categoryService.update(1L, new Category(null, "Office", "Office tasks"));

        assertThat(result.name()).isEqualTo("Office");
        assertThat(result.description()).isEqualTo("Office tasks");
    }

    @Test
    void shouldThrowWhenUpdatingNonExistentCategory() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.update(99L, new Category(null, "X", "X")))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldDeleteCategory() {
        CategoryEntity entity = createEntity(1L, "Work", "Work tasks");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(entity));

        categoryService.delete(1L);

        verify(categoryRepository).delete(entity);
    }

    @Test
    void shouldThrowWhenDeletingNonExistentCategory() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
