package com.producto.demo.domain;

import com.producto.demo.dao.entity.*;
import com.producto.demo.dao.repository.*;
import com.producto.demo.dto.*;
import com.producto.demo.exception.*;
import com.producto.demo.service.notification.*;
import com.producto.demo.service.storage.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {
    public static final int MIN_LOW_STOCK = 10;
    private final ProductRepository products;
    private final CategoryRepository categories;
    private final ProductNotificationService notifications;
    private final FileStorageService images;
    private final CampaingApiService campaigns;

    @Override
    public ProductDto save(ProductRequestDto request) {
        return write(new ProductEntity(), request);
    }

    @Override
    public ProductDto update(ProductDto data) {
        return write(locked(data.getId()), new ProductRequestDto(data.getName(), data.getDescription(),
                data.getPrice(), data.getCategory(), data.getQuantity()));
    }

    private ProductDto write(ProductEntity product, ProductRequestDto data) {
        product.setCategoryEntity(categories.findById(data.getCategory())
                .orElseThrow(() -> new CategoryNotFoundException("Categoría inexistente")));
        product.setName(data.getName().strip());
        product.setDescription(data.getDescription().strip());
        product.setPrice(data.getPrice());
        product.setQuantity(data.getQuantity());
        return dto(products.saveAndFlush(product), List.of());
    }

    @Override
    public ProductDto saveImages(Long id, MultipartFile[] files) {
        if (files == null || files.length != 1) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        var product = locked(id);
        String url = images.save(id, files[0]);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) images.remove(url);
            }
        });
        product.getGalleries().add(new GalleryEntity(url, product));
        return dto(products.saveAndFlush(product), List.of());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto> findAll(String user) {
        var active = offers(user);
        return products.findAll().stream().map(p -> dto(p, active)).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDto findById(String user, Long id) {
        var active = offers(user);
        return dto(products.findById(id).orElseThrow(ProductServiceImpl::missing), active);
    }

    private List<CampaignResponseDto> offers(String user) {
        if (user == null || user.isBlank()) return List.of();
        if (user.length() > 254 || !user.matches("[a-zA-Z0-9_@.+-]+") || user.equals(".") || user.equals(".."))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        try {
            var result = campaigns.getCampaignByUserId(user);
            return result == null ? List.of() : result;
        } catch (RestClientException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    @Override
    public void delete(Long id) {
        var product = locked(id);
        var urls = product.getGalleries().stream().map(GalleryEntity::getUrl).toList();
        products.delete(product);
        afterCommit(() -> urls.forEach(images::remove));
    }

    @Override
    public boolean reduceStock(Long productId, Long quantity) {
        if (quantity == null || quantity <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        var product = locked(productId);
        BigDecimal rest = product.getQuantity().subtract(BigDecimal.valueOf(quantity));
        if (rest.signum() < 0) return false;
        product.setQuantity(rest);
        if (rest.compareTo(BigDecimal.valueOf(MIN_LOW_STOCK)) <= 0) {
            var snapshot = dto(product, List.of());
            afterCommit(() -> notifications.notifyProductLowStock(snapshot));
        }
        return true;
    }

    private static void afterCommit(Runnable action) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() { action.run(); }
        });
    }

    private ProductEntity locked(Long id) {
        return products.forUpdate(id).orElseThrow(ProductServiceImpl::missing);
    }

    private static ProductNotFoundException missing() {
        return new ProductNotFoundException("Producto inexistente");
    }

    static ProductDto dto(ProductEntity p, List<CampaignResponseDto> offers) {
        var discount = offers.stream().filter(CampaignResponseDto::isEnabled)
                .filter(c -> c.getProducts() != null && (c.getProducts().isEmpty() || c.getProducts().contains(p.getId())))
                .map(CampaignResponseDto::getDiscount)
                .filter(d -> d != null && d > 0 && d <= 1)
                .map(BigDecimal::valueOf).reduce(BigDecimal.ZERO, BigDecimal::add).min(BigDecimal.ONE);
        var price = BigDecimal.valueOf(p.getPrice()).multiply(BigDecimal.ONE.subtract(discount))
                .setScale(2, RoundingMode.HALF_UP);
        var gallery = p.getGalleries().stream().map(g -> new GalleryDto(g.getId(), g.getUrl(), p.getId())).toList();
        return ProductDto.builder().id(p.getId()).name(p.getName()).description(p.getDescription())
                .category(p.getCategoryEntity().getId()).price(price.doubleValue()).originalPrice(p.getPrice())
                .quantity(p.getQuantity().setScale(Math.max(0, p.getQuantity().stripTrailingZeros().scale()))).createdAt(p.getCreatedAt()).galleries(gallery).build();
    }
}
