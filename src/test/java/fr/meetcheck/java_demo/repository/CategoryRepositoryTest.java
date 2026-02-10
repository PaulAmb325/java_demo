package fr.meetcheck.java_demo.repository;

import fr.meetcheck.java_demo.entity.Category;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class CategoryRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void shouldSaveAndFindById() {
        Category category = new Category("Work", "Work tasks");
        Category saved = entityManager.persistAndFlush(category);

        Optional<Category> found = categoryRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Work");
        assertThat(found.get().getDescription()).isEqualTo("Work tasks");
    }

    @Test
    void shouldFindByName() {
        entityManager.persistAndFlush(new Category("Personal", "Personal tasks"));

        Optional<Category> found = categoryRepository.findByName("Personal");

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Personal");
    }

    @Test
    void shouldReturnEmptyWhenNameNotFound() {
        Optional<Category> found = categoryRepository.findByName("NonExistent");

        assertThat(found).isEmpty();
    }

    @Test
    void shouldCheckExistsByName() {
        entityManager.persistAndFlush(new Category("Work", "Work tasks"));

        assertThat(categoryRepository.existsByName("Work")).isTrue();
        assertThat(categoryRepository.existsByName("NonExistent")).isFalse();
    }
}
