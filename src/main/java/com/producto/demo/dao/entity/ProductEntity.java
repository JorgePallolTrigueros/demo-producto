package com.producto.demo.dao.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "product")
public class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotEmpty
    private String name;
    @NotEmpty
    private String description;
    @PositiveOrZero
    private double price;

    @NotNull @PositiveOrZero
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(name = "created_at")
    private Date createdAt = new Date();

    @ManyToOne(optional = false)
    @JoinColumn(name="category_id", nullable=false)
    private CategoryEntity categoryEntity;

    @OneToMany(cascade = CascadeType.ALL,mappedBy = "productEntity")
    private List<GalleryEntity> galleries=new ArrayList<>();

    public void setCategoryById(final String categoryId){
        this.categoryEntity = new CategoryEntity(categoryId);
    }


    public void setGalleriesEntity(List<GalleryEntity> galleries){
        galleries.forEach(g->g.setProductEntity(this));
        this.galleries = galleries;
    }
}
