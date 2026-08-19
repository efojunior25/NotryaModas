package com.lojamoda.xunim.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProductVariantRequest {
    @NotBlank(message = "O tamanho não pode estar em branco")
    @Size(max = 20, message = "O tamanho deve ter no máximo 20 caracteres")
    private String size;

    @NotBlank(message = "A cor não pode estar em branco")
    @Size(max = 50, message = "A cor deve ter no máximo 50 caracteres")
    private String color;

    @NotNull(message = "A quantidade em estoque não pode ser nula")
    @Min(value = 0, message = "A quantidade em estoque não pode ser negativa")
    private Integer stockQuantity;
}
