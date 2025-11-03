package com.chat4all.dto.request;

import java.util.List;
import java.util.Map;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SendMessageRequest {
  private String messageId; // gerado se não fornecido

  @NotBlank
  private String conversationId;

  @NotBlank
  private String from;

  @NotEmpty
  private List<String> to;

  private List<String> channels; // ["whatsapp", "instagram"]

  @NotNull
  private MessagePayloadDto payload;

  private Map<String, Object> metadata;
}
