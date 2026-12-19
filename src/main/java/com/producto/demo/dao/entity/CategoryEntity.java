


package com.producto.demo.dao.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "category")
public class CategoryEntity {

    @Id
    @NotEmpty
    private String id;
    @NotEmpty
    private String description;
    @OneToMany(mappedBy = "categoryEntity")
    private List<ProductEntity> products=new ArrayList<>();

    public CategoryEntity() {
    }

    public CategoryEntity(String id) {
        this.id = id;
    }
}
