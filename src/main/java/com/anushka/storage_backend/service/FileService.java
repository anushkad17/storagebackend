package com.anushka.storage_backend.service;

import com.anushka.storage_backend.entity.FileEntity;
import com.anushka.storage_backend.entity.User;
import com.anushka.storage_backend.repository.FileRepository;
import com.anushka.storage_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileService {

    private static final Logger logger = LoggerFactory.getLogger(FileService.class);

    private final FileRepository fileRepo;
    private final UserRepository userRepo;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    /**
     * Upload file to disk and save metadata to DB
     */
    public FileEntity uploadFile(MultipartFile file, String userEmail) throws IOException {
        // 1️⃣ Find user
        User user = userRepo.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 2️⃣ Validate and sanitize filename
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            throw new RuntimeException("Invalid file name");
        }
        String safeFilename = Paths.get(originalFilename).getFileName().toString();
        safeFilename = safeFilename.replaceAll("[^A-Za-z0-9._-]", "_");

        // 3️⃣ Prepare upload directory
        Path rootLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        if (Files.exists(rootLocation) && !Files.isDirectory(rootLocation)) {
            Path backupPath = Paths.get(rootLocation + "_backup_" + System.currentTimeMillis());
            Files.move(rootLocation, backupPath, StandardCopyOption.REPLACE_EXISTING);
            logger.warn("Renamed non-directory path {} to {}", rootLocation, backupPath);
        }
        Files.createDirectories(rootLocation);

        // 4️⃣ Save file to disk with unique name
        String uniquePrefix = System.currentTimeMillis() + "_" + UUID.randomUUID();
        Path destination = rootLocation.resolve(uniquePrefix + "_" + safeFilename);
        Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
        logger.info("Saved file to disk: {}", destination);

        // 5️⃣ Save metadata in DB
        FileEntity fileEntity = new FileEntity();
        fileEntity.setFilename(safeFilename);           // original filename
        fileEntity.setFileType(file.getContentType());
        fileEntity.setFilePath(destination.toString());
        fileEntity.setFileSize(file.getSize());         // actual file size
        fileEntity.setSize(file.getSize());             // ✅ set size to avoid NOT NULL violation
        fileEntity.setCreatedAt(LocalDateTime.now());   // track creation time
        fileEntity.setUser(user);

        return fileRepo.save(fileEntity);
    }

    /**
     * Download file by ID
     */
    public byte[] downloadFile(Long fileId) throws IOException {
        FileEntity fileEntity = fileRepo.findById(fileId)
                .orElseThrow(() -> new RuntimeException("File not found"));

        Path path = Paths.get(fileEntity.getFilePath());
        if (!Files.exists(path)) {
            throw new RuntimeException("File not found on disk: " + path);
        }
        return Files.readAllBytes(path);
    }

    /**
     * Delete file by ID
     */
    public void deleteFile(Long fileId) throws IOException {
        FileEntity fileEntity = fileRepo.findById(fileId)
                .orElseThrow(() -> new RuntimeException("File not found"));

        Path path = Paths.get(fileEntity.getFilePath());
        Files.deleteIfExists(path);
        fileRepo.delete(fileEntity);
        logger.info("Deleted file {} and metadata", fileEntity.getFilename());
    }

    /**
     * List all files uploaded by a user
     */
    public List<FileEntity> listUserFiles(String userEmail) {
        User user = userRepo.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return fileRepo.findByUser(user);
    }
}
