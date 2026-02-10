package fr.meetcheck.java_demo.repository;

import fr.meetcheck.java_demo.entity.TodoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TodoRepository extends JpaRepository<TodoEntity, Long> {

    List<TodoEntity> findByCompletedOrderByCreatedAtDesc(boolean completed);

    List<TodoEntity> findByCategoryIdOrderByCreatedAtDesc(Long categoryId);

    List<TodoEntity> findAllByOrderByCreatedAtDesc();
}