package com.producto.demo.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductRequestDto {
    @NotBlank @Size(max = 255)
    private String name;
    @NotBlank @Size(max = 255)
    private String description;
    @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2)
    private Double price;
    @NotBlank @Size(max = 255)
    private String category;
    @NotNull @PositiveOrZero @Digits(integer = 9, fraction = 0)
    private BigDecimal quantity;
}
