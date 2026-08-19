package com.lojamoda.xunim.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductMediaResponse {
    private Long id;
    private String mediaType;
    private String filePath;
    private String fileName;
    private Boolean isPrimary;
    private Integer displayOrder;
}
