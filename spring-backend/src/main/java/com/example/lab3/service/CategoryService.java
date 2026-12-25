package com.example.lab3.service;

import com.example.lab3.dto.CategoryDto;
import com.example.lab3.model.Category;
import com.example.lab3.repository.CategoryRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepo;

    @Transactional
    public CategoryDto create(CategoryDto dto) {
        Category category = new Category();
        category.setName(dto.name());
        return toDto(categoryRepo.save(category));
    }

    @Transactional(readOnly = true)
    public CategoryDto getById(Long id) {
        return toDto(find(id));
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> findAll() {
        return categoryRepo.findAll().stream().map(this::toDto).toList();
    }

    @Transactional
    public CategoryDto update(Long id, CategoryDto dto) {
        Category category = find(id);
        category.setName(dto.name());
        return toDto(categoryRepo.save(category));
    }

    /** Supprime la catégorie ; ses produits le sont aussi (cascade ALL + orphanRemoval). */
    @Transactional
    public void delete(Long id) {
        categoryRepo.delete(find(id));
    }

    private Category find(Long id) {
        return categoryRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + id));
    }

    private CategoryDto toDto(Category c) {
        return new CategoryDto(c.getId(), c.getName());
    }
}
