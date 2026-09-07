package com.project.urlshortener.controller;

import com.project.urlshortener.kafka.ClickEventProducer;
import com.project.urlshortener.payload.ClickEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class KafkaController {
    @Autowired
    private ClickEventProducer clickEventProducer;
    @PostMapping("/test/kafka")
    public String testKafka(@RequestBody ClickEvent clickEvent){
        clickEventProducer.sendClickEvent(clickEvent);
        return "Click event sent";
    }

}
