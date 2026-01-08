package com.gulafsha.url_shortener.domain.models;

public record CreateShortUrlCmd(
        String originalUrl,
        Boolean isPrivate,
        Integer expirationInDays,
        Long userId //will be null for guest users (not logged in)
) {
}
