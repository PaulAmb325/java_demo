package fr.meetcheck.java_demo.repository;

import fr.meetcheck.java_demo.entity.Todo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TodoRepository extends JpaRepository<Todo, Long> {

    List<Todo> findByCompletedOrderByCreatedAtDesc(boolean completed);

    List<Todo> findByCategoryIdOrderByCreatedAtDesc(Long categoryId);

    List<Todo> findAllByOrderByCreatedAtDesc();
}
