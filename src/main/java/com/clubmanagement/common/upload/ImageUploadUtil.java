package com.clubmanagement.common.upload;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import jakarta.servlet.http.Part;

public final class ImageUploadUtil {

    public static final long MAX_FILE_SIZE = 5L * 1024 * 1024; // 5MB

    private static final Path BASE_UPLOAD_DIR = Path.of(
            System.getProperty("user.home"), "club-management-uploads");

    private static final Set<String> ALLOWED_FOLDERS = Set.of("activities", "posts");

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".webp", ".gif");

    private static final Map<String, String> CONTENT_TYPE_TO_EXT = Map.of(
            "image/jpeg", ".jpg",
            "image/jpg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp",
            "image/gif", ".gif");

    private ImageUploadUtil() {
    }

    public static Path getBaseUploadDir() {
        return BASE_UPLOAD_DIR;
    }

    /**
     * Luu anh upload vao thu muc co dinh va tra ve URL tuong doi (/contextPath/uploads/subFolder/file).
     */
    public static String saveImage(Part part, String subFolder, String contextPath) throws IOException {
        if (part == null || part.getSize() <= 0) {
            return null;
        }
        if (!ALLOWED_FOLDERS.contains(subFolder)) {
            throw new IllegalArgumentException("Thư mục lưu ảnh không hợp lệ.");
        }
        if (part.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Dung lượng ảnh không được vượt quá 5MB.");
        }

        String contentType = part.getContentType();
        String normalizedType = contentType != null ? contentType.toLowerCase(Locale.ROOT).trim() : "";
        String ext = extractExtension(part.getSubmittedFileName());

        if (ext.isEmpty()) {
            ext = CONTENT_TYPE_TO_EXT.getOrDefault(normalizedType, "");
        }

        if (!normalizedType.startsWith("image/") || !ALLOWED_EXTENSIONS.contains(ext)) {
            throw new IllegalArgumentException("Chỉ chấp nhận file ảnh JPG, JPEG, PNG, WEBP hoặc GIF.");
        }

        Path targetDir = BASE_UPLOAD_DIR.resolve(subFolder).normalize();
        Files.createDirectories(targetDir);

        String fileName = UUID.randomUUID().toString() + ext;
        Path targetFile = targetDir.resolve(fileName).normalize();
        if (!targetFile.startsWith(targetDir)) {
            throw new IllegalArgumentException("Tên file không hợp lệ.");
        }

        try (InputStream input = part.getInputStream()) {
            Files.copy(input, targetFile, StandardCopyOption.REPLACE_EXISTING);
        }

        String prefix = (contextPath != null && !contextPath.isBlank()) ? contextPath : "";
        return prefix + "/uploads/" + subFolder + "/" + fileName;
    }

    private static String extractExtension(String submittedName) {
        if (submittedName == null || submittedName.isBlank()) {
            return "";
        }
        String baseName = Path.of(submittedName).getFileName().toString();
        int dotIndex = baseName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == baseName.length() - 1) {
            return "";
        }
        return baseName.substring(dotIndex).toLowerCase(Locale.ROOT);
    }
}
