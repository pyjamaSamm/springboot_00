package com.gulafsha.url_shortener.domain.services;

import com.gulafsha.url_shortener.domain.entities.ShortUrl;
import com.gulafsha.url_shortener.domain.entities.User;
import com.gulafsha.url_shortener.domain.models.ShortUrlDto;
import com.gulafsha.url_shortener.domain.models.UserDto;
import org.springframework.stereotype.Component;

@Component
public class EntityMapper {
    public ShortUrlDto toShortUrlDto(ShortUrl shortUrl)
    {
        UserDto userDto = null;
        if(shortUrl.getCreatedBy() != null)
        {
            userDto = toUserDto(shortUrl.getCreatedBy());
        }

        return new ShortUrlDto(
                shortUrl.getId(),
                shortUrl.getShortKey(),
                shortUrl.getOriginalUrl(),
                shortUrl.getIsPrivate(),
                shortUrl.getCreatedAt(),
                shortUrl.getExpiresAt(),
                userDto,
                shortUrl.getClickCount()
        );
    }

    public UserDto toUserDto(User user) {
        return new UserDto(user.getId(), user.getName());
    }
}
