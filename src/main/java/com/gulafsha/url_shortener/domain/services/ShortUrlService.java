package com.gulafsha.url_shortener.domain.services;

import com.gulafsha.url_shortener.domain.models.ShortUrlDto;
import com.gulafsha.url_shortener.domain.repositories.ShortUrlRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ShortUrlService {
    private final ShortUrlRepository shortUrlRepository;
    private final EntityMapper entityMapper;

    public ShortUrlService(ShortUrlRepository shortUrlRepository, EntityMapper entityMapper){

        this.shortUrlRepository = shortUrlRepository;
        this.entityMapper = entityMapper;
    }

    public List<ShortUrlDto> findAllPublicShortUrls()
    {
        return shortUrlRepository.findAllPublicShortUrls()
                .stream().map(entityMapper::toShortUrlDto).toList();
    }
}
