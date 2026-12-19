package com.producto.demo.dao.repository;

import com.producto.demo.dao.entity.ProductEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {
    boolean existsByCategoryEntity_Id(String id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from ProductEntity p where p.id = :id")
    Optional<ProductEntity> forUpdate(Long id);

    @EntityGraph(attributePaths = {"categoryEntity", "galleries"})
    List<ProductEntity> findAll();
}
