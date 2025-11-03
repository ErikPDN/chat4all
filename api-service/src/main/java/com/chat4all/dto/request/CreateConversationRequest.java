package com.chat4all.dto.request;

import java.util.List;
import java.util.Map;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateConversationRequest {
  @NotNull
  private String type;

  @NotEmpty
  private List<String> members;

  private Map<String, Object> metadata;
}
