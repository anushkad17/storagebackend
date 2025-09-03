package com.anushka.storage_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Node.java
@Entity
@Table(name = "nodes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Node {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;              // filename or folder name
    private Boolean isFolder;         // file or folder
    private String path;              // storage path (for files only)
    private Boolean isPublic = false; // toggle for public link

    @ManyToOne
    private User owner;

    @ManyToOne
    private Node parent;              // folder hierarchy
}

