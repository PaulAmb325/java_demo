package fr.meetcheck.java_demo.infrastructure.repository;

import fr.meetcheck.java_demo.infrastructure.entity.CategoryEntity;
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
        CategoryEntity category = new CategoryEntity("Work", "Work tasks");
        CategoryEntity saved = entityManager.persistAndFlush(category);

        Optional<CategoryEntity> found = categoryRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Work");
        assertThat(found.get().getDescription()).isEqualTo("Work tasks");
    }

    @Test
    void shouldFindByName() {
        entityManager.persistAndFlush(new CategoryEntity("Personal", "Personal tasks"));

        Optional<CategoryEntity> found = categoryRepository.findByName("Personal");

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Personal");
    }

    @Test
    void shouldReturnEmptyWhenNameNotFound() {
        Optional<CategoryEntity> found = categoryRepository.findByName("NonExistent");

        assertThat(found).isEmpty();
    }

    @Test
    void shouldCheckExistsByName() {
        entityManager.persistAndFlush(new CategoryEntity("Work", "Work tasks"));

        assertThat(categoryRepository.existsByName("Work")).isTrue();
        assertThat(categoryRepository.existsByName("NonExistent")).isFalse();
    }
}