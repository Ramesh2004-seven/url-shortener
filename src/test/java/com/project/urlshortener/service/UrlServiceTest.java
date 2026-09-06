package com.project.urlshortener.service;

import com.project.urlshortener.entity.Url;
import com.project.urlshortener.exceptions.ShortUrlNotFoundException;
import com.project.urlshortener.payload.CachedUrl;
import com.project.urlshortener.payload.CreateUrlRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UrlServiceTest {

    @Autowired
    private UrlService urlService;

    @Test
    void shouldCreateShortUrl() {

        CreateUrlRequest request = new CreateUrlRequest();
        request.setOriginalUrl("https://www.google.com");

        Url url = urlService.createShortUrl(request);
        assertNotNull(url);
        assertNotNull(url.getId());
        assertNotNull(url.getShortCode());

        assertEquals(
                "https://www.google.com",
                url.getOriginalUrl()
        );

    }

    @Test
    void shouldFindUrlByShortCode() {

        CreateUrlRequest request = new CreateUrlRequest();
        request.setOriginalUrl("https://www.google.com");

        Url created = urlService.createShortUrl(request);

        CachedUrl found = urlService.getUrlByShortCode(
                created.getShortCode()
        );

        assertNotNull(found);
        assertEquals(
                created.getShortCode(),
                found.getShortCode()
        );
        assertEquals(
                "https://www.google.com",
                found.getOriginalUrl()
        );
    }

    @Test
    void shouldThrowExceptionWhenShortCodeDoesNotExist() {

        assertThrows(
                ShortUrlNotFoundException.class,
                () -> urlService.getUrlByShortCode("doesnotexist")
        );
    }

    @Test
    void shouldReturnExistingShortUrlForSameOriginalUrl() {

        CreateUrlRequest request1 = new CreateUrlRequest();
        request1.setOriginalUrl("https://www.google.com");

        Url created1 = urlService.createShortUrl(request1);

        CreateUrlRequest request2 = new CreateUrlRequest();
        request2.setOriginalUrl("https://www.google.com");

        Url created2 = urlService.createShortUrl(request2);
        assertEquals(created1.getId(), created2.getId());
        assertEquals(created1.getShortCode(), created2.getShortCode());
    }

    @Test
    void shouldReturnExistingUrlWhenOriginalUrlAlreadyExists() {

        CreateUrlRequest request1 = new CreateUrlRequest();
        request1.setOriginalUrl("https://www.google.com");

        Url created1 = urlService.createShortUrl(request1);

        CreateUrlRequest request2 = new CreateUrlRequest();
        request2.setOriginalUrl("https://www.google.com");

        Url created2 = urlService.createShortUrl(request2);
        assertEquals(created1.getId(), created2.getId());
        assertEquals(created1.getShortCode(), created2.getShortCode());
    }


}