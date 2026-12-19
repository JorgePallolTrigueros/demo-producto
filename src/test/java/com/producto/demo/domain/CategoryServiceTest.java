package com.producto.demo.domain;

import com.producto.demo.dto.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("demo")
@Transactional
class CategoryServiceTest {
    @Autowired CategoryService service;

    @Test void duplicateIsNotAnUpdate() {
        service.save(new CategoryRequestDto("Cacao", "Inicial"));
        assertThrows(ResponseStatusException.class, () -> service.save(new CategoryRequestDto("Cacao", "Otra")));
        assertEquals("Inicial", service.findById("Cacao").getDescription());
    }
}
