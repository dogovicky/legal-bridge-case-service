package ke.co.legalbridge.caseservice.configuration;

import ke.co.legalbridge.caseservice.components.RabbitMQProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.stream.Collectors;

@Configuration
@RequiredArgsConstructor
public class RabbitMQConfig {

    private final RabbitMQProperties properties;

    @Value("${spring.rabbitmq.host}")
    private String host;

    @Value("${spring.rabbitmq.port}")
    private int port;

    @Value("${spring.rabbitmq.username}")
    private String username;

    @Value("${spring.rabbitmq.password}")
    private String password;

    @Bean
    public JacksonJsonMessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public ConnectionFactory connectionFactory() {
        CachingConnectionFactory connectionFactory = new CachingConnectionFactory();
        connectionFactory.setHost(host);
        connectionFactory.setPort(port);
        connectionFactory.setUsername(username);
        connectionFactory.setPassword(password);
        connectionFactory.setVirtualHost("frrgpobq");
        connectionFactory.setConnectionTimeout(30000); // 30 seconds

        connectionFactory.setPublisherConfirmType(CachingConnectionFactory.ConfirmType.CORRELATED);
        connectionFactory.setPublisherReturns(true);

        return connectionFactory;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }

    @Bean
    public Map<String, Exchange> exchanges() {
        return properties.getExchanges().entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> new DirectExchange(entry.getValue())));
    }

    @Bean
    public Map<String, Queue> queues() {
        return properties.getQueueBindings().entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> new Queue(entry.getValue())));
    }

    @Bean
    public Declarables bindings() {
        return new Declarables(properties.getRoutingKeys().entrySet()
                .stream().map(entry -> {
                    String routingKeyName = entry.getKey();
                    String routingKeyValue = entry.getValue();

                    // explicit lookup — no fragile string splitting
                    String queueName = properties.getQueueBindings().get(routingKeyName);

                    String exchangeName = properties.getExchanges().entrySet()
                            .stream()
                            .filter(e -> routingKeyName.startsWith(e.getKey()))
                            .map(Map.Entry::getValue)
                            .findFirst()
                            .orElseThrow(() -> new IllegalStateException(
                                    "No matching exchange for routing key: " + routingKeyName));

                    return BindingBuilder.bind(new Queue(queueName, true))
                            .to(new DirectExchange(exchangeName))
                            .with(routingKeyValue);
                }).toList());
    }

}
