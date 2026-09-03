package com.project.urlshortener.service;

import com.project.urlshortener.entity.Url;
import com.project.urlshortener.exceptions.ShortUrlExpiredException;
import com.project.urlshortener.exceptions.ShortUrlNotFoundException;
import com.project.urlshortener.payload.CreateUrlRequest;
import com.project.urlshortener.payload.UpdateUrlRequest;
import com.project.urlshortener.repository.UrlRepository;
import com.project.urlshortener.util.Base62Encoder;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UrlService {
    @Autowired
    private UrlRepository urlRepository;
    @Autowired
    private EntityManager entityManager;
    public Url createShortUrl(CreateUrlRequest request){

        Optional<Url> existingurl = urlRepository.findByoriginalUrl(request.getOriginalUrl());
        if(existingurl.isPresent()) return existingurl.get();
        Long id = urlRepository.getNextId();
        String shortCode = Base62Encoder.encode(id);
        Url url = new Url();
        url.setId(id);
        url.setShortCode(shortCode);
        url.setOriginalUrl(request.getOriginalUrl());
        url.setExpiresAt(request.getExpiresAt());
        entityManager.persist(url);
        return url;
    }

    @Transactional(dontRollbackOn = ShortUrlExpiredException.class)
    public Url getUrlByShortCode(String shortCode){
        Url url =  urlRepository.findByShortCode(shortCode)
                .orElseThrow(()->new ShortUrlNotFoundException("short URL not found"));

        if(url.getExpiresAt() != null && !url.getExpiresAt().isAfter(LocalDateTime.now())){
            urlRepository.delete(url);
            throw new ShortUrlExpiredException("This short URL has expired and is no longer available.");
        }

        return url;

    }

    public Url updateShortUrl(String shortCode, UpdateUrlRequest updateUrlRequest) {
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(()->
                        new ShortUrlNotFoundException("short url not found"));
        url.setOriginalUrl(updateUrlRequest.getOriginalUrl());
        url.setExpiresAt(updateUrlRequest.getExpiresAt());
        return url;
    }

    public void deleteShortUrl(String shortCode){
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(()->
                        new ShortUrlNotFoundException("shirt URL not found"));
        urlRepository.delete(url);
    }

    public List<Url> getAllUrls(){
        List<Url> allUrls = urlRepository.findAll();
        return allUrls;
    }
}
