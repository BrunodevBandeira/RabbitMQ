package com.ms.email.consumer;

import com.ms.email.dtos.EmailRecordDto;
import com.ms.email.model.EmailModel;
import com.ms.email.service.EmailService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.BeanUtils;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import static org.springframework.amqp.rabbit.config.ListenerContainerFactoryBean.Type.direct;

@Component
public class EmailConsumer {

    final EmailService emailService;

    public EmailConsumer(EmailService emailService) {
        this.emailService = emailService;
    }

    @RabbitListener(queues = "${broker.queue.email.name}" )
    public void listenEmailQueue(@Payload EmailRecordDto emailRecordDto) {
        var emailModel = new EmailModel();
        BeanUtils.copyProperties(emailRecordDto, emailModel);
        emailService.sendEmail(emailModel);
    }

    @RabbitListener(queues = "${broker.queue.direct}" )
    public void listenDirectQueue(@Payload EmailRecordDto emailRecordDto) {
        EmailModel emailModel = new EmailModel();
        BeanUtils.copyProperties(emailRecordDto, emailModel);
        emailService.sendEmail(emailModel);
    }

    @RabbitListener(queues = "${broker.queue.topic}")
    public void listenTopicQueue(@Payload EmailRecordDto emailRecordDto) {
        EmailModel emailModel = new EmailModel();
        BeanUtils.copyProperties(emailRecordDto, emailModel);
        emailService.sendEmail(emailModel);
    }

    @RabbitListener(queues = "${broker.queue.fanout}")
    public void listenfanoutQueue(@Payload EmailRecordDto emailRecordDto) {
        EmailModel emailModel = new EmailModel();
        BeanUtils.copyProperties(emailRecordDto, emailModel);
        emailService.sendEmail(emailModel);
    }


    @RabbitListener(queues = "${broker.queue.headers}")
    public void listenHeadersQueue(@Payload EmailRecordDto emailRecordDto) {
        EmailModel emailModel = new EmailModel();
        BeanUtils.copyProperties(emailRecordDto, emailModel);
        emailService.sendEmail(emailModel);
    }
}
