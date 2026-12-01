package com.apisentinel.api_sentinel.repository;

import com.apisentinel.api_sentinel.dto.ApiKeyUsageResponse;
import com.apisentinel.api_sentinel.dto.EndpointUsageResponse;
import com.apisentinel.api_sentinel.entity.ApiKey;
import com.apisentinel.api_sentinel.entity.ApiUsage;
import com.apisentinel.api_sentinel.entity.User;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ApiUsageRepository extends JpaRepository<ApiUsage, Long> {

    List<ApiUsage> findByApiKeyOrderByRequestedAtDesc(ApiKey apiKey);

    long countByApiKey(ApiKey apiKey);

    long countByApiKeyUser(User user);

    @Query("""
            SELECT COUNT(u) FROM ApiUsage u
            WHERE u.apiKey.user = :user
              AND u.responseStatus >= 200 AND u.responseStatus < 300
            """)
    long countSuccessfulByUser(@Param("user") User user);

    @Query("""
            SELECT COUNT(u) FROM ApiUsage u
            WHERE u.apiKey.user = :user
              AND u.responseStatus >= 400
            """)
    long countFailedByUser(@Param("user") User user);

    @Query("""
            SELECT COUNT(u) FROM ApiUsage u
            WHERE u.apiKey.user = :user
              AND u.responseStatus = 429
            """)
    long countRateLimitedByUser(@Param("user") User user);

    @Query("""
            SELECT COUNT(u) FROM ApiUsage u
            WHERE u.apiKey.user = :user
              AND u.requestedAt >= :since
            """)
    long countByUserSince(@Param("user") User user, @Param("since") LocalDateTime since);

    @Query("""
            SELECT COUNT(u) FROM ApiUsage u
            WHERE u.apiKey.user = :user
              AND u.requestedAt >= :since
              AND u.responseStatus >= 200 AND u.responseStatus < 300
            """)
    long countSuccessfulByUserSince(@Param("user") User user, @Param("since") LocalDateTime since);

    @Query("""
            SELECT COUNT(u) FROM ApiUsage u
            WHERE u.apiKey.user = :user
              AND u.requestedAt >= :since
              AND u.responseStatus >= 400
            """)
    long countFailedByUserSince(@Param("user") User user, @Param("since") LocalDateTime since);

    @Query("""
            SELECT COUNT(u) FROM ApiUsage u
            WHERE u.apiKey.user = :user
              AND u.requestedAt >= :since
              AND u.responseStatus = 429
            """)
    long countRateLimitedByUserSince(@Param("user") User user, @Param("since") LocalDateTime since);

    @Query("""
            SELECT new com.apisentinel.api_sentinel.dto.ApiKeyUsageResponse(
                u.apiKey.id,
                u.apiKey.keyName,
                COUNT(u),
                SUM(CASE WHEN u.responseStatus >= 200 AND u.responseStatus < 300 THEN 1 ELSE 0 END),
                SUM(CASE WHEN u.responseStatus >= 400 THEN 1 ELSE 0 END),
                SUM(CASE WHEN u.responseStatus = 429 THEN 1 ELSE 0 END)
            )
            FROM ApiUsage u
            WHERE u.apiKey.user = :user
            GROUP BY u.apiKey.id, u.apiKey.keyName
            ORDER BY COUNT(u) DESC
            """)
    List<ApiKeyUsageResponse> findUsageByApiKeyForUser(@Param("user") User user);

    @Query("""
            SELECT new com.apisentinel.api_sentinel.dto.EndpointUsageResponse(
                u.endpoint,
                u.httpMethod,
                COUNT(u)
            )
            FROM ApiUsage u
            WHERE u.apiKey.user = :user
            GROUP BY u.endpoint, u.httpMethod
            ORDER BY COUNT(u) DESC
            """)
    List<EndpointUsageResponse> findTopEndpointsForUser(@Param("user") User user, Pageable pageable);

    @EntityGraph(attributePaths = "apiKey")
    List<ApiUsage> findByApiKeyUserOrderByRequestedAtDesc(User user, Pageable pageable);

    @EntityGraph(attributePaths = "apiKey")
    List<ApiUsage> findByApiKeyAndApiKeyUserOrderByRequestedAtDesc(ApiKey apiKey, User user, Pageable pageable);
}
