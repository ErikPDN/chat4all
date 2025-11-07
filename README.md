Chat4All - Plataforma de Comunicação Ubíqua

O Chat4All é uma plataforma de API de comunicação assíncrona, de alta performance, construída numa arquitetura de microsserviços orientada a eventos. O seu objetivo é servir como um hub central para receber, persistir e rotear mensagens de forma fiável para múltiplos canais (ex: WhatsApp, Instagram, clientes internos).

Este projeto utiliza Java 21, Spring Boot 3, Apache Kafka como message broker, e MongoDB como base de dados principal.

🏛️ Arquitetura

O sistema é dividido em dois microsserviços principais e uma biblioteca comum, orquestrados por Kafka e Docker.

api-service (Produtor): Um microsserviço Spring Boot stateless que expõe a API REST pública. É responsável por:

Autenticação de clientes (via JWT).

Validação de requisições (ex: criar conversas, enviar mensagens).

Publicação imediata de eventos (ex: MessageEvent) no Kafka.

Retornar 202 Accepted para o cliente, garantindo baixa latência.

Servir dados de leitura (ex: histórico de conversas) diretamente do MongoDB.

worker-service (Consumidor): O "cérebro" assíncrono do sistema. É um consumidor Kafka que:

Ouve os tópicos do Kafka (ex: chat-messages-topic).

Processa os eventos recebidos.

Aplica lógica de negócio, como idempotência (para evitar duplicados).

Persiste as mensagens no MongoDB.

Utiliza um Router e ConnectorRegistry para rotear a mensagem para os canais corretos (ex: InternalConnector).

common (Biblioteca): Um módulo .jar partilhado que contém o código comum a ambos os serviços, incluindo:

Entidades de Domínio (ex: Message, Conversation).

DTOs e Eventos (ex: MessageEvent).

Interfaces de Repositório (ex: MessageRepository).

Kafka: O backbone do sistema. Garante a entrega de mensagens entre a API e o(s) worker(s), permitindo picos de tráfego e resiliência.

MongoDB: A "fonte da verdade" para todas as mensagens e conversas.

🚀 Stack Tecnológica

Backend: Java 21, Spring Boot 3.2.5

Mensageria: Spring for Apache Kafka

Base de Dados: Spring Data MongoDB

Segurança: Spring Security 6 (com JWT)

Build: Apache Maven (projeto multi-módulo)

API Docs: SpringDoc (Swagger UI)

Infraestrutura: Docker & Docker Compose

Utilitários: Lombok

📂 Estrutura dos Módulos

chat4all-parent/
├── pom.xml               # O POM pai, gere as dependências
├── docker
    ├── docker-compose.yml # Ficheiro de infraestrutura (Mongo, Kafka, ZK)
├── README.md             # Este ficheiro
│
├── common/               # Biblioteca partilhada (DTOs, Eventos, Repositórios)
│   ├── pom.xml
│   └── src/
│
├── api-service/          # Microsserviço de API (REST, JWT, Produtor Kafka)
│   ├── pom.xml
│   └── src/
│
└── worker-service/       # Microsserviço Consumidor (Listener Kafka, Lógica de Roteamento)
    ├── pom.xml
    └── src/


🛠️ Pré-requisitos

JDK 21 (ou superior)

Apache Maven 3.9+

Docker e Docker Compose

⚡ Como Executar o Projeto (Desenvolvimento)

Siga estes passos para subir toda a plataforma localmente.

1. Construir o Projeto

Primeiro, compile todos os módulos e instale o common.jar no seu repositório local.

# A partir da pasta raiz (chat4all-parent)
mvn clean install


2. Subir a Infraestrutura

Isto irá iniciar os containers do MongoDB, Zookeeper e Kafka.

# A partir da pasta raiz
docker-compose up -d


Verifique se os 3 containers estão no ar com docker ps.

3. Iniciar o Worker Service

Abra um terminal e inicie o worker-service. Ele precisa estar "ouvindo" antes das mensagens chegarem.

# Num terminal
cd worker-service
mvn spring-boot:run


(Deixe este terminal aberto. Você verá os logs de consumo aqui.)

4. Iniciar o API Service

Abra um segundo terminal e inicie o api-service.

# Num segundo terminal
cd api-service
mvn spring-boot:run


(A API estará disponível em http://localhost:8080)

🧪 Testar o Fluxo (End-to-End)

Use curl ou Postman para simular o fluxo de um cliente.

1. Obter um Token de Acesso

curl -X POST http://localhost:8080/auth/token \
-H "Content-Type: application/json" \
-d '{
    "clientId": "meu-app-de-teste",
    "clientSecret": "minha-senha-segura"
}'


Resposta:

{
    "accessToken": "eyJhbGciOiJ...",
    "tokenType": "Bearer",
    "expiresIn": 3600
}


2. Criar uma Conversa

Copie o accessToken e execute o comando abaixo (num terminal Linux/Mac, pode exportar a variável TOKEN):

# export TOKEN="eyJhbGciOiJ..."
# export CONVO_ID="cole-o-id-da-conversa-aqui"

curl -X POST http://localhost:8080/v1/conversations \
-H "Authorization: Bearer $TOKEN" \
-H "Content-Type: application/json" \
-d '{
    "type": "private",
    "members": ["erik", "gemini-test"],
    "metadata": { "client": "postman-test" }
}'


3. Enviar uma Mensagem

Use o conversationId retornado acima.

curl -X POST http://localhost:8080/v1/messages \
-H "Authorization: Bearer $TOKEN" \
-H "Content-Type: application/json" \
-d '{
    "messageId": "msg-e2e-001",
    "conversationId": "'$CONVO_ID'",
    "from": "erik",
    "to": ["gemini-test"],
    "channels": ["internal"],
    "payload": {
        "type": "text",
        "text": "Olá! Teste de ponta-a-ponta!"
    }
}'


4. Verificar o Resultado

Terminal (curl): Você receberá uma resposta imediata 202 Accepted.

Terminal (worker-service): Observe os logs! Você verá a mensagem ser recebida do Kafka, persistida no MongoDB e roteada para o InternalConnector.

INFO ... MessageEventListener : Received event ...
INFO ... MessagePersistenceService : Processando persistência da mensagem: msg-e2e-001
INFO ... MessagePersistenceService : Mensagem msg-e2e-001 persistida no MongoDB.
INFO ... MessageRouterService : Routing message msg-e2e-001 to channels [internal]
INFO ... InternalConnector : Sending message msg-e2e-001 internally to [gemini-test]
INFO ... MessageEventListener : Event ... processed successfully
