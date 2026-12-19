package com.producto.demo.dao.repository;

import com.producto.demo.domain.ProductService;
import com.producto.demo.domain.CategoryService;
import com.producto.demo.dto.CategoryRequestDto;
import com.producto.demo.dto.ProductRequestDto;
import java.math.BigDecimal;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("demo")
class ProductRepositoryTest {
    @Autowired ProductService products;
    @Autowired CategoryService categories;

    @Test void lastUnitCanOnlyBeSoldOnce() throws Exception {
        categories.save(new CategoryRequestDto("Última", "Categoría de prueba"));
        long id = products.save(new ProductRequestDto("Té", "Verde", 3.40, "Última", BigDecimal.ONE)).getId();
        var pool = Executors.newFixedThreadPool(2);
        var start = new CyclicBarrier(2);
        Callable<Boolean> buy = () -> {
            start.await(5, TimeUnit.SECONDS);
            return products.reduceStock(id, 1L);
        };
        try {
            var a = pool.submit(buy);
            var b = pool.submit(buy);
            assertNotEquals(a.get(10, TimeUnit.SECONDS), b.get(10, TimeUnit.SECONDS));
            assertEquals(0, products.findById(null, id).getQuantity().signum());
            assertFalse(products.reduceStock(id, 1L));
        } finally {
            pool.shutdownNow();
            products.delete(id);
            categories.delete("Última");
        }
    }
}
