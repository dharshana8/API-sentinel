package com.apisentinel.api_sentinel.repository;

import com.apisentinel.api_sentinel.entity.ApiKey;
import com.apisentinel.api_sentinel.entity.User;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApiKeyRepository extends JpaRepository<ApiKey, Long> {

    // Find API key by its SHA-256 hash (eagerly loads owner for filter identification)
    @EntityGraph(attributePaths = "user")
    Optional<ApiKey> findByKeyHash(String keyHash);

    // Get all API keys belonging to a user
    List<ApiKey> findByUser(User user);

    // Check whether a key hash already exists
    boolean existsByKeyHash(String keyHash);

    // Find active API keys for a user
    List<ApiKey> findByUserAndActiveTrue(User user);
}