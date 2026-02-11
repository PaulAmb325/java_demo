package fr.meetcheck.java_demo.domain.service;

import fr.meetcheck.java_demo.domain.model.Category;
import fr.meetcheck.java_demo.domain.model.Todo;
import fr.meetcheck.java_demo.infrastructure.entity.CategoryEntity;
import fr.meetcheck.java_demo.infrastructure.entity.TodoEntity;
import fr.meetcheck.java_demo.domain.exception.ResourceNotFoundException;
import fr.meetcheck.java_demo.infrastructure.repository.CategoryRepository;
import fr.meetcheck.java_demo.infrastructure.repository.TodoRepository;
import fr.meetcheck.java_demo.domain.service.impl.TodoServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TodoServiceImplTest {

    @Mock
    private TodoRepository todoRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private TodoServiceImpl todoService;

    private CategoryEntity createCategoryEntity(Long id, String name) {
        CategoryEntity entity = new CategoryEntity(name, name + " description");
        entity.setId(id);
        return entity;
    }

    private TodoEntity createTodoEntity(Long id, String title, String description,
                                        boolean completed, CategoryEntity category) {
        Todo domain = new Todo(id, title, description, completed, LocalDateTime.now(), null);
        return TodoEntity.fromDomain(domain, category);
    }

    @Test
    void shouldCreateTodo() {
        CategoryEntity categoryEntity = createCategoryEntity(1L, "Work");
        TodoEntity saved = createTodoEntity(1L, "My task", "Description", false, categoryEntity);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(categoryEntity));
        when(todoRepository.save(any(TodoEntity.class))).thenReturn(saved);

        Todo todo = new Todo(null, "My task", "Description", false, null, null);
        Todo result = todoService.create(todo, 1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.title()).isEqualTo("My task");
        assertThat(result.category().name()).isEqualTo("Work");
    }

    @Test
    void shouldThrowWhenCreatingTodoWithInvalidCategory() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        Todo todo = new Todo(null, "My task", null, false, null, null);

        assertThatThrownBy(() -> todoService.create(todo, 99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Category");
    }

    @Test
    void shouldGetTodoById() {
        CategoryEntity categoryEntity = createCategoryEntity(1L, "Work");
        TodoEntity entity = createTodoEntity(1L, "My task", "Description", false, categoryEntity);
        when(todoRepository.findById(1L)).thenReturn(Optional.of(entity));

        Todo result = todoService.getById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.title()).isEqualTo("My task");
    }

    @Test
    void shouldThrowWhenTodoNotFound() {
        when(todoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> todoService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Todo");
    }

    @Test
    void shouldGetAllTodos() {
        CategoryEntity categoryEntity = createCategoryEntity(1L, "Work");
        List<TodoEntity> entities = List.of(
                createTodoEntity(1L, "Task 1", null, false, categoryEntity),
                createTodoEntity(2L, "Task 2", null, true, categoryEntity)
        );
        when(todoRepository.findAllByOrderByCreatedAtDesc()).thenReturn(entities);

        List<Todo> result = todoService.getAll();

        assertThat(result).hasSize(2);
    }

    @Test
    void shouldGetTodosByCompleted() {
        CategoryEntity categoryEntity = createCategoryEntity(1L, "Work");
        List<TodoEntity> entities = List.of(
                createTodoEntity(1L, "Done task", null, true, categoryEntity)
        );
        when(todoRepository.findByCompletedOrderByCreatedAtDesc(true)).thenReturn(entities);

        List<Todo> result = todoService.getByCompleted(true);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().title()).isEqualTo("Done task");
    }

    @Test
    void shouldGetTodosByCategoryId() {
        CategoryEntity categoryEntity = createCategoryEntity(1L, "Work");
        List<TodoEntity> entities = List.of(
                createTodoEntity(1L, "Work task", null, false, categoryEntity)
        );
        when(todoRepository.findByCategoryIdOrderByCreatedAtDesc(1L)).thenReturn(entities);

        List<Todo> result = todoService.getByCategoryId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().category().name()).isEqualTo("Work");
    }

    @Test
    void shouldUpdateTodo() {
        CategoryEntity oldCategory = createCategoryEntity(1L, "Work");
        CategoryEntity newCategory = createCategoryEntity(2L, "Personal");
        TodoEntity existing = createTodoEntity(1L, "Old title", null, false, oldCategory);
        TodoEntity updated = createTodoEntity(1L, "New title", "New desc", true, newCategory);
        when(todoRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(newCategory));
        when(todoRepository.save(any(TodoEntity.class))).thenReturn(updated);

        Todo todo = new Todo(null, "New title", "New desc", true, null, null);
        Todo result = todoService.update(1L, todo, 2L);

        assertThat(result.title()).isEqualTo("New title");
        assertThat(result.completed()).isTrue();
        assertThat(result.category().name()).isEqualTo("Personal");
    }

    @Test
    void shouldThrowWhenUpdatingNonExistentTodo() {
        when(todoRepository.findById(99L)).thenReturn(Optional.empty());

        Todo todo = new Todo(null, "X", null, false, null, null);

        assertThatThrownBy(() -> todoService.update(99L, todo, 1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Todo");
    }

    @Test
    void shouldThrowWhenUpdatingTodoWithInvalidCategory() {
        CategoryEntity categoryEntity = createCategoryEntity(1L, "Work");
        TodoEntity existing = createTodoEntity(1L, "Task", null, false, categoryEntity);
        when(todoRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        Todo todo = new Todo(null, "Task", null, false, null, null);

        assertThatThrownBy(() -> todoService.update(1L, todo, 99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Category");
    }

    @Test
    void shouldDeleteTodo() {
        CategoryEntity categoryEntity = createCategoryEntity(1L, "Work");
        TodoEntity entity = createTodoEntity(1L, "Task", null, false, categoryEntity);
        when(todoRepository.findById(1L)).thenReturn(Optional.of(entity));

        todoService.delete(1L);

        verify(todoRepository).delete(entity);
    }

    @Test
    void shouldThrowWhenDeletingNonExistentTodo() {
        when(todoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> todoService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
