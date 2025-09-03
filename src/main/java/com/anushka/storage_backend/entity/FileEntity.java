package com.anushka.storage_backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "files")
@Getter
@Setter
public class FileEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "file_name", nullable = false)
    private String filename;           // original filename

    @Column(name = "file_path", nullable = false)
    private String filePath;           // absolute path on disk

    @Column(name = "file_type")
    private String fileType;           // MIME type

    @Column(name = "file_size", nullable = false)
    private Long fileSize;             // actual size of the file in bytes

    @Column(name = "size", nullable = false)
    private Long size;                 // mirror of fileSize to satisfy DB constraint

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
