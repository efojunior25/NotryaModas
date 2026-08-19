package com.lojamoda.xunim.service;

import com.lojamoda.xunim.dto.request.ProductRequest;
import com.lojamoda.xunim.dto.request.ProductVariantRequest;
import com.lojamoda.xunim.dto.response.CategoryResponse;
import com.lojamoda.xunim.dto.response.ProductMediaResponse;
import com.lojamoda.xunim.dto.response.ProductResponse;
import com.lojamoda.xunim.dto.response.ProductVariantResponse;
import com.lojamoda.xunim.entity.Category;
import com.lojamoda.xunim.entity.Product;
import com.lojamoda.xunim.entity.ProductVariant;
import com.lojamoda.xunim.exception.ResourceNotFoundException;
import com.lojamoda.xunim.repository.CategoryRepository;
import com.lojamoda.xunim.repository.ProductRepository;
import com.lojamoda.xunim.repository.ProductVariantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductVariantRepository variantRepository;

    @Transactional(readOnly = true)
    public Page<ProductResponse> findAll(String search, Long categoryId, Pageable pageable) {
        return productRepository.findFilteredActive(
                (search != null && search.isBlank()) ? null : search,
                categoryId,
                pageable
        ).map(this::toSummaryResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        Product product = productRepository.findActiveByIdWithRelationships(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com o ID: " + id));
        return toDetailResponse(product);
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada com o ID: " + request.getCategoryId()));

        Product product = Product.builder()
                .name(request.getName())
                .model(request.getModel())
                .description(request.getDescription())
                .category(category)
                .active(true)
                .build();

        if (request.getVariants() != null) {
            for (ProductVariantRequest varReq : request.getVariants()) {
                ProductVariant variant = ProductVariant.builder()
                        .product(product)
                        .size(varReq.getSize())
                        .color(varReq.getColor())
                        .stockQuantity(varReq.getStockQuantity())
                        .active(true)
                        .build();
                product.getVariants().add(variant);
            }
        }

        return toDetailResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com o ID: " + id));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada com o ID: " + request.getCategoryId()));

        product.setName(request.getName());
        product.setModel(request.getModel());
        product.setDescription(request.getDescription());
        product.setCategory(category);

        return toDetailResponse(productRepository.save(product));
    }

    @Transactional
    public void softDelete(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com o ID: " + id));
        product.setActive(false);
        productRepository.save(product);
    }

    @Transactional
    public ProductVariantResponse addVariant(Long productId, ProductVariantRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com o ID: " + productId));

        ProductVariant variant = ProductVariant.builder()
                .product(product)
                .size(request.getSize())
                .color(request.getColor())
                .stockQuantity(request.getStockQuantity())
                .active(true)
                .build();

        return toVariantResponse(variantRepository.save(variant));
    }

    @Transactional
    public void deleteVariant(Long productId, Long variantId) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Produto não encontrado com o ID: " + productId);
        }
        ProductVariant variant = variantRepository.findById(variantId)
                .orElseThrow(() -> new ResourceNotFoundException("Variação não encontrada com o ID: " + variantId));
        variantRepository.delete(variant);
    }

    // -- Mapping helpers --

    private ProductResponse toSummaryResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .model(product.getModel())
                .description(product.getDescription())
                .active(product.getActive())
                .category(product.getCategory() != null ? CategoryResponse.builder()
                        .id(product.getCategory().getId())
                        .name(product.getCategory().getName())
                        .build() : null)
                .variants(List.of())
                .media(List.of())
                .build();
    }

    private ProductResponse toDetailResponse(Product product) {
        List<ProductVariantResponse> variants = product.getVariants().stream()
                .map(this::toVariantResponse)
                .collect(Collectors.toList());

        List<ProductMediaResponse> media = product.getMedia().stream()
                .map(m -> ProductMediaResponse.builder()
                        .id(m.getId())
                        .mediaType(m.getMediaType().name())
                        .filePath(m.getFilePath())
                        .fileName(m.getFileName())
                        .isPrimary(m.getIsPrimary())
                        .displayOrder(m.getDisplayOrder())
                        .build())
                .collect(Collectors.toList());

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .model(product.getModel())
                .description(product.getDescription())
                .active(product.getActive())
                .category(product.getCategory() != null ? CategoryResponse.builder()
                        .id(product.getCategory().getId())
                        .name(product.getCategory().getName())
                        .description(product.getCategory().getDescription())
                        .build() : null)
                .variants(variants)
                .media(media)
                .build();
    }

    private ProductVariantResponse toVariantResponse(ProductVariant v) {
        return ProductVariantResponse.builder()
                .id(v.getId())
                .size(v.getSize())
                .color(v.getColor())
                .stockQuantity(v.getStockQuantity())
                .active(v.getActive())
                .build();
    }
}
