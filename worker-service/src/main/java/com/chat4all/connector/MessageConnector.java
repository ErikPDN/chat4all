package com.chat4all.connector;

import com.chat4all.domain.Message;

public interface MessageConnector {
  String getChannelName();

  void sendMessage(Message message) throws Exception;

  void sendFile(Message message, String fileId) throws Exception;

  boolean isAvailable();
}
