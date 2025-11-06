package com.chat4all.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chat4all.dto.request.SendMessageRequest;
import com.chat4all.service.MessageService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/v1/messages")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Messages", description = "Message operations")
public class MessageController {

  private final MessageService messageService;

  @PostMapping
  @Operation(summary = "Send a message")
  public ResponseEntity<Map<String, String>> sendMessage(
      @Valid @RequestBody SendMessageRequest request) {
    log.info("Received message request: conversationId={}, from={}",
        request.getConversationId(), request.getFrom());

    // API Service: apenas valida e publica no Kafka
    String messageId = this.messageService.sendMessage(request);

    Map<String, String> response = Map.of(
        "status", "accepted",
        "message_id", messageId);

    // Retorna 202 Accepted (processamento assíncrono)
    return ResponseEntity.accepted().body(response);
  }

  // @GetMapping("/{messageId}")
  // @Operation(summary = "Get message details")
  // public ResponseEntity<MessageResponse> getMessage(@PathVariable String
  // messageId) {
  // try {
  // Message message = this.messageService.getMessage(messageId);
  // return ResponseEntity.ok(MessageResponse.fromDomain(message));
  // } catch (RuntimeException ex) {
  // // Mensagem ainda não foi processada pelo Worker
  // return ResponseEntity.notFound().build();
  // }
  // }

}
