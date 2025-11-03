package com.chat4all.dto.response;

import java.time.Instant;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DeliveryStatusDto {
  private String recipientId;
  private String channel;
  private String status;
  private Instant timestamp;
}
