package com.peaffee.service;

import com.peaffee.config.AppProperties;
import com.peaffee.exception.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.exception.SdkException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.HexFormat;

@Service
public class StorageService {

    private static final Logger log = LoggerFactory.getLogger(StorageService.class);

    private final Path uploadDir;
    private final SecureRandom random = new SecureRandom();

    private final R2ImageStore r2;

    public StorageService(AppProperties app, R2ImageStore r2) {
        this.r2 = r2;
        this.uploadDir = Path.of(app.uploadDir());
        try {
            Files.createDirectories(uploadDir);
        } catch (IOException e) {
            throw new RuntimeException("Cannot create upload directory: " + uploadDir, e);
        }
    }

    /** Save a WU receipt under a random name; returns the web path /uploads/<file>. */
    public String saveReceipt(String orderNo, MultipartFile file) {
        String original = file.getOriginalFilename();
        String ext = (original != null && original.lastIndexOf('.') >= 0)
                ? original.substring(original.lastIndexOf('.')) : ".jpg";
        if (ext.length() > 10 || !ext.matches("\\.[A-Za-z0-9]+")) ext = ".jpg";
        ext = ext.toLowerCase();
        byte[] bytes = new byte[6];
        random.nextBytes(bytes);
        String filename = "wu-" + orderNo + "-" + HexFormat.of().formatHex(bytes) + ext;
        try {
            file.transferTo(uploadDir.resolve(filename));
        } catch (IOException e) {
            throw ApiException.badRequest("Could not save receipt");
        }
        return "/uploads/" + filename;
    }

    /** Resolve an uploaded filename to a filesystem path, blocking traversal. */
    public Path resolve(String filename) {
        Path p = uploadDir.resolve(filename).normalize();
        if (!p.startsWith(uploadDir)) throw ApiException.forbidden("Invalid path");
        return p;
    }

    /**
     * Save a product image (raster formats only — no SVG, to avoid stored-XSS on the same
     * origin). Goes to Cloudflare R2 and returns the public URL; without R2 config (local dev)
     * it is written to uploadDir and the web path /uploads/<file> is returned.
     */
    public String saveProductImage(MultipartFile file) {
        String ct = file.getContentType();
        if (ct == null || !ct.startsWith("image/")) {
            throw ApiException.badRequest("Only image files are allowed");
        }
        String ext = switch (ct) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/gif" -> ".gif";
            default -> throw ApiException.badRequest("Unsupported image type: " + ct);
        };
        byte[] bytes = new byte[8];
        random.nextBytes(bytes);
        String filename = "product-" + HexFormat.of().formatHex(bytes) + ext;
        try {
            if (r2.enabled()) return r2.put("uploads/" + filename, file.getBytes(), ct);
            file.transferTo(uploadDir.resolve(filename));
        } catch (IOException | SdkException e) {
            log.error("Product image upload failed: {}", filename, e);
            throw ApiException.badRequest("Could not save image");
        }
        return "/uploads/" + filename;
    }
}
