package com.producto.demo.domain;

import com.producto.demo.dto.ProductDto;
import com.producto.demo.dto.ProductRequestDto;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface ProductService {
    ProductDto save(ProductRequestDto request);
    ProductDto saveImages(Long id, MultipartFile[] files);
    List<ProductDto> findAll(String userId);
    ProductDto findById(String userId, Long id);
    ProductDto update(ProductDto product);
    void delete(Long id);
    boolean reduceStock(Long productId, Long quantity);
}
