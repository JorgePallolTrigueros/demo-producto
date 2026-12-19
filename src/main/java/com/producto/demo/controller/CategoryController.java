package com.producto.demo.controller;

import com.producto.demo.domain.CategoryService;
import com.producto.demo.dto.CategoryDto;
import com.producto.demo.dto.CategoryRequestDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/v1/category")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService service;

    @GetMapping({"", "/"})
    public List<CategoryDto> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public CategoryDto findById(@PathVariable String id) {
        return service.findById(id);
    }

    @PostMapping({"", "/"})
    public CategoryDto save(@Valid @RequestBody CategoryRequestDto request) {
        return service.save(request);
    }

    @PatchMapping({"", "/"})
    public CategoryDto update(@Valid @RequestBody CategoryDto request) {
        return service.update(request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        service.delete(id);
    }
}
