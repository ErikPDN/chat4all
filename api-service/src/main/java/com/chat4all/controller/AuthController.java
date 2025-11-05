package com.chat4all.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chat4all.dto.request.AuthRequest;
import com.chat4all.dto.response.AuthResponse;
import com.chat4all.security.JwtTokenProvider;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication endpoints")
public class AuthController {
  private final JwtTokenProvider jwtTokenProvider;

  @PostMapping("/token")
  @Operation(summary = "Get access token")
  public ResponseEntity<AuthResponse> authenticate(@Valid @RequestBody AuthRequest request) {
    // TODO: Implementar validação real de credentials
    // Por enquanto, aceita qualquer clientId/clientSecret

    String token = this.jwtTokenProvider.generateToken(request.getClientId());

    AuthResponse response = AuthResponse.builder()
        .accessToken(token)
        .tokenType("Bearer")
        .expiresIn(3600)
        .build();

    return ResponseEntity.ok(response);
  }
}
