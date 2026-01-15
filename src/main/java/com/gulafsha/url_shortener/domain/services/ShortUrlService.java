package com.gulafsha.url_shortener.domain.services;

import com.gulafsha.url_shortener.ApplicationProperties;
import com.gulafsha.url_shortener.domain.entities.ShortUrl;
import com.gulafsha.url_shortener.domain.entities.User;
import com.gulafsha.url_shortener.domain.models.CreateShortUrlCmd;
import com.gulafsha.url_shortener.domain.models.PagedResult;
import com.gulafsha.url_shortener.domain.models.ShortUrlDto;
import com.gulafsha.url_shortener.domain.repositories.ShortUrlRepository;
import com.gulafsha.url_shortener.domain.repositories.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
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
    private final UserRepository userRepository;

    public ShortUrlService(ShortUrlRepository shortUrlRepository, EntityMapper entityMapper,
                           ApplicationProperties properties, UserRepository userRepository){

        this.shortUrlRepository = shortUrlRepository;
        this.entityMapper = entityMapper;
        this.properties = properties;
        this.userRepository = userRepository;
    }

    public PagedResult<ShortUrlDto> findAllPublicShortUrls(int pageNo, int pageSize)
    {
        // since page no starts with 0 in pagination
        pageNo = pageNo > 1 ? pageNo - 1 : 0;

        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<ShortUrlDto> shortUrlDtoPage = shortUrlRepository.findAllPublicShortUrls(pageable)
                .map(entityMapper::toShortUrlDto);
        return PagedResult.from(shortUrlDtoPage);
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

        if(cmd.userId() == null) {
            shortUrl.setCreatedBy(null);
            shortUrl.setIsPrivate(false);
            shortUrl.setExpiresAt(LocalDateTime.now().plusDays(properties.defaultExpiryInDays()));
        }else{
            shortUrl.setCreatedBy(userRepository.findById(cmd.userId()).orElseThrow());
            shortUrl.setIsPrivate(cmd.isPrivate() != null && cmd.isPrivate());
            shortUrl.setExpiresAt(cmd.expirationInDays() != null ? LocalDateTime.now().plus(cmd.expirationInDays(), ChronoUnit.DAYS) : null);
        }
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

    public Optional<ShortUrlDto> accessShortUrl(String shortKey, Long userId) {
        Optional<ShortUrl> shortUrlOptional = shortUrlRepository.findByShortKey(shortKey);

        if(shortUrlOptional.isEmpty()){
            return Optional.empty();
        }
        ShortUrl shortUrl = shortUrlOptional.get();
        if(shortUrl.getExpiresAt() != null && shortUrl.getExpiresAt().isBefore(LocalDateTime.now())){
            return Optional.empty();
        }

        if(shortUrl.getIsPrivate() != null && shortUrl.getIsPrivate() && shortUrl.getCreatedBy() != null &&
                !Objects.equals(shortUrl.getCreatedBy().getId(), userId))
        {
            return Optional.empty();
        }
        shortUrl.setClickCount(shortUrl.getClickCount()+1);
        shortUrlRepository.save(shortUrl);
        return shortUrlOptional.map(entityMapper::toShortUrlDto);
    }

    public List<ShortUrlDto> findAllPrivateShortUrlsForUser(User currentUser) {
        if (currentUser == null){
            return new ArrayList<>();
        }
        return shortUrlRepository.findByCreatedByIdAndIsPrivateTrue(currentUser.getId())
                .stream().map(entityMapper::toShortUrlDto).toList();
    }

    public List<ShortUrlDto> findAllPublicShortUrlsForUser(User currentUser) {
        if (currentUser == null){
            return new ArrayList<>();
        }
        return shortUrlRepository.findByCreatedByIdAndIsPrivateFalse(currentUser.getId())
                    .stream().map(entityMapper::toShortUrlDto).toList();

    }

    public void deleteUserUrls(List<Long> urlIds, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found."));
        int deletedCount = shortUrlRepository.deleteByIdsAndUser(urlIds, email);

        if(deletedCount == 0){
            throw new RuntimeException("No URLs were deleted.");
        }
    }
}
