package pl.edu.pk.demo.messaging;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class ProductMessagePublisher {

    private final RabbitTemplate rabbitTemplate;

    public ProductMessagePublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Async
    public void send(String action, Long productId, String productName) {
        ProductMessage message = new ProductMessage(action, productId, productName);
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY, message);
    }
}
