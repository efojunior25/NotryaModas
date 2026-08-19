package com.lojamoda.xunim.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {
    private Long id;
    private String name;
    private String model;
    private String description;
    private Boolean active;
    private CategoryResponse category;
    private List<ProductVariantResponse> variants;
    private List<ProductMediaResponse> media;
}
