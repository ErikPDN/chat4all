package com.chat4all.connector;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class ConnectorRegistry {
  private final Map<String, MessageConnector> connectors = new HashMap<>();

  public ConnectorRegistry(List<MessageConnector> connectorList) {
    for (MessageConnector connector : connectorList) {
      connectors.put(connector.getChannelName(), connector);
      log.info("Registered connector: {}", connector.getChannelName());
    }
  }

  public MessageConnector getConnector(String channelName) {
    return connectors.get(channelName.toLowerCase());
  }

  public List<String> getAllConnectorNames() {
    return List.copyOf(connectors.keySet());
  }
}
