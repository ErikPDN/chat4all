package com.chat4all.events;

import java.time.Instant;
import java.util.Map;

import com.chat4all.domain.Message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// MessageEvent.java (para Kafka)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageEvent {
  private String eventId;

  private EventType eventType;

  private Message message;

  private Instant timestamp;

  private Map<String, Object> metadata;

}
