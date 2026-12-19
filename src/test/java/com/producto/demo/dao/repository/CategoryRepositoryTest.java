package com.producto.demo.dao.repository;

import com.producto.demo.dao.entity.CategoryEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("demo")
class CategoryRepositoryTest {
    @Autowired CategoryRepository categories;

    @Test void savesAndDeletesOnlyTheFixture() {
        var sample = new CategoryEntity("fixture");
        sample.setDescription("Prueba");
        categories.saveAndFlush(sample);
        assertEquals("Prueba", categories.findById("fixture").orElseThrow().getDescription());
        categories.deleteById("fixture");
        assertFalse(categories.existsById("fixture"));
    }
}
