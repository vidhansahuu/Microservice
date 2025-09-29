/*
package com.PropertyService.Service;

import com.PropertyService.Dto.EmailRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;


@Service
public class EmailProducer {

    @Autowired
    private KafkaTemplate<String, EmailRequest> kafkaTemplate; // we have to give topic and data to kafka

    private static final String TOPIC = "send_email";

    public void sendEmail(EmailRequest request) {

        kafkaTemplate.send(TOPIC, request);
    }
}



// THIS LAYER WILL ACT AS PRODUCER LAYER FOR KAFKA BROKER AND HERE WE WILL DO THE ASYNCHRONOUS
// CALLING SO OTHER LAYERS WILL NOT WAIT FOR THIS LAYER TO DO THEIR TASKS..

// HELPS TO INCREASE PERFORMANCE OF APP

// 1  FIRST ADD DEPENDENCY OF KAFKA IN XML FILE

// 2 UPDATE PROPERTIES FILES FOR KAFKA AS PER REQUIREMENT

*/
