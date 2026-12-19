package com.producto.demo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.producto.demo.dto.CampaignResponseDto;
import com.producto.demo.service.notification.CampaingApiService;
import com.producto.demo.service.notification.ProductNotificationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.jms.support.converter.MappingJackson2MessageConverter;
import org.springframework.jms.support.converter.MessageType;
import org.springframework.web.client.RestClient;

import java.util.List;

@Configuration
public class ActiveMQConfig {
    @Bean
    @Profile("demo & !externo")
    ProductNotificationService simulation() {
        return product -> true;
    }

    @Bean
    @Profile("demo & !externo")
    CampaingApiService localCampaigns() {
        return user -> List.of();
    }

    @Bean
    @Profile("externo")
    MappingJackson2MessageConverter jsonMessages(ObjectMapper mapper) {
        var converter = new MappingJackson2MessageConverter();
        converter.setTargetType(MessageType.TEXT);
        converter.setObjectMapper(mapper);
        converter.setTypeIdPropertyName("_type");
        return converter;
    }

    @Bean
    @Profile("externo")
    CampaingApiService campaignApi(@Value("${catalog.notifications}") String base,
                                 @Value("${catalog.service-key}") String key) {
        var http = java.net.http.HttpClient.newBuilder()
                .connectTimeout(java.time.Duration.ofSeconds(2))
                .followRedirects(java.net.http.HttpClient.Redirect.NEVER).build();
        var factory = new org.springframework.http.client.JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(java.time.Duration.ofSeconds(4));
        var client = RestClient.builder().baseUrl(base).requestFactory(factory)
                .defaultHeader("X-Service-Key", key).build();
        return user -> client.get().uri("/v1/notification/campaign/{id}", user)
                .retrieve().body(new ParameterizedTypeReference<List<CampaignResponseDto>>() {});
    }
}
