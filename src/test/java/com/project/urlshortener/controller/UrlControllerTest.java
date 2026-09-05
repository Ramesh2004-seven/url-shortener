package com.project.urlshortener.controller;

import static org.hamcrest.Matchers.hasItem;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

    @Test
    void shouldUpdateShortUrl() throws Exception {

        CreateUrlRequest createRequest = new CreateUrlRequest();
        createRequest.setOriginalUrl("https://google.com");

        Url created = urlService.createShortUrl(createRequest);

        String shortCode = created.getShortCode();

        mockMvc.perform(
                        put("/api/urls/" + shortCode)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                    {
                        "originalUrl": "https://github.com",
                        "expiresAt": "2026-09-15T18:30:00"
                    }
                    """)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.originalUrl").value("https://github.com"))
                .andExpect(jsonPath("$.shortCode").value(shortCode));
    }

    @Test
    void shouldReturn404WhenUpdatingNonExistentShortCode() throws Exception {

        mockMvc.perform(
                        put("/api/urls/doesNotExist")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                    {
                        "originalUrl": "https://github.com"
                    }
                    """)
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
   @Test
    void shouldRejectInvalidUpdate() throws Exception{

        mockMvc.perform(
                put("/api/urls/8")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { 
                                    "originalUrl": ""
                                }
                                """)

        )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void shouldDeleteUrl() throws Exception{
        CreateUrlRequest url = new CreateUrlRequest();
        url.setOriginalUrl("https://google.com");
        Url created = urlService.createShortUrl(url);
        String shortCode = created.getShortCode();

        mockMvc.perform(
                delete("/api/urls/" + shortCode)

        )
                .andExpect(status().isNoContent());
        assertTrue(
                urlRepository.findByShortCode(shortCode).isEmpty()
        );


    }

    @Test
    void shouldReturn404WhenDeletingNonExistentShortCode() throws Exception{

        mockMvc.perform(
                        delete("/api/urls/999")

                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));


    }
   @Test
    void shouldGetAllUrls () throws Exception{
        CreateUrlRequest request1 = new CreateUrlRequest();
        request1.setOriginalUrl("https://github.com");
        Url created1 = urlService.createShortUrl(request1);

        CreateUrlRequest request2 = new CreateUrlRequest();
        request2.setOriginalUrl("https://www.google.com");
        Url created2 = urlService.createShortUrl(request2);

        String shortCode1 = created1.getShortCode();
        String shortCode2 = created2.getShortCode();

        mockMvc.perform(
                get("/api/urls")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].originalUrl", hasItem("https://github.com")))
                .andExpect(jsonPath("$[*].originalUrl", hasItem("https://www.google.com")));
    }


}
