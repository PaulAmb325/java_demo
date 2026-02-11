package fr.meetcheck.java_demo.domain.service;

import fr.meetcheck.java_demo.domain.model.Todo;

import java.util.List;

public interface TodoService {

    Todo create(Todo todo, Long categoryId);

    Todo getById(Long id);

    List<Todo> getAll();

    List<Todo> getByCompleted(boolean completed);

    List<Todo> getByCategoryId(Long categoryId);

    Todo update(Long id, Todo todo, Long categoryId);

    void delete(Long id);
}
