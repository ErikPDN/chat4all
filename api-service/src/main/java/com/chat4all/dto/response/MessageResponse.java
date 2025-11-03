package com.chat4all.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import com.chat4all.domain.Message;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MessageResponse {
  private String messageId;
  private String conversationId;
  private String from;
  private List<String> to;
  private List<String> channels;
  private PayloadDto payload;
  private String status;
  private Instant createdAt;
  private Map<String, DeliveryStatusDto> deliveryStatuses;

  public static MessageResponse fromDomain(Message message) {
    return MessageResponse.builder()
        .messageId(message.getMessageId())
        .conversationId(message.getConversationId())
        .from(message.getFrom())
        .to(message.getTo())
        .channels(message.getChannels())
        .status(message.getStatus().name())
        .createdAt(message.getCreatedAt())
        .build();
  }
}
