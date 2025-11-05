package com.chat4all.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import com.chat4all.domain.Message;

@Repository
public interface MessageRepository extends MongoRepository<Message, String> {
  // Buscar mensagens por conversa com paginação
  Page<Message> findByConversationIdOrderByCreatedAtDesc(
      String conversationId,
      Pageable pageable);

  // Buscar mensagens desde um timestamp
  List<Message> findByConversationIdAndCreatedAtAfterOrderByCreatedAtAsc(
      String conversationId,
      Instant since);

  // Verificar se mensagem já existe (idempotência)
  boolean existsByMessageId(String messageId);

  @Query("{ 'to': ?0, 'status': 'PENDING' }")
  List<Message> findPendingMessagesByRecipient(String recipientId);

  Optional<Message> findByMessageId(String messageId);
}
