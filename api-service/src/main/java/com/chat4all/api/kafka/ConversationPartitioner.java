// ConversationPartitioner.java (para preservar ordem por conversa)
package com.chat4all.api.kafka;

import org.apache.kafka.clients.producer.Partitioner;
import org.apache.kafka.common.Cluster;

import java.util.Map;

public class ConversationPartitioner implements Partitioner {

  @Override
  public int partition(String topic, Object key, byte[] keyBytes,
      Object value, byte[] valueBytes, Cluster cluster) {

    // Usar conversation_id como chave para garantir ordem
    int numPartitions = cluster.partitionCountForTopic(topic);

    if (key == null) {
      return 0;
    }

    // Hash do conversation_id para determinar partição
    return Math.abs(key.hashCode()) % numPartitions;
  }

  @Override
  public void close() {
  }

  @Override
  public void configure(Map<String, ?> configs) {
  }
}
