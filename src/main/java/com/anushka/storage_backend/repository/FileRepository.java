package com.anushka.storage_backend.repository;

import com.anushka.storage_backend.entity.FileEntity;
import com.anushka.storage_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FileRepository extends JpaRepository<FileEntity, Long> {
    List<FileEntity> findByUser(User user);
}
