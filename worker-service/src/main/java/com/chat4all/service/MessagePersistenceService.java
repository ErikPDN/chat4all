package com.chat4all.service;

import java.time.Instant;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.chat4all.domain.Message;
import com.chat4all.domain.MessageStatus;
import com.chat4all.events.EventType;
import com.chat4all.events.MessageEvent;
import com.chat4all.repository.MessageRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessagePersistenceService {
  // Worker é o DONO da escrita de mensagens
  private final MessageRepository messageRepository;

  /**
   * Persiste uma nova mensagem no banco de dados.
   * A lógica de idempotência é crítica aqui.
   * 
   * @return true se a mensagem foi persistida (nova), false se já existia
   *         (duplicada)
   */
  public boolean persistMessage(Message message) {
    log.info("Processando persistência da mensagem: {}", message.getMessageId());

    try {
      // 1. Verificar idempotência (essencial em sistemas de eventos)
      if (this.messageRepository.existsByMessageId(message.getMessageId())) {
        log.warn("Mensagem {} já processada (idempotência).", message.getMessageId());
        // Confirma o processamento sem fazer nada
        return false;
      }

      // 2. Persistir a mensagem no MongoDB
      this.messageRepository.save(message);
      log.info("Mensagem {} persistida no MongoDB.", message.getMessageId());
      return true;
    } catch (Exception e) {
      log.error("Erro ao persistir mensagem {}: {}", message.getMessageId(), e.getMessage());
      // Lança a exceção para que o Kafka (no listener) tente reentregar
      throw new RuntimeException("Falha ao salvar no DB, irá retentar.", e);
    }
  }

  public void updateDeliveryStatus(MessageEvent event) {
    String messageId = event.getMessage().getMessageId();
    EventType eventType = event.getEventType();
    log.info("Atualizando status da mensagem {} baseado no evento {}", messageId, eventType);

    // Determinar o novo status
    MessageStatus newStatus;
    if (eventType == EventType.MESSAGE_DELIVERED) {
      newStatus = MessageStatus.DELIVERED;
    } else if (eventType == EventType.MESSAGE_READ) {
      newStatus = MessageStatus.READ;
    } else {
      log.warn("updateDeliveryStatus chamado com evento não suportado: {}", eventType);
      return;
    }

    try {
      // Encontrar e atualizar a mensagem
      Optional<Message> optionalMessage = this.messageRepository.findByMessageId(messageId);
      if (optionalMessage.isEmpty()) {
        // Se a mensagem não existe, não podemos fazer nada.
        // Não lançamos erro para não causar retries infinitos.
        log.error("Não foi possível atualizar status. Mensagem {} não encontrada.", messageId);
        return;
      }

      Message message = optionalMessage.get();
      message.setStatus(newStatus);
      message.setUpdatedAt(Instant.now());

      // 3. Salvar a atualização
      this.messageRepository.save(message);
      log.info("Mensagem {} atualizada para o status {}", messageId, newStatus);
    } catch (Exception e) {
      log.error("Erro ao atualizar status da mensagem {}: {}", messageId, e.getMessage());
      // Lança a exceção para que o Kafka (no listener) tente reentregar
      throw new RuntimeException("Falha ao atualizar status no DB, irá retentar.", e);
    }
  }
}
