package com.chat4all.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import com.chat4all.domain.Conversation;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends MongoRepository<Conversation, String> {

  // Buscar conversas de um usuário
  @Query("{ 'members': ?0 }")
  List<Conversation> findByMember(String userId);

  // Buscar conversa privada entre dois usuários
  @Query("{ 'type': 'PRIVATE', 'members': { '$all': ?0, '$size': 2 } }")
  Optional<Conversation> findPrivateConversation(List<String> members);

  Optional<Conversation> findByConversationId(String conversationId);
}
