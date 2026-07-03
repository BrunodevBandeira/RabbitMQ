package com.ms.user.producers;

import com.ms.user.dtos.EmailDto;
import com.ms.user.model.UserModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class UserProducer {

    final RabbitTemplate rabbitTemplate;

    public UserProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Value(value = "${broker.queue.email.name}")
    private String routingKey;

    @Value(value = "${broker.exchange.direct}")
    private String directExchange;

    @Value(value = "${broker.routingkey.direct}")
    private String routingKeyDirect;

    @Value("${broker.exchange.topic}")
    private String topicExhange;

    @Value("${broker.routingkey.topic}")
    private String routingKeyTopic;

    @Value("${broker.exchange.fanout}")
    private String fanoutExchange;

    @Value("${broker.exchange.headers}")
    private String headersExchange;

    public void publishMessageEmail(UserModel userModel) {
        var emailDto = new com.ms.user.dtos.EmailDto();
        emailDto.setUserId(userModel.getUserId());
        emailDto.setEmailTo(userModel.getEmail());
        emailDto.setSubject("Cadastro realizado com sucesso!");
        emailDto.setText(userModel.getName() + ", seja bem vindo(a)! \nAgradecemos o seu cadastro, aproveite agora todos os recursos da nossa plataforma!");

        rabbitTemplate.convertAndSend("", routingKey, emailDto);
    }


    public void publishMsgEmailDirect(UserModel userModel) {
        EmailDto emailDto = new EmailDto();
        emailDto.setUserId(userModel.getUserId());
        emailDto.setEmailTo(userModel.getEmail());
        emailDto.setSubject("Cadastro via ==> DIRECT <== Realizado com sucesso");
        emailDto.setText(userModel.getName() + ", seja bem vindo(a)!\nEste e-mail foi enviado via DIRECT exchange.");

        rabbitTemplate.convertAndSend(directExchange, routingKeyDirect, emailDto);
    }

    public void publishMsgEmailTopic(UserModel userModel) {
        EmailDto emailDto = new EmailDto();
        emailDto.setUserId(userModel.getUserId());
        emailDto.setEmailTo(userModel.getEmail());
        emailDto.setSubject("Cadastro via ==> TOPIC <== Realizado com sucesso");
        emailDto.setText(userModel.getName() + ", seja bem vindo(a)!\nEste e-mail foi enviado via TOPIC exchange.");

        rabbitTemplate.convertAndSend(topicExhange, routingKeyTopic, emailDto);
    }

    public void publishMsgEmailFanout(UserModel userModel) {
        EmailDto emailDto = new EmailDto();
        emailDto.setUserId(userModel.getUserId());
        emailDto.setEmailTo(userModel.getEmail());
        emailDto.setSubject("Cadastro via ==> FANOUT <== Realizado com sucesso");
        emailDto.setText(userModel.getName() + ", seja bem vindo(a)!\nEste e-mail foi enviado via FANOUT exchange.");

        // Fanout IGNORA a routing key -> manda p/ TODAS as filas ligadas. Por isso a routing key vai vazia.
        rabbitTemplate.convertAndSend(fanoutExchange, "", emailDto);
    }

    public void publishMsgEmailHeaders(UserModel userModel) {
        EmailDto emailDto = new EmailDto();
        emailDto.setUserId(userModel.getUserId());
        emailDto.setEmailTo(userModel.getEmail());
        emailDto.setSubject("Cadastro via ==> HEADERS <== Realizado com sucesso");
        emailDto.setText(userModel.getName() + ", seja bem vindo(a)!\nEste e-mail foi enviado via HEADERS exchange.");

        // Headers IGNORA a routing key -> roteia pelos HEADERS da mensagem.
        // O header abaixo precisa CASAR com o que o binding espera no consumer.
        rabbitTemplate.convertAndSend(headersExchange, "", emailDto, message -> {
            message.getMessageProperties().setHeader("email-type", "cadastro");
            return message;
        });
    }
}

/*
convertAndSend => O primeiro argumento "" é o nome da exchange — string vazia significa a "default exchange"
(uma exchange direta que o RabbitMQ cria automaticamente). A default exchange tem uma regra especial:
ela entrega a mensagem para a fila cujo nome é exatamente igual à routing key.
* */
