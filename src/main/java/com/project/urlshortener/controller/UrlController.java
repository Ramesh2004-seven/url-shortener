package com.project.urlshortener.controller;

import com.project.urlshortener.entity.Url;
import com.project.urlshortener.payload.CreateUrlRequest;
import com.project.urlshortener.payload.CreateUrlResponse;
import com.project.urlshortener.service.UrlService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.URL;

@RestController
@RequestMapping("/api/urls")
public class UrlController {
    @Value("${app.base-url}")
    private String baseUrl;
    private final UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }
    @PostMapping
    public CreateUrlResponse createShortUrl(
            @Valid @RequestBody CreateUrlRequest request
            ){
        Url url = urlService.createShortUrl(request.getOriginalUrl());
        return toResponse(url);
    }
    private CreateUrlResponse toResponse(Url url){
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
            @PathVariable String shortCode
    ){
        Url url = urlService.getUrlByShortCode(shortCode);
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .location(URI.create(url.getOriginalUrl()))
                .build();
    }
}
