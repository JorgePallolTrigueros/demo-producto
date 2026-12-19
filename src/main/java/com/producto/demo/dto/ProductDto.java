package com.producto.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductDto {
    @NotNull
    private Long id;
    @NotBlank @Size(max = 255)
    private String name;
    @NotBlank @Size(max = 255)
    private String description;
    @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2)
    private Double price;
    @PositiveOrZero
    private double originalPrice;
    @NotBlank @Size(max = 255)
    private String category;

    @NotNull @PositiveOrZero @Digits(integer = 9, fraction = 0)
    private BigDecimal quantity;
    private Date createdAt;
    @Builder.Default
    private List<GalleryDto> galleries = new ArrayList<>();
}
