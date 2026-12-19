package com.producto.demo.domain;

import com.producto.demo.dao.entity.*;
import com.producto.demo.dto.CampaignResponseDto;
import java.util.List;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class ProductServiceTest {
    private final ProductEntity product = new ProductEntity();

    @BeforeEach void setup() {
        product.setId(7L);
        product.setPrice(2.55);
        product.setCategoryById("Fruta");
    }

    CampaignResponseDto offer(double amount, Long... ids) {
        var item = new CampaignResponseDto();
        item.setEnabled(true);
        item.setProducts(List.of(ids));
        item.setDiscount(amount);
        return item;
    }

    @Test void onlyActiveOffersApply() {
        var inactive = offer(0.1, 7L);
        inactive.setEnabled(false);
        var dto = ProductServiceImpl.dto(product, List.of(offer(0.2, 8L), inactive, offer(0.1, 7L)));
        assertEquals(2.30, dto.getPrice());
        assertEquals(2.55, dto.getOriginalPrice());
        assertEquals(2.55, product.getPrice());
    }

    @Test void cumulativeDiscountCappedAtFullPrice() {
        var dto = ProductServiceImpl.dto(product, List.of(offer(0.7), offer(0.5, 7L)));
        assertEquals(0.0, dto.getPrice());
    }
}
