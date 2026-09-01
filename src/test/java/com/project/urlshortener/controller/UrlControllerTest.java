package com.project.urlshortener.controller;


import com.project.urlshortener.entity.Url;
import com.project.urlshortener.payload.CreateUrlRequest;
import com.project.urlshortener.repository.UrlRepository;
import com.project.urlshortener.service.UrlService;
import com.project.urlshortener.util.Base62Encoder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class UrlControllerTest {
    @Autowired
    private UrlService urlService;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UrlRepository urlRepository;
    @Test
    void shouldCreateShortUrl() throws Exception {

        mockMvc.perform(
                        post("/api/urls")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "originalUrl": "https://www.google.com"
                            }
                            """)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.originalUrl")
                        .value("https://www.google.com"))
                .andExpect(jsonPath("$.shortCode")
                        .exists())
                .andExpect(jsonPath("$.shortUrl")
                        .exists());
    }

    @Test
    void shouldRejectEmptyUrl() throws Exception {

        mockMvc.perform(
                        post("/api/urls")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "originalUrl": ""
                            }
                            """)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status")
                        .value(400))
                .andExpect(jsonPath("$.message")
                        .exists());
    }

    @Test
    void shouldRedirectToOriginalUrl() throws Exception {

        CreateUrlRequest request = new CreateUrlRequest();
        request.setOriginalUrl("https://www.google.com");

        Url url = urlService.createShortUrl(request);

        mockMvc.perform(
                        get("/api/urls/" + url.getShortCode())
                )
                .andExpect(status().isFound())
                .andExpect(header().string(
                        "Location",
                        "https://www.google.com"
                ));
    }

    @Test
    void shouldReturn404WhenShortCodeDoesNotExist() throws Exception {

        mockMvc.perform(
                        get("/api/urls/does-not-exist")
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status")
                        .value(404))
                .andExpect(jsonPath("$.message")
                        .value("short URL not found"));
    }

    @Test
    void shouldRejectExpiredUrl() throws Exception {
        mockMvc.perform(
                        post("/api/urls")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                    {
                        "originalUrl": "https://example.com",
                        "expiresAt": "2020-01-01T10:00:00"
                    }
                    """)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void shouldReturn410WhenUrlHasExpired() throws Exception {
        CreateUrlRequest request = new CreateUrlRequest();
        request.setOriginalUrl("https://example.com");
        request.setExpiresAt(
                LocalDateTime.now().plusSeconds(1)
        );

        Url created = urlService.createShortUrl(request);

        Thread.sleep(1500);

        mockMvc.perform(
                        get("/api/urls/" + created.getShortCode())
                )
                .andExpect(status().isGone())
                .andExpect(jsonPath("$.status").value(410))
                .andExpect(jsonPath("$.message")
                        .value("This short URL has expired and is no longer available."));
    }

    @Test
    void shouldDeleteExpiredUrlAfterAccess() throws Exception {

        CreateUrlRequest request = new CreateUrlRequest();
        request.setOriginalUrl("https://expired-example.com");
        request.setExpiresAt(
                LocalDateTime.now().minusMinutes(10)
        );

        Url expiredUrl = new Url();

        Long id = urlRepository.getNextId();

        expiredUrl.setId(id);
        expiredUrl.setShortCode(Base62Encoder.encode(id));
        expiredUrl.setOriginalUrl(request.getOriginalUrl());
        expiredUrl.setExpiresAt(request.getExpiresAt());

        urlRepository.save(expiredUrl);

        String shortCode = expiredUrl.getShortCode();

        mockMvc.perform(
                        get("/api/urls/" + shortCode)
                )
                .andExpect(status().isGone());

        assertTrue(
                urlRepository.findByShortCode(shortCode).isEmpty()
        );
    }
}
