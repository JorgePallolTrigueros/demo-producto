package com.producto.demo.config;

import com.producto.demo.domain.CategoryService;
import com.producto.demo.domain.ProductService;
import com.producto.demo.dto.CategoryRequestDto;
import com.producto.demo.dto.ProductRequestDto;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import java.math.BigDecimal;

@Component
@Profile("demo & !externo")
@RequiredArgsConstructor
class Muestra implements ApplicationRunner {
    private final ProductService products;
    private final CategoryService categories;

    @Override
    public void run(ApplicationArguments args) {
        categories.save(new CategoryRequestDto("Huerta", "Frutas y verduras"));
        categories.save(new CategoryRequestDto("Despensa", "Productos envasados"));
        products.save(new ProductRequestDto("Naranja de mesa", "Malla de 1 kg", 2.95, "Huerta", BigDecimal.valueOf(12)));
        products.save(new ProductRequestDto("Aceite de oliva", "Virgen extra · 500 ml", 8.95, "Despensa", BigDecimal.valueOf(7)));
        products.save(new ProductRequestDto("Café de origen", "Tueste medio · 250 g", 8.50, "Despensa", BigDecimal.valueOf(16)));
        products.save(new ProductRequestDto("Tomate de rama", "Selección de 500 g", 3.20, "Huerta", BigDecimal.valueOf(5)));
        products.save(new ProductRequestDto("Miel de azahar", "Tarro de 300 g", 6.15, "Despensa", BigDecimal.valueOf(9)));
        products.save(new ProductRequestDto("Peras conferencia", "Bolsa de 1 kg", 3.65, "Huerta", BigDecimal.valueOf(18)));
    }
}
