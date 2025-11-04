package com.chat4all.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.chat4all.constants.KafkaTopics;
import com.chat4all.domain.Message;
import com.chat4all.domain.MessagePayload;
import com.chat4all.dto.request.MessagePayloadDto;
import com.chat4all.dto.request.SendMessageRequest;
import com.chat4all.events.EventType;
import com.chat4all.events.MessageEvent;
import com.chat4all.repository.MessageRepository;
import com.chat4all.domain.MessageStatus;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageService {

  private final MessageRepository messageRepository; // Apenas para leitura
  private final KafkaTemplate<String, MessageEvent> kafkaTemplate;

  /**
   * Responsabilidade da API Service (Fluxo de Escrita):
   * 1. Converter o Request (DTO) para a entidade de Domínio (Message)
   * 2. "Envelopar" a Message em um MessageEvent
   * 3. Publicar o evento no Kafka (fire-and-forget)
   * 4. Retornar (O Controller deve retornar 202 Accepted)
   *
   * A API NUNCA escreve no banco de dados no fluxo de envio de mensagens.
   */
  public String sendMessage(SendMessageRequest request) {
    // Gerar messageId se não fornecido
    String messageId = request.getMessageId() != null
        ? request.getMessageId()
        : UUID.randomUUID().toString();

    // Criar entidade Message em memoria (NÃO persiste ainda)
    // O status SENT significa "Enviado para o sistema/Kafka
    Message message = Message.builder()
        .messageId(messageId)
        .conversationId(request.getConversationId())
        .from(request.getFrom())
        .to(request.getTo())
        .channels(request.getChannels())
        .payload(convertPayload(request.getPayload()))
        .metadata(request.getMetadata())
        .status(MessageStatus.SENT)
        .createdAt(Instant.now())
        .updatedAt(Instant.now())
        .build();

    // "Envelopar" a mensagem no evento
    MessageEvent event = MessageEvent.builder()
        .eventId(UUID.randomUUID().toString())
        .eventType(EventType.MESSAGE_CREATED)
        .message(message)
        .timestamp(Instant.now())
        .build();

    // APENAS publicar evento no Kafka (responsabilidade do API Service)
    publishMessageEvent(event);

    return messageId;
  }

  private void publishMessageEvent(MessageEvent event) {
    try {
      kafkaTemplate.send(
          KafkaTopics.MESSAGE_EVENTS,
          event.getMessage().getConversationId(),
          event).whenComplete((result, ex) -> {
            if (ex == null) {
              log.info("Message event {} published to Kafka partition {}",
                  event.getEventId(),
                  result.getRecordMetadata().partition());
            } else {
              log.error("Failed to publish message event {}", event.getEventId(), ex);
              // TODO: Implementar DLQ (Dead Letter Queue)
            }
          });
    } catch (Exception e) {
      log.error("Kafka send exception for event {}", event.getEventId(), e);
      // TODO: Implementar DLQ
    }
  }

  private MessagePayload convertPayload(MessagePayloadDto dto) {
    return MessagePayload.builder()
        .type(dto.getType())
        .text(dto.getText())
        .fileId(dto.getFileId())
        .extra(dto.getExtra())
        .build();
  }

  /**
   * Responsabilidade da API Service (Fluxo de Leitura):
   * Ler diretamente do banco de dados para responder requisições HTTP GET.
   */
  public List<Message> getConversationMessages(String conversationId, Instant since) {
    if (since != null) {
      return messageRepository
          .findByConversationIdAndCreatedAtAfterOrderByCreatedAtAsc(
              conversationId, since);
    }

    return messageRepository
        .findByConversationIdOrderByCreatedAtDesc(
            conversationId,
            PageRequest.of(0, 50))
        .getContent();
  }
}
