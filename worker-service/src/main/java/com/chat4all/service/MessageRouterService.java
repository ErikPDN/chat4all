package com.chat4all.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.chat4all.connector.ConnectorRegistry;
import com.chat4all.connector.MessageConnector;
import com.chat4all.domain.Message;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageRouterService {
  private final ConnectorRegistry connectorRegistry;

  public void routeMessage(Message message) {
    log.info("Routing message {} to channels {}", message.getMessageId(), message.getChannels());

    List<String> channels = message.getChannels();

    if (channels != null && channels.contains("all")) {
      channels = this.connectorRegistry.getAllConnectorNames();
    }

    for (String channel : channels) {
      try {
        MessageConnector connector = connectorRegistry.getConnector(channel);

        if (connector != null) {
          connector.sendMessage(message);
          log.info("Message {} send via {}", message.getMessageId(), channel);
        } else {
          log.warn("No connector found for channel: {}", channel);
        }
      } catch (Exception ex) {
        log.error("Error sending message {} via {}", message.getMessageId(), channel, ex);
        throw new RuntimeException("Routing failed for channel " + channel, ex);
      }
    }
  }

}
