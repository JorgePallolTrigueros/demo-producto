package com.producto.demo.domain;

import com.producto.demo.dao.entity.CategoryEntity;
import com.producto.demo.dao.repository.CategoryRepository;
import com.producto.demo.dao.repository.ProductRepository;
import com.producto.demo.dto.CategoryDto;
import com.producto.demo.dto.CategoryRequestDto;
import com.producto.demo.exception.CategoryNotFoundException;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categories;
    private final EntityManager db;
    private final ProductRepository products;

    public CategoryDto save(CategoryRequestDto request) {
        String name = request.getName().strip();
        if (name.contains("/") || name.contains("\\") || name.equals(".") || name.equals(".."))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        if (categories.existsById(name)) throw new ResponseStatusException(HttpStatus.CONFLICT);
        var category = new CategoryEntity(name);
        category.setDescription(request.getDescription().strip());
        db.persist(category);
        return dto(category);
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> findAll() {
        return categories.findAll().stream().map(CategoryServiceImpl::dto).toList();
    }

    @Transactional(readOnly = true)
    public CategoryDto findById(String id) { return dto(get(id)); }

    public CategoryDto update(CategoryDto data) {
        var category = get(data.getId());
        category.setDescription(data.getDescription().strip());
        return dto(category);
    }

    public void delete(String id) {
        var category = get(id);
        if (products.existsByCategoryEntity_Id(id)) throw new ResponseStatusException(HttpStatus.CONFLICT);
        categories.delete(category);
    }

    private CategoryEntity get(String id) {
        return categories.findById(id).orElseThrow(() -> new CategoryNotFoundException("Categoría inexistente"));
    }

    private static CategoryDto dto(CategoryEntity entity) {
        return new CategoryDto(entity.getId(), entity.getDescription());
    }
}
