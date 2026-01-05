package com.gulafsha.url_shortener.domain.models;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;

public record ShortUrlDto(Long id, String shortKey, String originalUrl,
                          Boolean isPrivate, LocalDateTime createdAt,
                          LocalDateTime expiresAt, UserDto createdBy,
                          Long clickCount) implements Serializable {
}
