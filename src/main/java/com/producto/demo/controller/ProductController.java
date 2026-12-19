package com.producto.demo.controller;

import com.producto.demo.domain.ProductService;
import com.producto.demo.dto.ProductDto;
import com.producto.demo.dto.ProductRequestDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/v1/product")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService service;

    @GetMapping({"", "/"})
    public List<ProductDto> findAll(@RequestParam(value = "user_id", required = false) String user) {
        return service.findAll(user);
    }

    @GetMapping("/{id}")
    public ProductDto findById(@PathVariable Long id, @RequestParam(value = "user_id", required = false) String user) {
        return service.findById(user, id);
    }

    @PostMapping({"", "/"})
    public ProductDto save(@Valid @RequestBody ProductRequestDto request) {
        return service.save(request);
    }

    @PatchMapping({"", "/"})
    public ProductDto update(@Valid @RequestBody ProductDto request) {
        return service.update(request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @PostMapping(value = "/img/product/{id}", consumes = "multipart/form-data")
    public ProductDto upload(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        return service.saveImages(id, new MultipartFile[]{file});
    }

    @PatchMapping("/reduce-stock/product-id/{productId}/quantity/{quantity}")
    public boolean reduceStock(@PathVariable Long productId, @PathVariable Long quantity) {
        return service.reduceStock(productId, quantity);
    }
}
