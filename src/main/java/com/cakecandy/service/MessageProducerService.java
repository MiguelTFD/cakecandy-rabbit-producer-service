package com.cakecandy.service;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.cakecandy.entity.audit.EventLog;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@Service
public class MessageProducerService {

  @Value("${app.queue.name}")
  private String queueName;

  @Autowired
  private RabbitTemplate rabbitTemplate;
  private static int logCounter = 1;

  public void sendMessage(EventLog eventLog) {
    try {
      eventLog.setEventLogId(logCounter++);
      ObjectMapper mapper = new ObjectMapper();
      mapper.registerModule(new JavaTimeModule());

      String message = mapper.writeValueAsString(eventLog);

      rabbitTemplate.convertAndSend("", queueName, message);
      System.out.println("The message has been sent: " + message);
    } catch (Exception e) {
      e.printStackTrace();
      System.err.println("Problem on sending the message. " + e.getMessage());
    }
  }
}
