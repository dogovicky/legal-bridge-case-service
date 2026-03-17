package ke.co.legalbridge.caseservice.components;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@ConfigurationProperties(prefix = "spring.rabbitmq")
@Getter
@Setter
public class RabbitMQProperties {

    private Map<String, String> exchanges;
    private Map<String, String> queueBindings;
    private Map<String, String> routingKeys;

}
