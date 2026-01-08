package com.gulafsha.url_shortener.web.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateShortUrlForm(
        @NotBlank(message = "original url is required")
        String originalUrl,

        Boolean isPrivate,

        @Min(1)
        @Max(365)
        Integer expirationInDays
    ) {
}
