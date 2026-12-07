# Application Bancaire - Gestion des Bénéficiaires et des Virements

Preuve de concept (POC) basée sur une architecture microservices mettant en œuvre les patterns **CQRS** et **Event Sourcing** avec **Spring Boot**, **Spring Cloud**, **Axon Framework**, **Spring AI (MCP)** et **React**.

## Architecture des modules

- `discovery-service` : Serveur Eureka pour l'enregistrement et la découverte des services (port `8761`)
- `config-service` : Serveur de configuration centralisée Spring Cloud Config (port `8888`)
- `gateway-service` : Passerelle API réactive Spring Cloud Gateway (port `8080`)
- `beneficiaire-service` : Gestion des bénéficiaires avec CQRS et Event Sourcing (port `8081`)
- `virement-service` : Gestion des virements et cycle de vie des états avec CQRS et Event Sourcing (port `8082`)
- `chat-bot-service` : Assistant conversationnel connecté aux services métier via le protocole MCP (port `8083`)
- `frontend-web` : Interface web React communiquant via l'API Gateway (port `5173` / `3000`)

## Prérequis

- Java 21
- Maven 3.9+
- Docker & Docker Compose
- Node.js 18+

## Démarrage d'Axon Server

```bash
docker compose up -d axonserver
```

Interface Web Axon Server : `http://localhost:8024`
