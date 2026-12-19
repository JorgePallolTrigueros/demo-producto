package com.producto.demo.service.notification;

import com.producto.demo.dto.ProductDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@Profile("externo")
public class ActiveMQProductNotificationService implements ProductNotificationService {
    private final JmsTemplate jms;
    private final String queue;

    public ActiveMQProductNotificationService(JmsTemplate jms, @Value("${catalog.queue}") String queue) {
        this.jms = jms;
        this.queue = queue;
    }

    @Override
    public boolean notifyProductLowStock(ProductDto product) {
        try {
            jms.convertAndSend(queue, product);
            return true;
        } catch (org.springframework.jms.JmsException ex) {
            log.warn("Aviso de stock pendiente para producto {}", product.getId());
            return false;
        }
    }
}
