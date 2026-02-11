package fr.meetcheck.java_demo.domain.service.impl;

import fr.meetcheck.java_demo.domain.model.Category;
import fr.meetcheck.java_demo.infrastructure.entity.CategoryEntity;
import fr.meetcheck.java_demo.domain.exception.ResourceNotFoundException;
import fr.meetcheck.java_demo.infrastructure.repository.CategoryRepository;
import fr.meetcheck.java_demo.domain.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional
    public Category create(Category category) {
        CategoryEntity entity = CategoryEntity.fromDomain(category);
        return categoryRepository.save(entity).toDomain();
    }

    @Override
    public Category getById(Long id) {
        return categoryRepository.findById(id)
                .map(CategoryEntity::toDomain)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
    }

    @Override
    public List<Category> getAll() {
        return categoryRepository.findAll().stream()
                .map(CategoryEntity::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public Category update(Long id, Category category) {
        CategoryEntity entity = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        entity.setName(category.name());
        entity.setDescription(category.description());
        return categoryRepository.save(entity).toDomain();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        CategoryEntity entity = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        categoryRepository.delete(entity);
    }
}