package com.chat4all.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponse {
  private String accessToken;
  private String tokenType;
  private Integer expiresIn;
}
