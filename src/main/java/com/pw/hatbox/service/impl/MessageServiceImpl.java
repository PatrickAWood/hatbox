package com.pw.hatbox.service.impl;

import com.pw.hatbox.domain.entity.User;
import com.pw.hatbox.service.MessageService;
import org.springframework.stereotype.Service;

@Service
public class MessageServiceImpl implements MessageService {

    @Override
    public void sendMessage(User user) {
        System.out.println("Sending message");
//        kafkaTemplate.send(
//                "pw-topic-1",
//                String.format("Created user %s %s with ID %s", user.getFirstName(), user.getSurname(), user.getId())
//        ).whenComplete((result, err) -> {
//            if (err == null) {
//                log.info("Sent message {} with offset {}", result.getProducerRecord(), result.getRecordMetadata().offset());
//            } else {
//                log.error("Error sending message", err);
//            }
//        });
    }
}
