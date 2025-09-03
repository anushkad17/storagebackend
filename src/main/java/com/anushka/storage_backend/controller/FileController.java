package com.anushka.storage_backend.controller;

import com.anushka.storage_backend.entity.FileEntity;
import com.anushka.storage_backend.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    // Upload file
    @PostMapping("/upload")
    public ResponseEntity<FileEntity> uploadFile(@RequestParam("file") MultipartFile file,
                                                 Authentication authentication) throws IOException {
        String userEmail = authentication.getName();
        FileEntity savedFile = fileService.uploadFile(file, userEmail);
        return ResponseEntity.ok(savedFile);
    }

    // Download file
    @GetMapping("/download/{id}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable Long id) throws IOException {
        byte[] fileData = fileService.downloadFile(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"file_" + id + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(fileData);
    }

    // Delete file
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteFile(@PathVariable Long id) throws IOException {
        fileService.deleteFile(id);
        return ResponseEntity.ok("File deleted successfully");
    }

    // List all files of logged-in user
    @GetMapping("/list")
    public ResponseEntity<List<FileEntity>> listUserFiles(Authentication authentication) {
        String userEmail = authentication.getName();
        List<FileEntity> files = fileService.listUserFiles(userEmail);
        return new ResponseEntity<>(files, HttpStatus.OK);
    }
}
