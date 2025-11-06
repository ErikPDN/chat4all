package com.chat4all.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chat4all.domain.Conversation;
import com.chat4all.domain.ConversationType;
import com.chat4all.dto.request.CreateConversationRequest;
import com.chat4all.repository.ConversationRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConversationService {
  private final ConversationRepository conversationRepository;

  @Transactional
  public Conversation createConversation(CreateConversationRequest request) {

    // Se for conversa for privada, verificar se já existe
    if ("private".equalsIgnoreCase(request.getType()) && request.getMembers().size() == 2) {
      var existing = this.conversationRepository
          .findPrivateConversation(request.getMembers());

      if (existing.isPresent()) {
        log.info("Private conversation already exists");
        return existing.get();
      }
    }

    Conversation conversation = Conversation.builder()
        .conversationId(UUID.randomUUID().toString())
        .type(ConversationType.valueOf(request.getType().toUpperCase()))
        .members(request.getMembers())
        .metadata(request.getMetadata())
        .createdAt(Instant.now())
        .updatedAt(Instant.now())
        .build();

    return this.conversationRepository.save(conversation);
  }

  public List<Conversation> getUserConversations(String userId) {
    return this.conversationRepository.findByMember(userId);
  }

  public Conversation getConversation(String conversationId) {
    return this.conversationRepository.findByConversationId(conversationId)
        .orElseThrow(() -> new RuntimeException("Conversation not found!"));
  }
}
