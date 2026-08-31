package com.project.urlshortener;

import com.project.urlshortener.entity.Url;
import com.project.urlshortener.exceptions.ShortUrlNotFoundException;
import com.project.urlshortener.service.UrlService;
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

        Url url = urlService.createShortUrl(
                "https://www.google.com"
        );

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

        Url created = urlService.createShortUrl(
                "https://www.google.com"
        );

        Url found = urlService.getUrlByShortCode(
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

        Url first = urlService.createShortUrl(
                "https://www.google.com"
        );

        Url second = urlService.createShortUrl(
                "https://www.google.com"
        );

        assertEquals(first.getId(), second.getId());
        assertEquals(first.getShortCode(), second.getShortCode());
    }
}