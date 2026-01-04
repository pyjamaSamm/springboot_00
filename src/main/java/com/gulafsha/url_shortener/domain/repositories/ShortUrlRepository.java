package com.gulafsha.url_shortener.domain.repositories;

import com.gulafsha.url_shortener.domain.entities.ShortUrl;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShortUrlRepository extends JpaRepository<ShortUrl, Long> {
}
