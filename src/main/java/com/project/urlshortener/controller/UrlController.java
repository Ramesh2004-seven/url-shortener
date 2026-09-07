package com.project.urlshortener.controller;

import com.project.urlshortener.entity.Url;
import com.project.urlshortener.kafka.ClickEventProducer;
import com.project.urlshortener.payload.*;
import com.project.urlshortener.service.UrlService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.nio.file.AccessDeniedException;
import java.time.LocalDateTime;
import java.util.List;

@RestController
public class UrlController {
    @Value("${app.base-url}")
    private String baseUrl;
    private final UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

   @Autowired
    private ClickEventProducer clickEventProducer;
    @PostMapping("/api/urls")
    public CreateUrlResponse createShortUrl(
            @Valid @RequestBody CreateUrlRequest request
            ){
        Url url = urlService.createShortUrl(request);
        CreateUrlResponse response  = new CreateUrlResponse();
        response.setOriginalUrl(url.getOriginalUrl());
        response.setShortCode(url.getShortCode());
        response.setShortUrl(
                baseUrl + "/" + url.getShortCode()
        );
        return response;
    }



     @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(
            @PathVariable String shortCode,
            HttpServletRequest request
    ){
        CachedUrl url = urlService.getUrlByShortCode(shortCode);

        ClickEvent clickEvent = new ClickEvent();
        clickEvent.setIpAddress(request.getRemoteAddr());
        clickEvent.setClickedAt(LocalDateTime.now());
        clickEvent.setUserAgent(request.getHeader("User-Agent"));
        clickEvent.setShortCode(shortCode);
        clickEvent.setExpiresAt(url.getExpiresAt());
        clickEventProducer.sendClickEvent(clickEvent);
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .location(URI.create(url.getOriginalUrl()))
                .build();
    }

    @PutMapping("/api/urls/{shortCode}")
    public CreateUrlResponse updateShortUrl(
            @PathVariable String shortCode,@Valid @RequestBody UpdateUrlRequest updateUrlRequest
            ) throws AccessDeniedException {
        CachedUrl url = urlService.updateShortUrl(shortCode, updateUrlRequest);
        CreateUrlResponse response  = new CreateUrlResponse();
        response.setOriginalUrl(url.getOriginalUrl());
        response.setShortCode(url.getShortCode());
        response.setShortUrl(
                baseUrl + "/" + url.getShortCode()
        );
        return response;
    }
   @DeleteMapping("/api/urls/{shortCode}")
    public ResponseEntity<Void> deleteShortUlr(@PathVariable String shortCode) throws AccessDeniedException {
        urlService.deleteShortUrl(shortCode);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/urls")
    public ResponseEntity<List<UrlResponse>> getAllUrls(){
        List<UrlResponse> allUrls = urlService.getAllUrls();
        return new ResponseEntity<>(allUrls, HttpStatus.OK);
    }
}
