package com.chat4all.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PayloadDto {
  private String type;
  private String text;
  private String fileId;
}
