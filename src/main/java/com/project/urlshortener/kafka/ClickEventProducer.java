package com.project.urlshortener.kafka;

import com.project.urlshortener.payload.ClickEvent;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class ClickEventProducer {
    @Autowired
    private KafkaTemplate<String, ClickEvent> kafkaTemplate;

    public void sendClickEvent(ClickEvent clickEvent){
        kafkaTemplate.send("url-clicks", clickEvent.getShortCode(), clickEvent);
    }
}
