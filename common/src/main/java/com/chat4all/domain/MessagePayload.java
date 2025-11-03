package com.chat4all.domain;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessagePayload {
  private String type; // text, file, image, etc.
  private String text;
  private String fileId;
  private Map<String, Object> extra;
}
