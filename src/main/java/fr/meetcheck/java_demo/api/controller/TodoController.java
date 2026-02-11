package fr.meetcheck.java_demo.api.controller;

import fr.meetcheck.java_demo.api.dto.todo.CreateTodoRequest;
import fr.meetcheck.java_demo.api.dto.todo.TodoResponse;
import fr.meetcheck.java_demo.api.dto.todo.UpdateTodoRequest;
import fr.meetcheck.java_demo.domain.model.Todo;
import fr.meetcheck.java_demo.domain.service.TodoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/todos")
public class TodoController {

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @PostMapping
    public ResponseEntity<TodoResponse> create(@Valid @RequestBody CreateTodoRequest request) {
        Todo created = todoService.create(request.toDomain(), request.categoryId());
        return ResponseEntity.status(HttpStatus.CREATED).body(TodoResponse.fromDomain(created));
    }

    @GetMapping
    public ResponseEntity<List<TodoResponse>> getAll(
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false) Long categoryId) {
        List<Todo> todos;
        if (completed != null) {
            todos = todoService.getByCompleted(completed);
        } else if (categoryId != null) {
            todos = todoService.getByCategoryId(categoryId);
        } else {
            todos = todoService.getAll();
        }
        List<TodoResponse> response = todos.stream().map(TodoResponse::fromDomain).toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TodoResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(TodoResponse.fromDomain(todoService.getById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TodoResponse> update(@PathVariable Long id, @Valid @RequestBody UpdateTodoRequest request) {
        Todo updated = todoService.update(id, request.toDomain(), request.categoryId());
        return ResponseEntity.ok(TodoResponse.fromDomain(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        todoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
