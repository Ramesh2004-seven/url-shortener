package com.project.urlshortener.service;

import com.project.urlshortener.entity.Url;
import com.project.urlshortener.entity.User;
import com.project.urlshortener.exceptions.ShortUrlExpiredException;
import com.project.urlshortener.exceptions.ShortUrlNotFoundException;
import com.project.urlshortener.payload.CachedUrl;
import com.project.urlshortener.payload.CreateUrlRequest;
import com.project.urlshortener.payload.UpdateUrlRequest;
import com.project.urlshortener.payload.UrlResponse;
import com.project.urlshortener.repository.UrlRepository;
import com.project.urlshortener.repository.UserRepository;
import com.project.urlshortener.util.Base62Encoder;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import java.nio.file.AccessDeniedException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UrlService {

    @Value("${app.base-url}")
    private String baseUrl;
    @Autowired
    private UrlRepository urlRepository;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CacheManager cacheManager;
    public Url createShortUrl(CreateUrlRequest request){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        String username = userDetails.getUsername();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));


        Optional<Url> existingurl = urlRepository.findByUserAndOriginalUrl(user,request.getOriginalUrl());
        if(existingurl.isPresent()) return existingurl.get();
        Long id = urlRepository.getNextId();
        String shortCode = Base62Encoder.encode(id);
        Url url = new Url();
        url.setId(id);
        url.setShortCode(shortCode);
        url.setOriginalUrl(request.getOriginalUrl());
        url.setExpiresAt(request.getExpiresAt());
        if (request.getExpiresAt() != null) {
            url.setExpiresAt(request.getExpiresAt());
        } else {
            url.setExpiresAt(LocalDateTime.now().plusDays(7));
        }
        url.setUser(user);
        entityManager.persist(url);
        return url;
    }

    @Transactional(dontRollbackOn = ShortUrlExpiredException.class)
    public CachedUrl getUrlByShortCode(String shortCode){

        Cache cache = cacheManager.getCache("urls");

        try{
            if(cache != null){
                CachedUrl cachedUrl = cache.get(shortCode, CachedUrl.class);
                if(cachedUrl != null){
                    return cachedUrl;
                }
            }
        }
        catch (Exception e){
            System.out.println("Redis unavailable, falling back to PostgreSQL");
        }
        System.out.println("------------------------------------------------------------------DB called -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------");
        Url url =  urlRepository.findByShortCode(shortCode)
                .orElseThrow(()->new ShortUrlNotFoundException("short URL not found"));

        if(url.getExpiresAt() != null && !url.getExpiresAt().isAfter(LocalDateTime.now())){
            urlRepository.delete(url);
            throw new ShortUrlExpiredException("This short URL has expired and is no longer available.");
        }

        CachedUrl cachedUrl = new CachedUrl();
        cachedUrl.setShortCode(url.getShortCode());
        cachedUrl.setOriginalUrl(url.getOriginalUrl());
        cachedUrl.setExpiresAt(url.getExpiresAt());

        if (cache != null) {
            try {
                cache.put(shortCode, cachedUrl);
            } catch (Exception e) {
                System.out.println("Redis unavailable, URL will not be cached");
            }
        }


        return cachedUrl;

    }


    @CachePut(value = "urls", key = "#shortCode")
    public CachedUrl updateShortUrl(String shortCode, UpdateUrlRequest updateUrlRequest) throws AccessDeniedException {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        UserDetails userDetails =
                (UserDetails) authentication.getPrincipal();

        String username = userDetails.getUsername();

        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() ->
                        new ShortUrlNotFoundException("short url not found"));

        if (!url.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You do not own this URL");
        }


        url.setOriginalUrl(updateUrlRequest.getOriginalUrl());
        url.setExpiresAt(updateUrlRequest.getExpiresAt());
        if (updateUrlRequest.getExpiresAt() != null) {
            url.setExpiresAt(updateUrlRequest.getExpiresAt());
        } else {
            url.setExpiresAt(LocalDateTime.now().plusDays(7));
        }
        CachedUrl cachedUrl = new CachedUrl();
        cachedUrl.setShortCode(url.getShortCode());
        cachedUrl.setOriginalUrl(url.getOriginalUrl());
        cachedUrl.setExpiresAt(url.getExpiresAt());


        return cachedUrl;
    }
    @CacheEvict(value = "urls", key = "#shortCode")
    public void deleteShortUrl(String shortCode) throws AccessDeniedException {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        UserDetails userDetails =
                (UserDetails) authentication.getPrincipal();

        String username = userDetails.getUsername();

        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() ->
                        new ShortUrlNotFoundException("short url not found"));

        if (!url.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You do not own this URL");
        }
        urlRepository.delete(url);
    }

    public List<UrlResponse> getAllUrls(){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        String username = userDetails.getUsername();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        List<Url> urls = urlRepository.findByUser(user);
        List<UrlResponse> urlResponses = new ArrayList<>();
        for(Url url: urls){
            urlResponses.add(toResponse(url));
        }
        return urlResponses;
    }

    private UrlResponse toResponse(Url url) {
        UrlResponse response = new UrlResponse();

        response.setId(url.getId());
        response.setOriginalUrl(url.getOriginalUrl());
        response.setShortCode(url.getShortCode());
        response.setShortUrl(baseUrl + "/" + url.getShortCode());
        response.setExpiresAt(url.getExpiresAt());

        return response;
    }
}
