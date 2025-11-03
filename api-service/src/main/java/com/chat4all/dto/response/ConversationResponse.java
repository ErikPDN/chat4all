package com.chat4all.dto.response;

import java.time.Instant;
import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ConversationResponse {
  private String conversationId;
  private String type;
  private List<String> members;
  private Instant createdAt;
  private String lastMessageId;
  private Instant lastMessageAt;
}
