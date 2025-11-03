package com.chat4all.dto.request;

import java.util.Map;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MessagePayloadDto {
  @NotBlank
  private String type;

  private String text;

  private String fileId;

  private Map<String, Object> extra;
}
