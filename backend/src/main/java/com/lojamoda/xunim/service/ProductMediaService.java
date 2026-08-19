package com.lojamoda.xunim.service;

import com.lojamoda.xunim.dto.response.ProductMediaResponse;
import com.lojamoda.xunim.entity.Product;
import com.lojamoda.xunim.entity.ProductMedia;
import com.lojamoda.xunim.exception.ResourceNotFoundException;
import com.lojamoda.xunim.repository.ProductMediaRepository;
import com.lojamoda.xunim.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class ProductMediaService {

    private final ProductRepository productRepository;
    private final ProductMediaRepository mediaRepository;
    private final FileUploadService fileUploadService;

    @Transactional
    public ProductMediaResponse addMedia(Long productId, MultipartFile file, boolean isPrimary) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com o ID: " + productId));

        // Salva o arquivo no disco e obtém a URL pública
        String filePath = fileUploadService.store(file);
        String fileName = file.getOriginalFilename();

        // Calcula a ordem de exibição
        int displayOrder = mediaRepository.findByProductId(productId).size() + 1;

        ProductMedia media = ProductMedia.builder()
                .product(product)
                .filePath(filePath)
                .fileName(fileName)
                .isPrimary(isPrimary)
                .displayOrder(displayOrder)
                .build();

        ProductMedia saved = mediaRepository.save(media);

        // Se marcado como principal, desmarca as demais imagens
        if (isPrimary) {
            mediaRepository.clearPrimaryExcept(productId, saved.getId());
        }

        return toResponse(saved);
    }

    @Transactional
    public void deleteMedia(Long productId, Long mediaId) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Produto não encontrado com o ID: " + productId);
        }
        ProductMedia media = mediaRepository.findById(mediaId)
                .orElseThrow(() -> new ResourceNotFoundException("Mídia não encontrada com o ID: " + mediaId));

        // Apaga o arquivo físico do disco
        fileUploadService.delete(media.getFilePath());
        mediaRepository.delete(media);
    }

    private ProductMediaResponse toResponse(ProductMedia media) {
        return ProductMediaResponse.builder()
                .id(media.getId())
                .mediaType(media.getMediaType().name())
                .filePath(media.getFilePath())
                .fileName(media.getFileName())
                .isPrimary(media.getIsPrimary())
                .displayOrder(media.getDisplayOrder())
                .build();
    }
}
