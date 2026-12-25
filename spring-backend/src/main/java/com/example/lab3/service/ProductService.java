package com.example.lab3.service;

import com.example.lab3.dto.ProductDto;
import com.example.lab3.exception.BadRequestException;
import com.example.lab3.model.Category;
import com.example.lab3.model.Product;
import com.example.lab3.repository.CategoryRepository;
import com.example.lab3.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProductService {

    private static final Set<String> SORTABLE_FIELDS = Set.of("id", "name", "price");
    private static final int MAX_PAGE_SIZE = 100;

    private final ProductRepository productRepo;
    private final CategoryRepository categoryRepo;

    @Transactional
    public ProductDto create(ProductDto dto) {
        Category cat = findCategory(dto.categoryId());
        Product saved = productRepo.save(new Product(null, dto.name(), dto.price(), cat));
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public ProductDto getById(Long id) {
        return toDto(findProduct(id));
    }

    @Transactional
    public ProductDto update(Long id, ProductDto dto) {
        Product product = findProduct(id);
        product.setName(dto.name());
        product.setPrice(dto.price());
        product.setCategory(findCategory(dto.categoryId()));
        return toDto(productRepo.save(product));
    }

    @Transactional
    public void delete(Long id) {
        productRepo.delete(findProduct(id));
    }

    @Transactional(readOnly = true)
    public Page<ProductDto> findAll(int page, int size, String sort, String direction) {
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw new BadRequestException("page doit être >= 0 et size entre 1 et " + MAX_PAGE_SIZE);
        }
        if (!SORTABLE_FIELDS.contains(sort)) {
            throw new BadRequestException("Tri impossible sur '" + sort + "'. Champs autorisés : " + SORTABLE_FIELDS);
        }
        Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(dir, sort));
        return productRepo.findAll(pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public List<ProductDto> search(String keyword) {
        return productRepo.findByNameContainingIgnoreCase(keyword).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductDto> findByCategory(Long categoryId) {
        findCategory(categoryId);
        return productRepo.findByCategoryId(categoryId).stream().map(this::toDto).toList();
    }

    private Product findProduct(Long id) {
        return productRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found with id: " + id));
    }

    private Category findCategory(Long id) {
        return categoryRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + id));
    }

    private ProductDto toDto(Product p) {
        Long categoryId = p.getCategory() != null ? p.getCategory().getId() : null;
        return new ProductDto(p.getId(), p.getName(), p.getPrice(), categoryId);
    }
}
