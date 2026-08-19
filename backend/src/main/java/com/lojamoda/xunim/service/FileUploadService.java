package com.lojamoda.xunim.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class FileUploadService {

    private static final List<String> ALLOWED_CONTENT_TYPES = List.of(
            "image/jpeg", "image/png", "image/webp"
    );
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024L; // 5MB

    @Value("${app.upload.dir:./uploads/products}")
    private String uploadDir;

    /**
     * Valida e salva o arquivo no disco.
     * @return URL pública relativa para acesso via HTTP (ex: /uploads/products/uuid.jpg)
     */
    public String store(MultipartFile file) {
        validateFile(file);

        String originalFilename = file.getOriginalFilename();
        String extension = getExtension(originalFilename);
        String uniqueFileName = UUID.randomUUID() + "." + extension;

        try {
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);

            Path targetLocation = uploadPath.resolve(uniqueFileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            log.info("Arquivo salvo: {}", targetLocation);
            return "/uploads/products/" + uniqueFileName;

        } catch (IOException ex) {
            throw new RuntimeException("Falha ao salvar o arquivo: " + originalFilename, ex);
        }
    }

    /**
     * Remove o arquivo físico do disco dado o caminho relativo.
     */
    public void delete(String filePath) {
        try {
            // filePath = /uploads/products/uuid.jpg → só queremos o nome do arquivo
            String fileName = Paths.get(filePath).getFileName().toString();
            Path targetLocation = Paths.get(uploadDir).toAbsolutePath().normalize().resolve(fileName);
            Files.deleteIfExists(targetLocation);
            log.info("Arquivo removido: {}", targetLocation);
        } catch (IOException ex) {
            log.warn("Não foi possível remover o arquivo: {}", filePath);
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("O arquivo enviado está vazio");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("O arquivo excede o tamanho máximo permitido de 5MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new IllegalArgumentException(
                    "Tipo de arquivo não permitido. Envie apenas JPG, PNG ou WebP");
        }
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "jpg";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
    }
}
