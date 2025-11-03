package com.chat4all.domain;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliverStatus {
  private String recipientId;
  private String channel;
  private MessageStatus status;
  private Instant timestamp;
  private String errorMessage;
}
