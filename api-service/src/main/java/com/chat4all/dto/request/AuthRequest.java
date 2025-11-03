package com.chat4all.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuthRequest {
  @NotBlank
  private String clientId;

  @NotBlank
  private String clientSecret;
}
