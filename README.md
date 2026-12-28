
# Microserviço de Pedidos com Spring Boot, RabbitMQ e MongoDB

Este projeto demonstra como criar um microserviço com **Spring Boot** que consome mensagens de uma fila do **RabbitMQ**, 
persiste os dados em um banco **MongoDB**, e disponibiliza as informações por meio de uma **API REST**.

## Arquitetura

![Arquitetura do sistema](arquitetura.png)

## 🔧 Tecnologias Utilizadas

- Java 21
- Spring Boot
  - Spring Web
  - Spring Data MongoDB
  - Spring AMQP (RabbitMQ)
- MongoDB (via Docker)
- RabbitMQ (via Docker)
- SLF4J (para logs)
- Docker / Docker Compose

---

## ✅ Como executar

1. Suba o MongoDB e RabbitMQ com Docker:
   ```bash
   cd orderms/local
   docker-compose up -d
   ```

2. Rode a aplicação Spring Boot:
   ```bash
   cd ..
   ./mvnw spring-boot:run
   ```

3. Envie uma mensagem de pedido para a fila RabbitMQ.

4. Acesse os endpoints da API para consultar os dados.


