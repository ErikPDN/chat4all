package com.chat4all;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class WorkerServiceApplication {

  public static void main(String[] args) {
    // Esta linha "sobe" o servidor web, o Spring e toda a aplicação
    SpringApplication.run(WorkerServiceApplication.class, args);
  }
}
