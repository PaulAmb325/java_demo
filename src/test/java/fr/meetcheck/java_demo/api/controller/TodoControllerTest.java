package fr.meetcheck.java_demo.api.controller;

import fr.meetcheck.java_demo.domain.model.Category;
import fr.meetcheck.java_demo.domain.model.Todo;
import fr.meetcheck.java_demo.domain.service.TodoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TodoController.class)
class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TodoService todoService;

    private final Category category = new Category(1L, "Work", "Work tasks");
    private final LocalDateTime now = LocalDateTime.now();

    @Test
    void shouldCreateTodo() throws Exception {
        Todo created = new Todo(1L, "My task", "Description", false, now, category);
        when(todoService.create(any(Todo.class), eq(1L))).thenReturn(created);

        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "My task", "description": "Description", "categoryId": 1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("My task"))
                .andExpect(jsonPath("$.category.name").value("Work"));
    }

    @Test
    void shouldGetAllTodos() throws Exception {
        when(todoService.getAll()).thenReturn(List.of(
                new Todo(1L, "Task 1", null, false, now, category),
                new Todo(2L, "Task 2", null, true, now, category)
        ));

        mockMvc.perform(get("/api/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void shouldFilterByCompleted() throws Exception {
        when(todoService.getByCompleted(true)).thenReturn(List.of(
                new Todo(1L, "Done task", null, true, now, category)
        ));

        mockMvc.perform(get("/api/todos").param("completed", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].completed").value(true));
    }

    @Test
    void shouldFilterByCategoryId() throws Exception {
        when(todoService.getByCategoryId(1L)).thenReturn(List.of(
                new Todo(1L, "Work task", null, false, now, category)
        ));

        mockMvc.perform(get("/api/todos").param("categoryId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].category.id").value(1));
    }

    @Test
    void shouldGetTodoById() throws Exception {
        when(todoService.getById(1L)).thenReturn(
                new Todo(1L, "My task", "Description", false, now, category)
        );

        mockMvc.perform(get("/api/todos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("My task"));
    }

    @Test
    void shouldUpdateTodo() throws Exception {
        Todo updated = new Todo(1L, "Updated", "New desc", true, now, category);
        when(todoService.update(eq(1L), any(Todo.class), eq(1L))).thenReturn(updated);

        mockMvc.perform(put("/api/todos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Updated", "description": "New desc", "completed": true, "categoryId": 1}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"))
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    void shouldDeleteTodo() throws Exception {
        mockMvc.perform(delete("/api/todos/1"))
                .andExpect(status().isNoContent());

        verify(todoService).delete(1L);
    }

    @Test
    void shouldReturn400WhenTitleIsBlank() throws Exception {
        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "", "categoryId": 1}
                                """))
                .andExpect(status().isBadRequest());
    }
}
