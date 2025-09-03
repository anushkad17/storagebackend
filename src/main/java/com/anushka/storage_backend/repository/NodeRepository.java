package com.anushka.storage_backend.repository;

import com.anushka.storage_backend.entity.Node;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.User;

import java.util.List;

public interface NodeRepository extends JpaRepository<Node, Long> {
    List<Node> findByOwnerAndParent(User owner, Node parent);
}
