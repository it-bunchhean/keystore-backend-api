package com.it_chhean.ecommerce.category;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.it_chhean.ecommerce.category.dto.request.CategoryRequest;
import com.it_chhean.ecommerce.category.dto.response.CategoryResponse;
import com.it_chhean.ecommerce.common.exception.ConflictException;
import com.it_chhean.ecommerce.common.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Transactional(readOnly = true)
    public List<CategoryResponse> getCategories() {
        return categoryRepository.findAllByActiveTrueOrderByNameAsc()
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategory(Long id) {
        return categoryMapper.toResponse(findActiveCategory(id));
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        if (categoryRepository.existsBySlug(request.slug())) {
            throw new ConflictException("Category slug already exists");
        }

        Category category = categoryMapper.toEntity(request);

        category.setSlug(
        request.name()
            .toLowerCase()
            .trim()
            .replaceAll("\\s+", "-")
        );

        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    private Category findActiveCategory(Long id) {
        return categoryRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
    }

}
