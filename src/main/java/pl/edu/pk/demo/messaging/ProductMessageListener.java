package pl.edu.pk.demo.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ProductMessageListener {

    private static final Logger log = LoggerFactory.getLogger(ProductMessageListener.class);

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void handleMessage(ProductMessage message) {
        log.info("[RABBIT] action={}, productId={}, productName='{}'",
                message.getAction(), message.getProductId(), message.getProductName());
    }
}
