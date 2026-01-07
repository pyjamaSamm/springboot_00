package com.gulafsha.url_shortener.domain.services;

import com.gulafsha.url_shortener.ApplicationProperties;
import com.gulafsha.url_shortener.domain.entities.ShortUrl;
import com.gulafsha.url_shortener.domain.models.CreateShortUrlCmd;
import com.gulafsha.url_shortener.domain.models.ShortUrlDto;
import com.gulafsha.url_shortener.domain.repositories.ShortUrlRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ShortUrlService {
    private final ShortUrlRepository shortUrlRepository;
    private final EntityMapper entityMapper;
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz1234567890";
    private static final int SHORT_KEY_LENGTH = 6;
    private static final SecureRandom RANDOM = new SecureRandom();
    private final ApplicationProperties properties;

    public ShortUrlService(ShortUrlRepository shortUrlRepository, EntityMapper entityMapper,
                           ApplicationProperties properties){

        this.shortUrlRepository = shortUrlRepository;
        this.entityMapper = entityMapper;
        this.properties = properties;
    }

    public List<ShortUrlDto> findAllPublicShortUrls()
    {
        return shortUrlRepository.findAllPublicShortUrls()
                .stream().map(entityMapper::toShortUrlDto).toList();
    }

    public ShortUrlDto createShortUrl(CreateShortUrlCmd cmd)
    {
        if(properties.validateOriginalUrl())
        {
            boolean urlExists = UrlValidator.urlExists(cmd.originalUrl());
            if (!urlExists)
            {
                throw new RuntimeException("Invalid URL: "+ cmd.originalUrl());
            }
        }

        String shortKey = generateUniqueKey();

        ShortUrl shortUrl = new ShortUrl();
        shortUrl.setOriginalUrl(cmd.originalUrl());
        shortUrl.setShortKey(shortKey);
        shortUrl.setCreatedBy(null);
        shortUrl.setIsPrivate(false);
        shortUrl.setExpiresAt(LocalDateTime.now().plusDays(properties.defaultExpiryInDays()));
        shortUrl.setCreatedAt(LocalDateTime.now());
        shortUrl.setClickCount(0L);
        shortUrlRepository.save(shortUrl);
        return entityMapper.toShortUrlDto(shortUrl);
    }

    public String generateUniqueKey(){
        String shortKey;
        do{
            shortKey = generateRandomSixDigitString();
        }while(shortUrlRepository.existsByShortKey(shortKey));
        return shortKey;
    }

    private static String generateRandomSixDigitString(){
        StringBuilder sb = new StringBuilder(SHORT_KEY_LENGTH);
        for (int i=0;i<SHORT_KEY_LENGTH;i++){
            sb.append(CHARACTERS.charAt(RANDOM.nextInt(CHARACTERS.length())));
        }
        return sb.toString();
    }

    public Optional<ShortUrlDto> accessShortUrl(String shortKey) {
        Optional<ShortUrl> shortUrlOptional = shortUrlRepository.findByShortKey(shortKey);

        if(shortUrlOptional.isEmpty()){
            return Optional.empty();
        }
        ShortUrl shortUrl = shortUrlOptional.get();
        if(shortUrl.getExpiresAt() != null && shortUrl.getExpiresAt().isBefore(LocalDateTime.now())){
            return Optional.empty();
        }
        shortUrl.setClickCount(shortUrl.getClickCount()+1);
        shortUrlRepository.save(shortUrl);
        return shortUrlOptional.map(entityMapper::toShortUrlDto);
    }
}
