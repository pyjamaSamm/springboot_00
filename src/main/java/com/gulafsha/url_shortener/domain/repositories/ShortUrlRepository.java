package com.gulafsha.url_shortener.domain.repositories;

import com.gulafsha.url_shortener.domain.entities.ShortUrl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ShortUrlRepository extends JpaRepository<ShortUrl, Long> {
    List<ShortUrl> findByIsPrivateIsFalseOrderByCreatedAtDesc(); //method name should be coherent to the variables used in the entity, only then it will work automatically without query
    /*
        alternate way to achieve the same as findByIsPrivateIsFalseOrderByCreatedAtDesc:

        @Query("select su from ShortUrl su where su.isPrivate = false order by su.createdAt desc")
        List<ShortUrl> findPublicShortUrls();
     */

    // to avoid n+1 select problem of lazy loading - using EntityGraph
    @Query("select su from ShortUrl su where su.isPrivate = false")
    @EntityGraph(attributePaths = {"createdBy"})
    Page<ShortUrl> findAllPublicShortUrls(Pageable pageable);

    boolean existsByShortKey(String shortKey);

    Optional<ShortUrl> findByShortKey(String shortKey);

    @EntityGraph(attributePaths = {"createdBy"})
    List<ShortUrl> findByCreatedByIdAndIsPrivateTrue(Long id);

    @EntityGraph(attributePaths = {"createdBy"})
    List<ShortUrl> findByCreatedByIdAndIsPrivateFalse(Long id);

    @Modifying
    @Query("""
        DELETE FROM ShortUrl s
        WHERE s.id IN :urlIds
          AND s.createdBy.email = :email
    """)
    int deleteByIdsAndUser(List<Long> urlIds, String email);
}
