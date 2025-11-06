package com.chat4all.domain;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "conversations")
public class Conversation {
  @Id
  private String conversationId;

  private ConversationType type;

  private List<String> members;

  private Map<String, Object> metadata;

  private Instant createdAt;

  private Instant updatedAt;

  private String lastMessageId;

  private Instant lastMessageAt;
}
