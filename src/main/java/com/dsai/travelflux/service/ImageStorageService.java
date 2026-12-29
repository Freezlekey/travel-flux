package com.dsai.travelflux.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Set;

@Service
public class ImageStorageService {
    private static final Set<String> ALLOWED = Set.of("image/jpeg", "image/png", "image/gif", "image/webp");
    private final Path uploadDirectory = Path.of("uploads").toAbsolutePath().normalize();

    public void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "La imagen es obligatoria.");
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED.contains(contentType.toLowerCase())) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Solo se admiten imágenes JPEG, PNG, GIF o WEBP.");
        }
        try {
            byte[] header = file.getBytes();
            boolean valid = switch (contentType.toLowerCase()) {
                case "image/jpeg" -> header.length >= 3 && (header[0] & 0xff) == 0xff && (header[1] & 0xff) == 0xd8 && (header[2] & 0xff) == 0xff;
                case "image/png" -> header.length >= 8 && (header[0] & 0xff) == 0x89 && header[1] == 'P' && header[2] == 'N' && header[3] == 'G';
                case "image/gif" -> header.length >= 6 && new String(header, 0, 6, java.nio.charset.StandardCharsets.US_ASCII).matches("GIF8[79]a");
                case "image/webp" -> header.length >= 12 && new String(header, 0, 4, java.nio.charset.StandardCharsets.US_ASCII).equals("RIFF") && new String(header, 8, 4, java.nio.charset.StandardCharsets.US_ASCII).equals("WEBP");
                default -> false;
            };
            if (!valid) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "El contenido del archivo no coincide con una imagen válida.");
        } catch (IOException e) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "No se pudo leer la imagen.", e);
        }
    }

    public String store(MultipartFile file, String type, Long id) {
        if (file == null || file.isEmpty()) return null;
        validate(file);
        String extension = switch (file.getContentType().toLowerCase()) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/gif" -> ".gif";
            default -> ".webp";
        };
        try {
            Files.createDirectories(uploadDirectory);
            Path target = uploadDirectory.resolve(type + "-" + id + extension);
            Path temporary = Files.createTempFile(uploadDirectory, type + "-" + id + "-", ".tmp");
            try {
                Files.copy(file.getInputStream(), temporary, StandardCopyOption.REPLACE_EXISTING);
                try {
                    Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (java.nio.file.AtomicMoveNotSupportedException ignored) {
                    Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temporary);
            }
            return "/uploads/" + type + "-" + id + extension;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar la imagen.", e);
        }
    }

    public void delete(String publicPath) {
        if (publicPath == null || !publicPath.startsWith("/uploads/")) return;
        String filename = publicPath.substring("/uploads/".length());
        if (filename.isBlank() || filename.contains("/") || filename.contains("\\") || filename.contains("..")) return;
        try {
            Files.deleteIfExists(uploadDirectory.resolve(filename).normalize());
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo eliminar la imagen.", e);
        }
    }
}
