package com.chat4all.controller;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.chat4all.domain.Conversation;
import com.chat4all.domain.Message;
import com.chat4all.dto.request.CreateConversationRequest;
import com.chat4all.dto.response.ConversationResponse;
import com.chat4all.dto.response.MessageResponse;
import com.chat4all.service.ConversationService;
import com.chat4all.service.MessageService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/conversations")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Conversations", description = "Conversation management")
public class ConversationController {
  private final ConversationService conversationService;
  private final MessageService messageService;

  @PostMapping
  @Operation(summary = "Create a new conversation")
  public ResponseEntity<ConversationResponse> createConversation(
      @Valid @RequestBody CreateConversationRequest request) {
    Conversation conversation = this.conversationService.createConversation(request);

    ConversationResponse response = ConversationResponse.builder()
        .conversationId(conversation.getConversationId())
        .type(conversation.getType().name().toLowerCase())
        .members(conversation.getMembers())
        .createdAt(conversation.getCreatedAt())
        .build();

    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping("/{conversationId}/messages")
  @Operation(summary = "Get conversation messages")
  public ResponseEntity<List<MessageResponse>> getMessages(
      @PathVariable String conversationId,
      @RequestParam(required = false) Long since) {

    Instant sinceInstant = since != null ? Instant.ofEpochMilli(since) : null;
    List<Message> messages = this.messageService.getConversationMessages(conversationId, sinceInstant);

    List<MessageResponse> response = messages.stream()
        .map(MessageResponse::fromDomain)
        .collect(Collectors.toList());

    return ResponseEntity.ok(response);
  }
}
