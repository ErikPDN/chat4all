package com.chat4all.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "message")
public class Message {
  @Id
  private String messageId;

  private String conversationId;

  private String from;

  private List<String> to;

  private List<String> channels;

  private MessagePayload payload;

  private Map<String, Object> metadata;

  private MessageStatus status;

  private Instant createdAt;

  private Instant updatedAt;

  private Map<String, DeliverStatus> deliveryStatus; // pelo destinatário

}
