package com.project.urlshortener.service;

import com.project.urlshortener.entity.Url;
import com.project.urlshortener.exceptions.ShortUrlNotFoundException;
import com.project.urlshortener.repository.UrlRepository;
import com.project.urlshortener.util.Base62Encoder;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Transactional
public class UrlService {
    @Autowired
    private UrlRepository urlRepository;
    @Autowired
    private EntityManager entityManager;
    public Url createShortUrl(String originalUrl){

        Optional<Url> existingurl = urlRepository.findByoriginalUrl(originalUrl);
        if(existingurl.isPresent()) return existingurl.get();
        Long id = urlRepository.getNextId();
        String shortCode = Base62Encoder.encode(id);
        Url url = new Url();
        url.setId(id);
        url.setShortCode(shortCode);
        url.setOriginalUrl(originalUrl);
        entityManager.persist(url);
        return url;
    }

    public Url getUrlByShortCode(String shortCode){
        return urlRepository.findByShortCode(shortCode)
                .orElseThrow(()->new ShortUrlNotFoundException("short URL not found"));
    }
}
