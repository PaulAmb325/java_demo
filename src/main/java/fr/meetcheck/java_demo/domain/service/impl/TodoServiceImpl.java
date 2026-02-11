package fr.meetcheck.java_demo.domain.service.impl;

import fr.meetcheck.java_demo.domain.model.Todo;
import fr.meetcheck.java_demo.infrastructure.entity.CategoryEntity;
import fr.meetcheck.java_demo.infrastructure.entity.TodoEntity;
import fr.meetcheck.java_demo.domain.exception.ResourceNotFoundException;
import fr.meetcheck.java_demo.infrastructure.repository.CategoryRepository;
import fr.meetcheck.java_demo.infrastructure.repository.TodoRepository;
import fr.meetcheck.java_demo.domain.service.TodoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TodoServiceImpl implements TodoService {

    private final TodoRepository todoRepository;
    private final CategoryRepository categoryRepository;

    public TodoServiceImpl(TodoRepository todoRepository, CategoryRepository categoryRepository) {
        this.todoRepository = todoRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional
    public Todo create(Todo todo, Long categoryId) {
        CategoryEntity categoryEntity = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));
        TodoEntity entity = TodoEntity.fromDomain(todo, categoryEntity);
        return todoRepository.save(entity).toDomain();
    }

    @Override
    public Todo getById(Long id) {
        return todoRepository.findById(id)
                .map(TodoEntity::toDomain)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", "id", id));
    }

    @Override
    public List<Todo> getAll() {
        return todoRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(TodoEntity::toDomain)
                .toList();
    }

    @Override
    public List<Todo> getByCompleted(boolean completed) {
        return todoRepository.findByCompletedOrderByCreatedAtDesc(completed).stream()
                .map(TodoEntity::toDomain)
                .toList();
    }

    @Override
    public List<Todo> getByCategoryId(Long categoryId) {
        return todoRepository.findByCategoryIdOrderByCreatedAtDesc(categoryId).stream()
                .map(TodoEntity::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public Todo update(Long id, Todo todo, Long categoryId) {
        TodoEntity entity = todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", "id", id));
        CategoryEntity categoryEntity = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));
        entity.setTitle(todo.title());
        entity.setDescription(todo.description());
        entity.setCompleted(todo.completed());
        entity.setCategory(categoryEntity);
        return todoRepository.save(entity).toDomain();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        TodoEntity entity = todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", "id", id));
        todoRepository.delete(entity);
    }
}
