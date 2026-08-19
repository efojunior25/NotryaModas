package com.lojamoda.xunim.controller;

import com.lojamoda.xunim.dto.request.ProductRequest;
import com.lojamoda.xunim.dto.request.ProductVariantRequest;
import com.lojamoda.xunim.dto.response.ProductMediaResponse;
import com.lojamoda.xunim.dto.response.ProductResponse;
import com.lojamoda.xunim.dto.response.ProductVariantResponse;
import com.lojamoda.xunim.service.ProductMediaService;
import com.lojamoda.xunim.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final ProductMediaService productMediaService;

    // GET /api/products — público, paginado, com filtros opcionais
    @GetMapping
    public ResponseEntity<Page<ProductResponse>> listAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @PageableDefault(size = 12, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(productService.findAll(search, categoryId, pageable));
    }

    // GET /api/products/{id} — público, detalhe completo
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.findById(id));
    }

    // POST /api/products — ADMIN
    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.create(request));
    }

    // PUT /api/products/{id} — ADMIN
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> update(@PathVariable Long id,
                                                  @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(productService.update(id, request));
    }

    // DELETE /api/products/{id} — ADMIN, soft delete
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> softDelete(@PathVariable Long id) {
        productService.softDelete(id);
        return ResponseEntity.noContent().build();
    }

    // POST /api/products/{id}/variants — ADMIN
    @PostMapping("/{id}/variants")
    public ResponseEntity<ProductVariantResponse> addVariant(@PathVariable Long id,
                                                             @Valid @RequestBody ProductVariantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.addVariant(id, request));
    }

    // DELETE /api/products/{id}/variants/{variantId} — ADMIN
    @DeleteMapping("/{id}/variants/{variantId}")
    public ResponseEntity<Void> deleteVariant(@PathVariable Long id,
                                              @PathVariable Long variantId) {
        productService.deleteVariant(id, variantId);
        return ResponseEntity.noContent().build();
    }

    // POST /api/products/{id}/media — ADMIN, multipart/form-data
    @PostMapping(value = "/{id}/media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductMediaResponse> addMedia(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "isPrimary", defaultValue = "false") boolean isPrimary) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productMediaService.addMedia(id, file, isPrimary));
    }

    // DELETE /api/products/{id}/media/{mediaId} — ADMIN
    @DeleteMapping("/{id}/media/{mediaId}")
    public ResponseEntity<Void> deleteMedia(@PathVariable Long id,
                                            @PathVariable Long mediaId) {
        productMediaService.deleteMedia(id, mediaId);
        return ResponseEntity.noContent().build();
    }
}
