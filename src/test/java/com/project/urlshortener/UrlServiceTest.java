package com.project.urlshortener;

import com.project.urlshortener.entity.Url;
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

        Url url = urlService.getUrlByShortCode("8");

        assertNotNull(url);
        assertEquals("8", url.getShortCode());
        assertEquals(
                "https://www.google.com",
                url.getOriginalUrl()
        );
    }
}