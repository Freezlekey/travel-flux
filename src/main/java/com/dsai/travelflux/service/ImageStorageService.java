package com.dsai.travelflux.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

@Service
public class ImageStorageService {
    private static final Set<String> ALLOWED = Set.of("image/jpeg", "image/png", "image/gif", "image/webp");
    private final Path uploadDirectory = Path.of("uploads").toAbsolutePath().normalize();

    public String store(MultipartFile file, String type, Long id) {
        if (file == null || file.isEmpty()) return null;
        if (!ALLOWED.contains(file.getContentType())) throw new IllegalArgumentException("Solo se admiten imágenes JPEG, PNG, GIF o WEBP.");
        String extension = switch (file.getContentType()) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/gif" -> ".gif";
            default -> ".webp";
        };
        try {
            Files.createDirectories(uploadDirectory);
            Files.copy(file.getInputStream(), uploadDirectory.resolve(type + "-" + id + extension), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + type + "-" + id + extension;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar la imagen.", e);
        }
    }
}
