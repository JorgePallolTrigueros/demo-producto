package com.producto.demo;

import com.producto.demo.domain.*;
import com.producto.demo.dto.*;
import com.producto.demo.config.WebConfig;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.mock.web.*;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("demo")
@AutoConfigureMockMvc
@Transactional
class DemoProductoApplicationTests {
    @Autowired MockMvc api;
    @Autowired CategoryService categories;
    @Autowired ProductService products;
    ProductDto item;

    @BeforeEach void setup() {
        categories.save(new CategoryRequestDto("Prueba", "Una categoría"));
        item = products.save(new ProductRequestDto("Café", "Tueste medio", 5.25, "Prueba", BigDecimal.TEN));
    }

    @Test void catalogAndDetail() throws Exception {
        api.perform(get("/v1/product/")).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.name=='Café')]").isNotEmpty());
        api.perform(get("/v1/product/{id}", item.getId())).andExpect(status().isOk())
                .andExpect(jsonPath("$.originalPrice").value(5.25));
        api.perform(get("/v1/product/999999")).andExpect(status().isNotFound());
    }

    @Test void categoryDeletionRespectsProducts() throws Exception {
        api.perform(delete("/v1/category/Prueba")).andExpect(status().isConflict());
        assertEquals("Café", products.findById(null, item.getId()).getName());
    }

    @Test void categoryPathBinds() throws Exception {
        categories.save(new CategoryRequestDto("Libre", "Categoría sin productos"));
        api.perform(delete("/v1/category/Libre")).andExpect(status().isOk());
        api.perform(get("/v1/category/Libre")).andExpect(status().isNotFound());
    }

    @Test void editingCategoryIsPersisted() throws Exception {
        categories.save(new CategoryRequestDto("Otra", "Otra categoría"));
        api.perform(patch("/v1/product/").contentType("application/json").content("""
                {"id":%d,"name":"Café","description":"Cambio","quantity":12,"price":4.60,"category":"Otra"}
                """.formatted(item.getId()))).andExpect(status().isOk());
        api.perform(get("/v1/product/{id}", item.getId())).andExpect(jsonPath("$.category").value("Otra"));
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"-1","null","1.5"})
    void invalidStock(String q) throws Exception {
        api.perform(post("/v1/product/").contentType("application/json").content("""
                {"name":"Miel","description":"Miel","quantity":%s,"price":4.60,"category":"Prueba"}
                """.formatted(q))).andExpect(status().isBadRequest());
    }

    @Test void stockCannotBeIncreasedByReduction() throws Exception {
        api.perform(patch("/v1/product/reduce-stock/product-id/{id}/quantity/-1", item.getId()))
                .andExpect(status().isBadRequest());
        assertEquals(0, BigDecimal.TEN.compareTo(products.findById(null, item.getId()).getQuantity()));
    }

    @Test void writesAndPersonalOffersNeedAKeyOutsideDemo() {
        var env = new MockEnvironment();
        env.setActiveProfiles("externo");
        assertThrows(IllegalStateException.class, () -> new WebConfig(env, "https://example.test", ""));
        String key = java.util.UUID.randomUUID().toString();
        var config = new WebConfig(env, "https://example.test", key);
        var req = new MockHttpServletRequest("GET", "/v1/product/");
        var res = new MockHttpServletResponse();
        assertTrue(config.preHandle(req, res, this));
        req.addParameter("user_id", "client");
        assertFalse(config.preHandle(req, res, this));
        req.setMethod("DELETE");
        assertFalse(config.preHandle(req, res, this));
        req.addHeader("X-Service-Key", key);
        assertTrue(config.preHandle(req, res, this));
    }
}
