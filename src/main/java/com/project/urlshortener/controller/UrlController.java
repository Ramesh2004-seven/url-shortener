package com.project.urlshortener.controller;

import com.project.urlshortener.entity.Url;
import com.project.urlshortener.payload.CreateUrlRequest;
import com.project.urlshortener.payload.CreateUrlResponse;
import com.project.urlshortener.service.UrlService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UrlController {
    @Value("${app.base-url}")
    private String baseUrl;
    private final UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    public CreateUrlResponse createShortUrl(
            @RequestBody CreateUrlRequest request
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
}
