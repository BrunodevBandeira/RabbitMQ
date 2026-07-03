package com.ms.email.configs;


 import org.springframework.amqp.core.*;
 import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
 import org.springframework.beans.factory.annotation.Value;
 import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
 import tools.jackson.databind.ObjectMapper;
 import tools.jackson.databind.json.JsonMapper;

@Configuration
public class RabbitMQConfig {

    @Value("${broker.queue.email.name}")
    private String queue;


    @Bean
    public Queue queue() {
        return new Queue(queue, true);
    }



    @Value("${broker.queue.direct}")
    private String directQueue;

    @Value("${broker.exchange.direct}")
    private String directExchange;

    @Value("${broker.routingkey.direct}")
    private String directRoutingKey;


    @Bean
    public Queue directQueue() {
        return new Queue(directQueue, true);
    }

    @Bean
    public DirectExchange directExchange() {
        return new DirectExchange(directExchange);
    }

    @Bean
    public Binding directBinding(Queue directQueue, DirectExchange directExchange) {
        return BindingBuilder.bind(directQueue).to(directExchange).with(directRoutingKey);
    }



    @Value("${broker.queue.topic}")
    private String topicQueue;

    @Value("${broker.exchange.topic}")
    private String topicExchange;

    @Value("${broker.routingkey.topic}")
    private String topicRoutingKey;

    @Bean
    public Queue topicQueue() {
        return new Queue(topicQueue, true);
    }

    @Bean
    public TopicExchange topicExchange() {
        return new TopicExchange(topicExchange);
    }

    @Bean
    public Binding topicBinding(Queue topicQueue, TopicExchange topicExchange) {
        return BindingBuilder.bind(topicQueue).to(topicExchange).with(topicRoutingKey);
    }


    @Value("${broker.queue.fanout}")
    private String fanoutQueue;

    @Value("${broker.exchange.fanout}")
    private String fanoutExchange;

    @Bean
    public Queue fanoutQueue() {
        return new Queue(fanoutQueue, true);
    }

    @Bean
    public FanoutExchange fanoutExchange() {
        return new FanoutExchange(fanoutExchange);
    }

    // Fanout: o binding NÃO tem routing key. Basta ligar a fila à exchange.
    // (Se você ligar VÁRIAS filas aqui, todas recebem uma cópia da mensagem.)
    @Bean
    public Binding fanoutBinding(Queue fanoutQueue, FanoutExchange fanoutExchange) {
        return BindingBuilder.bind(fanoutQueue).to(fanoutExchange);
    }


    @Value("${broker.queue.headers}")
    private String headersQueue;

    @Value("${broker.exchange.headers}")
    private String headersExchange;

    @Bean
    public Queue headersQueue() {
        return new Queue(headersQueue, true);
    }

    @Bean
    public HeadersExchange headersExchange() {
        return new HeadersExchange(headersExchange);
    }

    // Headers: roteia pelos HEADERS da mensagem (não pela routing key).
    // .where("email-type").matches("cadastro") -> só entrega se o header "email-type" for "cadastro".
    // Esse par chave/valor precisa ser IDÊNTICO ao que o producer seta na mensagem.
    // (Para exigir vários headers, use .whereAll(map).match() = x-match:all, ou .whereAny(map).match() = x-match:any.)
    @Bean
    public Binding headersBinding(Queue headersQueue, HeadersExchange headersExchange) {
        return BindingBuilder.bind(headersQueue).to(headersExchange)
                .where("email-type").matches("cadastro");
    }



    @Bean
    public JacksonJsonMessageConverter messageConverter() {

      //  ObjectMapper objectMapper = new ObjectMapper();
        JsonMapper jsonMapper = new JsonMapper();
        return new JacksonJsonMessageConverter(jsonMapper);

    }

}
