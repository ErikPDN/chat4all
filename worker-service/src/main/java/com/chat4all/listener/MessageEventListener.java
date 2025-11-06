package com.chat4all.listener;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import com.chat4all.constants.KafkaTopics;
import com.chat4all.events.MessageEvent;
import com.chat4all.service.MessagePersistenceService;
import com.chat4all.service.MessageRouterService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessageEventListener {

  private final MessagePersistenceService persistenceService;
  private final MessageRouterService messageRouterService;

  @KafkaListener(topics = KafkaTopics.MESSAGE_EVENTS, groupId = "${spring.kafka.consumer.group-id}", containerFactory = "kafkaListenerContainerFactory")
  public void handleMessageEvent(
      @Payload MessageEvent event,
      @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
      @Header(KafkaHeaders.OFFSET) long offset,
      Acknowledgment acknowledgment) {

    log.info("Received event {} from partition {} offset {}", event.getEventId(), partition, offset);

    try {
      switch (event.getEventType()) {
        case MESSAGE_CREATED:
          // 1. PERSISTIR NO BANCO (responsabilidade do Worker)
          boolean isNew = this.persistenceService.persistMessage(event.getMessage());

          // 2. ROTEAR para os canais apenas se for nova (evita duplicatas)
          if (isNew) {
            this.messageRouterService.routeMessage(event.getMessage());
          }
          break;
        case MESSAGE_DELIVERED:
          this.persistenceService.updateDeliveryStatus(event);
          break;
        case MESSAGE_READ:
          this.persistenceService.updateDeliveryStatus(event);
          break;

        default:
          log.warn("Unknown event type: {}", event.getEventType());
      }

      // Commitar offset apenas após processamento bem-sucedido
      acknowledgment.acknowledge();
      log.info("Event {} processed successfully", event.getEventId());
    } catch (Exception ex) {
      log.error("Error processing event {}", event.getEventId(), ex);
      // TODO: Implementar retry logic ou enviar para DLQ
      // Por enquanto, apenas logamos o erro
    }
  }
}
