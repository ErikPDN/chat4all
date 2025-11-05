// InternalConnector.java (Exemplo de connector local)
package com.chat4all.connector.impl;

import org.springframework.stereotype.Component;

import com.chat4all.connector.MessageConnector;
import com.chat4all.domain.Message;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class InternalConnector implements MessageConnector {
  @Override
  public String getChannelName() {
    return "internal";
  }

  @Override
  public void sendMessage(Message message) {
    log.info("Sending message {} internally to {}",
        message.getMessageId(), message.getTo());

    // TODO: Implementar entrega local via WebSocket ou similar
    // Por enquanto, apenas simula entrega

    try {
      Thread.sleep(100); // Simula latência
      log.info("Message {} delivered internally", message.getMessageId());
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  @Override
  public void sendFile(Message message, String fileId) {
    log.info("Sending file {} internally", fileId);
    // TODO: Implementar entrega de arquivo
  }

  @Override
  public boolean isAvailable() {
    return true;
  }
}
