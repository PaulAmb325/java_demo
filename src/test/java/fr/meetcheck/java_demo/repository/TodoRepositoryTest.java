package fr.meetcheck.java_demo.repository;

import fr.meetcheck.java_demo.entity.Category;
import fr.meetcheck.java_demo.entity.Todo;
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

    private Category persistCategory(String name) {
        return entityManager.persistAndFlush(new Category(name, name + " description"));
    }

    @Test
    void shouldSaveAndFindById() {
        Category category = persistCategory("Work");
        Todo todo = new Todo("My task", "Task description", category);
        Todo saved = entityManager.persistAndFlush(todo);

        Optional<Todo> found = todoRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("My task");
        assertThat(found.get().getDescription()).isEqualTo("Task description");
        assertThat(found.get().isCompleted()).isFalse();
        assertThat(found.get().getCategory().getId()).isEqualTo(category.getId());
    }

    @Test
    void shouldSetCreatedAtOnPersist() {
        Category category = persistCategory("Work");
        Todo todo = new Todo("My task", null, category);
        Todo saved = entityManager.persistAndFlush(todo);

        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void shouldFindByCompleted() {
        Category category = persistCategory("Work");
        Todo todo1 = new Todo("Done task", null, category);
        todo1.setCompleted(true);
        entityManager.persistAndFlush(todo1);
        entityManager.persistAndFlush(new Todo("Pending task", null, category));

        List<Todo> completed = todoRepository.findByCompletedOrderByCreatedAtDesc(true);
        List<Todo> pending = todoRepository.findByCompletedOrderByCreatedAtDesc(false);

        assertThat(completed).hasSize(1);
        assertThat(completed.getFirst().getTitle()).isEqualTo("Done task");
        assertThat(pending).hasSize(1);
        assertThat(pending.getFirst().getTitle()).isEqualTo("Pending task");
    }

    @Test
    void shouldFindByCategoryId() {
        Category work = persistCategory("Work");
        Category personal = persistCategory("Personal");
        entityManager.persistAndFlush(new Todo("Work task", null, work));
        entityManager.persistAndFlush(new Todo("Personal task", null, personal));

        List<Todo> workTodos = todoRepository.findByCategoryIdOrderByCreatedAtDesc(work.getId());

        assertThat(workTodos).hasSize(1);
        assertThat(workTodos.getFirst().getTitle()).isEqualTo("Work task");
    }
}
