package com.lojamoda.xunim.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoryRequest {
    @NotBlank(message = "O nome da categoria não pode estar em branco")
    @Size(max = 100, message = "O nome da categoria deve ter no máximo 100 caracteres")
    private String name;

    @Size(max = 255, message = "A descrição da categoria deve ter no máximo 255 caracteres")
    private String description;
}
