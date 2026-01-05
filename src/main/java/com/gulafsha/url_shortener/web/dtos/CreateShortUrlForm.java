package com.gulafsha.url_shortener.web.dtos;

import jakarta.validation.constraints.NotBlank;

public record CreateShortUrlForm(
        @NotBlank(message = "original url is required")
        String originalUrl
    ) {
}
