package com.notificationService.Consumer;

import com.notificationService.dto.EmailRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;


@Service
public class EmailConsumer {   // THIS WILL CONSUME THE MESSAGE FROM KAFKA BROKER THEN WILL SENS SMS TO USER

    @Autowired
    private JavaMailSender mailSender;
   // @KafkaListener this will help to listen to broker..
    @KafkaListener(topics = "send_email", groupId = "notification-group") // GROUP IN PROP FILES OF PRODUCER APP
    public void consume(EmailRequest request) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(request.getTo());
        message.setSubject(request.getSubject());
        message.setText(request.getBody());

        mailSender.send(message);
    }
}
