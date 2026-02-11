package fr.meetcheck.java_demo.infrastructure.repository;

import fr.meetcheck.java_demo.infrastructure.entity.CategoryEntity;
import fr.meetcheck.java_demo.infrastructure.entity.TodoEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TodoRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private TodoRepository todoRepository;

    private CategoryEntity persistCategory(String name) {
        return entityManager.persistAndFlush(new CategoryEntity(name, name + " description"));
    }

    @Test
    void shouldSaveAndFindById() {
        CategoryEntity category = persistCategory("Work");
        TodoEntity todo = new TodoEntity("My task", "Task description", category);
        TodoEntity saved = entityManager.persistAndFlush(todo);

        Optional<TodoEntity> found = todoRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("My task");
        assertThat(found.get().getDescription()).isEqualTo("Task description");
        assertThat(found.get().isCompleted()).isFalse();
        assertThat(found.get().getCategory().getId()).isEqualTo(category.getId());
    }

    @Test
    void shouldSetCreatedAtOnPersist() {
        CategoryEntity category = persistCategory("Work");
        TodoEntity todo = new TodoEntity("My task", null, category);
        TodoEntity saved = entityManager.persistAndFlush(todo);

        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void shouldFindByCompleted() {
        CategoryEntity category = persistCategory("Work");
        TodoEntity todo1 = new TodoEntity("Done task", null, category);
        todo1.setCompleted(true);
        entityManager.persistAndFlush(todo1);
        entityManager.persistAndFlush(new TodoEntity("Pending task", null, category));

        List<TodoEntity> completed = todoRepository.findByCompletedOrderByCreatedAtDesc(true);
        List<TodoEntity> pending = todoRepository.findByCompletedOrderByCreatedAtDesc(false);

        assertThat(completed).hasSize(1);
        assertThat(completed.getFirst().getTitle()).isEqualTo("Done task");
        assertThat(pending).hasSize(1);
        assertThat(pending.getFirst().getTitle()).isEqualTo("Pending task");
    }

    @Test
    void shouldFindByCategoryId() {
        CategoryEntity work = persistCategory("Work");
        CategoryEntity personal = persistCategory("Personal");
        entityManager.persistAndFlush(new TodoEntity("Work task", null, work));
        entityManager.persistAndFlush(new TodoEntity("Personal task", null, personal));

        List<TodoEntity> workTodos = todoRepository.findByCategoryIdOrderByCreatedAtDesc(work.getId());

        assertThat(workTodos).hasSize(1);
        assertThat(workTodos.getFirst().getTitle()).isEqualTo("Work task");
    }
}