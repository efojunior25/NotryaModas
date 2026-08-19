package com.lojamoda.xunim.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ProductRequest {
    @NotBlank(message = "O nome do produto não pode estar em branco")
    @Size(max = 100, message = "O nome do produto deve ter no máximo 100 caracteres")
    private String name;

    @NotBlank(message = "O modelo do produto não pode estar em branco")
    @Size(max = 100, message = "O modelo do produto deve ter no máximo 100 caracteres")
    private String model;

    private String description;

    @NotNull(message = "A categoria do produto não pode ser nula")
    private Long categoryId;

    @Valid
    private List<ProductVariantRequest> variants = new ArrayList<>();
}
