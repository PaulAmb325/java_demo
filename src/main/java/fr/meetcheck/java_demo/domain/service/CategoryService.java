package fr.meetcheck.java_demo.domain.service;

import fr.meetcheck.java_demo.domain.model.Category;

import java.util.List;

public interface CategoryService {

    Category create(Category category);

    Category getById(Long id);

    List<Category> getAll();

    Category update(Long id, Category category);

    void delete(Long id);
}
