# FlowPay - Sistema de Distribuição e Monitoramento de Atendimentos

> **Desafio Técnico Fullstack Sênior - Ubots** - Sistema para distribuição automática e monitoramento em tempo real de atendimentos da central de relacionamento FlowPay.

[![Java](https://img.shields.io/badge/Java-17-orange)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.3-brightgreen)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-18-blue)](https://reactjs.org/)
[![TypeScript](https://img.shields.io/badge/TypeScript-4.9-blue)](https://www.typescriptlang.org/)
[![Docker](https://img.shields.io/badge/Docker-compose-blue)](https://www.docker.com/)

## 👨‍💻 Candidato

- **Nome:** Lucas Lacerda
- **Email:** lrclacerda@gmail.com
- **WhatsApp:** (31) 9 9200-6642
- **Ligação Normal:** (31) 9 9875-0825
- **Posição:** Desenvolvedor Fullstack Sênior

---

## 📋 Índice

- [Sobre o Projeto](#-sobre-o-projeto)
- [Arquitetura](#-arquitetura)
- [Tecnologias](#-tecnologias)
- [Funcionalidades](#-funcionalidades)
- [Pré-requisitos](#-pré-requisitos)
- [Como Executar](#-como-executar)
  - [Docker (Recomendado)](#-opção-1-docker-recomendado)
  - [Execução Local](#-opção-2-execução-local)
- [Profiles e Ambientes](#-profiles-e-ambientes)
- [Banco de Dados](#-banco-de-dados)
- [API REST](#-api-rest)
- [WebSocket](#-websocket)
- [Testes](#-testes)
- [Estrutura do Projeto](#-estrutura-do-projeto)
- [Decisões Técnicas](#-decisões-técnicas)

---

## 📖 Sobre o Projeto

É um sistema completo de gestão de atendimentos que resolve o problema de distribuição automática e balanceamento de carga entre atendentes de uma central de relacionamento.

### Problema Resolvido

- **Distribuição Inteligente:** Atribui automaticamente atendimentos aos atendentes disponíveis
- **Balanceamento de Carga:** Distribui de forma equilibrada respeitando o limite de 3 atendimentos simultâneos por atendente
- **Fila de Espera:** Gerencia filas quando todos os atendentes estão ocupados
- **Monitoramento em Tempo Real:** Dashboard atualizado via WebSocket para acompanhamento da operação
- **Especialização por Time:** Roteamento automático baseado no assunto do atendimento

### Regras de Negócio

#### Times de Atendimento

| Time | Assunto | Limite por Atendente |
|------|---------|---------------------|
| **Time Cartões** | Problemas com cartão | 3 atendimentos simultâneos |
| **Time Empréstimos** | Contratação de empréstimo | 3 atendimentos simultâneos |
| **Time Outros Assuntos** | Demais assuntos | 3 atendimentos simultâneos |

#### Lógica de Distribuição

1. **Atribuição Automática:** Novo atendimento é atribuído ao atendente do time correto com **menos atendimentos ativos**
2. **Enfileiramento:** Quando todos os atendentes estão no limite, o atendimento entra na **fila de espera** do time
3. **Redistribuição:** Ao finalizar um atendimento, o próximo da fila é **automaticamente distribuído**
4. **Priorização:** Atendimentos são processados em ordem **FIFO** (First In, First Out)

---

## 🏗️ Arquitetura
```
┌─────────────────────────────────────────────────────────────┐
│                    Frontend (React + TS)                    │
│              Dashboard de Monitoramento                     │
│                 http://localhost:3000                        │
│                                                              │
│  • Formulário de criação de atendimentos                   │
│  • Visualização em tempo real dos times                    │
│  • Gerenciamento de atendentes                             │
│  • Monitoramento de filas                                  │
└────────────────────┬────────────────────────────────────────┘
│
│ REST API + WebSocket (STOMP)
│
┌────────────────────▼────────────────────────────────────────┐
│              Backend (Spring Boot 3)                        │
│          API REST + Distribuição de Atendimentos            │
│                http://localhost:8080                         │
│                                                              │
│  • Controllers (REST API)                                   │
│  • Services (Lógica de negócio)                            │
│  • Repositories (Acesso a dados)                           │
│  • WebSocket (Atualizações em tempo real)                  │
│  • AWS SQS (Opcional - Fila distribuída)                   │
└────────────────────┬────────────────────────────────────────┘
│
┌────────────┴────────────┐
│                         │
┌───────▼────────┐      ┌────────▼─────────┐
│ H2 Database    │      │ PostgreSQL       │
│ (Desenvolvimento│      │ (Produção)       │
│ em memória)    │      │ com Docker       │
└────────────────┘      └──────────────────┘
```
### Fluxo de Atendimento
```

Cliente solicita atendimento
│
├─→ Sistema identifica o time correto (Cartões/Empréstimos/Outros)
│
├─→ Busca atendente disponível do time
│   │
│   ├─→ [Atendente disponível] → Atribui imediatamente
│   │                             │
│   │                             └─→ Status: IN_PROGRESS
│   │
│   └─→ [Todos ocupados] → Adiciona na fila
│                          │
│                          └─→ Status: WAITING
│
└─→ WebSocket notifica dashboard
│
└─→ Frontend atualiza em tempo real
```
---

## 🛠️ Tecnologias

### Backend

| Tecnologia | Versão | Finalidade |
|------------|--------|-----------|
| **Java** | 17 | Linguagem principal |
| **Spring Boot** | 3.2.3 | Framework base |
| **Spring Data JPA** | - | Persistência de dados |
| **Spring WebSocket** | - | Comunicação em tempo real |
| **H2 Database** | - | Banco em memória (dev) |
| **PostgreSQL** | 15 | Banco relacional (prod) |
| **Hibernate** | 6.4.4 | ORM |
| **Lombok** | 1.18.30 | Redução de boilerplate |
| **SpringDoc OpenAPI** | 2.3.0 | Documentação Swagger |
| **AWS SDK SQS** | 2.25.16 | Integração com fila SQS (opcional) |
| **JUnit 5** | - | Testes unitários |
| **Mockito** | - | Mocks para testes |

### Frontend

| Tecnologia | Versão | Finalidade |
|------------|--------|-----------|
| **React** | 18 | Biblioteca UI |
| **TypeScript** | 4.9 | Tipagem estática |
| **Axios** | 1.13.5 | Cliente HTTP |
| **STOMP.js** | 7.3.0 | Cliente WebSocket |
| **SockJS** | 1.6.1 | Fallback WebSocket |
| **CSS3** | - | Estilização |

### Infraestrutura

| Tecnologia | Finalidade |
|------------|-----------|
| **Docker** | Containerização |
| **Docker Compose** | Orquestração de containers |
| **Nginx** | Servidor web (frontend) |
| **Maven** | Gerenciamento de dependências (backend) |
| **npm** | Gerenciamento de dependências (frontend) |

---

## ✨ Funcionalidades

### Backend

- ✅ **API REST** completa para gerenciamento de atendimentos e atendentes
- ✅ **Distribuição automática** de atendimentos baseada em disponibilidade
- ✅ **Gerenciamento de filas** por time com processamento FIFO
- ✅ **WebSocket (STOMP)** para atualizações em tempo real
- ✅ **Suporte a AWS SQS FIFO** para distribuição escalável (opcional)
- ✅ **Documentação Swagger** interativa
- ✅ **Múltiplos profiles** (dev com H2, prod com PostgreSQL)
- ✅ **Migrations de banco de dados** automatizadas
- ✅ **Validação de dados** com Bean Validation
- ✅ **Tratamento global de exceções**
- ✅ **Testes unitários** abrangentes
- ✅ **CORS configurado** para integração frontend

### Frontend

- ✅ **Dashboard em tempo real** com WebSocket
- ✅ **Visualização por times** com status dos atendentes
- ✅ **Barra de capacidade visual** (0-3 atendimentos por atendente)
- ✅ **Formulário de criação** de atendimentos
- ✅ **Gerenciamento de atendentes** (adicionar/remover)
- ✅ **Visualização de filas** de espera por time
- ✅ **Finalização de atendimentos** diretamente no dashboard
- ✅ **Atualização automática** via WebSocket com fallback para polling
- ✅ **Interface responsiva** e intuitiva
- ✅ **TypeScript** para type safety

---

## 📦 Pré-requisitos

### Para executar com Docker (Recomendado)

- [Docker](https://www.docker.com/get-started) 20.10+
- [Docker Compose](https://docs.docker.com/compose/install/) 2.0+

### Para executar localmente

#### Backend
- [Java JDK](https://openjdk.org/) 17+
- [Maven](https://maven.apache.org/) 3.8+ (ou usar o wrapper `./mvnw`)
- [PostgreSQL](https://www.postgresql.org/) 15+ (apenas para profile `prod`)

#### Frontend
- [Node.js](https://nodejs.org/) 16+
- [npm](https://www.npmjs.com/) 8+

---

## 🚀 Como Executar

### 🐳 Opção 1: Docker (Recomendado)

Esta é a forma mais rápida e confiável de executar o projeto.

#### Ambiente de Desenvolvimento (LocalStack + PostgreSQL Docker)
```
bash
# Clone o repositório
git clone <url-do-repositorio>
cd ubots-desafio-tecnico

# Inicie todos os serviços
docker-compose --profile dev up --build
```
**Serviços iniciados:**
- ✅ Frontend: http://localhost:3000
- ✅ Backend API: http://localhost:8080
- ✅ Swagger UI: http://localhost:8080/swagger-ui.html
- ✅ PostgreSQL: localhost:5432
- ✅ LocalStack SQS: localhost:4566

#### Ambiente de Produção (AWS SQS Real + PostgreSQL Docker)
```
bash
# 1. Configure as credenciais AWS no arquivo .env.docker
cp backend/.env.docker.example backend/.env.docker
# Edite backend/.env.docker com as credenciais AWS fornecidas no e-mail enviado.

# 2. Inicie os serviços
docker-compose --profile prod-docker up --build
```
#### Comandos Úteis Docker
```
bash
# Ver logs de um serviço específico
docker logs -f flowpay-backend-prod-docker
docker logs -f flowpay-postgres
docker logs -f flowpay-frontend

# Parar todos os serviços
docker-compose --profile dev down
# ou
docker-compose --profile prod-docker down

# Parar e remover volumes (limpa dados do banco)
docker-compose --profile dev down -v

# Reconstruir apenas um serviço
docker-compose --profile dev build backend-dev
docker-compose --profile dev up backend-dev

# Acessar o shell de um container
docker exec -it flowpay-backend-prod-docker sh
docker exec -it flowpay-postgres psql -U flowpay -d flowpay
```
---

### 💻 Opção 2: Execução Local

Para desenvolvimento local sem Docker.

#### 1️⃣ Backend
```
bash
# Navegue para o diretório do backend
cd backend

# Compile o projeto
./mvnw clean install

# Execute com profile dev (H2 em memória)
./mvnw spring-boot:run

# OU execute com profile prod (PostgreSQL)
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```
**URLs disponíveis:**
- API: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html
- H2 Console (apenas dev): http://localhost:8080/h2-console

**Credenciais H2 Console (profile dev):**
- JDBC URL: `jdbc:h2:mem:flowpay`
- Username: `sa`
- Password: *(deixe em branco)*

#### 2️⃣ Frontend
```
bash
# Navegue para o diretório do frontend
cd frontend

# Instale as dependências
npm install

# Inicie o servidor de desenvolvimento
npm start
```
**URL:** http://localhost:3000

#### 3️⃣ PostgreSQL (para profile prod local)

Se quiser rodar o backend localmente com PostgreSQL:
```
bash
# Inicie apenas o PostgreSQL com Docker
docker-compose up postgres

# OU instale e configure PostgreSQL localmente
createdb flowpay
psql -U postgres -d flowpay -f backend/src/main/resources/db/migration/V1__create_initial_schema.sql
psql -U postgres -d flowpay -f backend/src/main/resources/db/migration/V2__insert_initial_data.sql
```
**Configurar variáveis de ambiente:**
```
bash
# Windows (PowerShell)
$env:DB_HOST="localhost"
$env:DB_PORT="5432"
$env:DB_NAME="flowpay"
$env:DB_USER="flowpay"
$env:DB_PASS="flowpay123"
$env:SPRING_PROFILES_ACTIVE="prod"

# Linux/Mac
export DB_HOST=localhost
export DB_PORT=5432
export DB_NAME=flowpay
export DB_USER=flowpay
export DB_PASS=flowpay123
export SPRING_PROFILES_ACTIVE=prod
```
---

## 🔧 Profiles e Ambientes

O projeto suporta diferentes ambientes através de **Spring Profiles**:

### Profile `dev` (Desenvolvimento)

**Características:**
- ✅ Banco de dados **H2 em memória**
- ✅ Dados inicializados automaticamente via `DataInitializer`
- ✅ H2 Console habilitado
- ✅ DDL auto-gerado (`create-drop`)
- ✅ AWS SQS opcional (pode usar LocalStack ou desabilitar)

**Como usar:**
```
bash
# Docker
docker-compose --profile dev up

# Local
./mvnw spring-boot:run
# ou
export SPRING_PROFILES_ACTIVE=dev
java -jar target/flowpay-distribution-1.0.0.jar
```
**Configuração (`application.yml`):**
```
yaml
spring:
datasource:
url: jdbc:h2:mem:flowpay
driver-class-name: org.h2.Driver
jpa:
hibernate:
ddl-auto: create-drop
```
---

### Profile `prod` (Produção)

**Características:**
- ✅ Banco de dados **PostgreSQL**
- ✅ Migrations SQL executadas automaticamente
- ✅ DDL apenas validação (`validate`)
- ✅ H2 Console desabilitado
- ✅ AWS SQS Real (opcional)

**Como usar:**
```
bash
# Docker
docker-compose --profile prod-docker up

# Local
export SPRING_PROFILES_ACTIVE=prod
export DB_HOST=localhost
export DB_PORT=5432
export DB_NAME=flowpay
export DB_USER=flowpay
export DB_PASS=flowpay123
./mvnw spring-boot:run
```
**Configuração (`application.yml`):**
```
yaml
spring:
config:
activate:
on-profile: prod
datasource:
url: jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}
driver-class-name: org.postgresql.Driver
jpa:
hibernate:
ddl-auto: validate
```
---

### Comparação de Profiles

| Característica | `dev` | `prod` |
|----------------|-------|--------|
| **Banco de Dados** | H2 (memória) | PostgreSQL |
| **Persistência** | Não (reinicia zerado) | Sim |
| **Inicialização de Dados** | Automática (código) | Migrations SQL |
| **H2 Console** | ✅ Habilitado | ❌ Desabilitado |
| **Hibernate DDL** | `create-drop` | `validate` |
| **AWS SQS** | LocalStack (opcional) | AWS Real (opcional) |
| **Uso Recomendado** | Desenvolvimento local | Produção / Staging |

---

## 🗄️ Banco de Dados

### Modelo de Dados
```
sql
┌─────────────┐       ┌──────────────┐
│    teams    │       │    agents    │
├─────────────┤       ├──────────────┤
│ id (PK)     │◄──────┤ id (PK)      │
│ type        │       │ name         │
│ name        │       │ team_id (FK) │
└─────────────┘       └──────────────┘
│
│
┌───────▼────────┐       ┌──────────────┐
│  attendances   │       │  customers   │
├────────────────┤       ├──────────────┤
│ id (PK)        │       │ id (PK)      │
│ customer_id(FK)│──────►│ name         │
│ agent_id (FK)  │       │ email        │
│ subject        │       └──────────────┘
│ status         │
│ created_at     │
│ started_at     │
│ completed_at   │
└────────────────┘
```
### Migrations

As migrations SQL estão em `backend/src/main/resources/db/migration/`:

**V1__create_initial_schema.sql**
- Cria tabelas: `teams`, `agents`, `customers`, `attendances`
- Cria índices para performance
- Define foreign keys e constraints

**V2__insert_initial_data.sql**
- Insere 3 times (Cartões, Empréstimos, Outros)
- Insere 8 agentes distribuídos pelos times
- Insere 3 clientes de exemplo

### Conexão ao PostgreSQL

**Via DBeaver / pgAdmin:**
```

Host: localhost
Port: 5432
Database: flowpay
Username: flowpay
Password: flowpay123
```
**Via CLI (psql):**
```bash
# Conectar ao container Docker
docker exec -it flowpay-postgres psql -U flowpay -d flowpay

# Comandos úteis
\dt              # Listar tabelas
\d agents        # Descrever estrutura da tabela
SELECT * FROM teams;
SELECT * FROM agents;
\q               # Sair
```

---

## 🌐 API REST

### Base URL

```
http://localhost:8080/api
```


### Documentação Interativa

**Swagger UI:** http://localhost:8080/swagger-ui.html

### Endpoints

#### 📋 Atendimentos

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| **POST** | `/api/attendances` | Criar novo atendimento |
| **GET** | `/api/attendances` | Listar todos os atendimentos |
| **GET** | `/api/attendances?status={status}` | Filtrar por status |
| **GET** | `/api/attendances/{id}` | Buscar atendimento por ID |
| **GET** | `/api/attendances/agent/{agentId}` | Atendimentos de um atendente |
| **PATCH** | `/api/attendances/{id}/complete` | Finalizar atendimento |

**Status disponíveis:** `WAITING`, `IN_PROGRESS`, `COMPLETED`

#### 👥 Atendentes

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| **POST** | `/api/agents` | Cadastrar novo atendente |
| **GET** | `/api/agents` | Listar todos os atendentes |
| **DELETE** | `/api/agents/{id}` | Remover atendente |

#### 📊 Dashboard

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| **GET** | `/api/dashboard` | Dados consolidados do dashboard |

### Exemplos de Requisições

#### Criar Atendimento

```
POST /api/attendances
Content-Type: application/json

{
"customerName": "João Silva",
"customerEmail": "joao@email.com",
"subject": "PROBLEMAS_CARTAO"
}
```


**Valores válidos para `subject`:**
- `PROBLEMAS_CARTAO` → Roteado para Time Cartões
- `CONTRATACAO_EMPRESTIMO` → Roteado para Time Empréstimos
- `OUTROS` → Roteado para Time Outros Assuntos

**Resposta:**
```json
{
  "id": 1,
  "customerName": "João Silva",
  "customerEmail": "joao@email.com",
  "subject": "PROBLEMAS_CARTAO",
  "status": "IN_PROGRESS",
  "agentName": "Ana Silva",
  "teamName": "Equipe de Cartões",
  "createdAt": "2024-02-19T10:30:00",
  "startedAt": "2024-02-19T10:30:01",
  "completedAt": null
}
```


#### Cadastrar Atendente

```
POST /api/agents
Content-Type: application/json

{
  "name": "Maria Santos",
  "teamType": "CARTOES"
}
```


**Valores válidos para `teamType`:**
- `CARTOES`
- `EMPRESTIMOS`
- `OUTROS`

**Resposta:**
```json
{
  "id": 9,
  "name": "Maria Santos",
  "teamType": "CARTOES",
  "teamName": "Equipe de Cartões",
  "activeAttendances": 0,
  "available": true
}
```


#### Finalizar Atendimento

```
PATCH /api/attendances/1/complete
```


**Resposta:**
```json
{
  "id": 1,
  "status": "COMPLETED",
  "completedAt": "2024-02-19T10:35:00"
}
```


#### Dashboard

```
GET /api/dashboard
```


**Resposta:**
```json
{
  "totalAttendancesInProgress": 5,
  "totalAttendancesWaiting": 2,
  "totalAttendancesCompleted": 10,
  "teams": [
    {
      "teamId": 1,
      "teamName": "Equipe de Cartões",
      "teamType": "CARTOES",
      "totalAgents": 3,
      "availableAgents": 2,
      "attendancesInProgress": 3,
      "attendancesWaiting": 1,
      "agents": ["..."],
      "queuedAttendances": ["..."]
    }
  ]
}
```


---

## 🔌 WebSocket

### Conexão

**Endpoint:** `ws://localhost:8080/ws`
**Protocol:** STOMP over SockJS

### Topic de Atualização

```
/topic/dashboard
```


### Como Funciona

1. Cliente se conecta ao endpoint `/ws`
2. Cliente se inscreve no tópico `/topic/dashboard`
3. Servidor envia atualizações automáticas quando:
    - Novo atendimento é criado
    - Atendimento é finalizado
    - Atendente é adicionado/removido
    - Status de atendimento muda

### Exemplo (JavaScript/TypeScript)

```typescript
import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';

const socket = new SockJS('http://localhost:8080/ws');
const stompClient = new Client({
  webSocketFactory: () => socket,
  onConnect: () => {
    stompClient.subscribe('/topic/dashboard', (message) => {
      const dashboardData = JSON.parse(message.body);
      // Atualizar UI com novos dados
      console.log('Dashboard atualizado:', dashboardData);
    });
  }
});

stompClient.activate();
```


**Fallback:** O frontend implementa polling a cada 5 segundos caso o WebSocket não esteja disponível.

---

## 🧪 Testes

### Executar Todos os Testes

```shell script
cd backend
./mvnw test
```


### Cobertura de Testes

#### Service Layer
- ✅ Criação de atendimento
- ✅ Atribuição automática a atendente disponível
- ✅ Enfileiramento quando todos ocupados
- ✅ Distribuição FIFO da fila
- ✅ Respeito ao limite de 3 atendimentos simultâneos
- ✅ Finalização de atendimento
- ✅ Redistribuição após finalização
- ✅ Gerenciamento de atendentes
- ✅ Reatribuição ao remover atendente
- ✅ Roteamento por assunto/time

#### Controller Layer
- ✅ Endpoints REST
- ✅ Validação de entrada
- ✅ Tratamento de erros
- ✅ Códigos HTTP corretos

### Executar Teste Específico

```shell script
./mvnw test -Dtest=DistributionServiceTest
./mvnw test -Dtest=AgentManagementTest
./mvnw test -Dtest=AttendanceControllerTest
```


### Ver Relatório de Cobertura

```shell script
./mvnw test jacoco:report
# Relatório em: target/site/jacoco/index.html
```


---

## 📁 Estrutura do Projeto

```
ubots-desafio-tecnico/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/flowpay/distribution/
│   │   │   │   ├── config/              # Configurações
│   │   │   │   │   ├── CorsConfig.java
│   │   │   │   │   ├── DataInitializer.java
│   │   │   │   │   ├── OpenApiConfig.java
│   │   │   │   │   ├── SqsConfig.java
│   │   │   │   │   └── WebSocketConfig.java
│   │   │   │   ├── controller/          # REST Controllers
│   │   │   │   │   ├── AgentController.java
│   │   │   │   │   ├── AttendanceController.java
│   │   │   │   │   └── DashboardController.java
│   │   │   │   ├── dto/                 # Data Transfer Objects
│   │   │   │   │   ├── AgentRequest.java
│   │   │   │   │   ├── AgentResponse.java
│   │   │   │   │   ├── AttendanceRequest.java
│   │   │   │   │   ├── AttendanceResponse.java
│   │   │   │   │   ├── DashboardData.java
│   │   │   │   │   └── TeamDashboard.java
│   │   │   │   ├── enums/               # Enumerações
│   │   │   │   │   ├── AttendanceStatus.java
│   │   │   │   │   ├── Subject.java
│   │   │   │   │   └── TeamType.java
│   │   │   │   ├── exception/           # Tratamento de exceções
│   │   │   │   │   ├── BusinessException.java
│   │   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   │   └── ResourceNotFoundException.java
│   │   │   │   ├── messaging/           # AWS SQS (opcional)
│   │   │   │   │   ├── impl/
│   │   │   │   │   │   ├── SqsConsumer.java
│   │   │   │   │   │   └── SqsProducer.java
│   │   │   │   │   ├── IQueueConsumer.java
│   │   │   │   │   └── IQueueProducer.java
│   │   │   │   ├── model/               # Entidades JPA
│   │   │   │   │   ├── Agent.java
│   │   │   │   │   ├── Attendance.java
│   │   │   │   │   ├── Customer.java
│   │   │   │   │   └── Team.java
│   │   │   │   ├── repository/          # Spring Data JPA
│   │   │   │   │   ├── AgentRepository.java
│   │   │   │   │   ├── AttendanceRepository.java
│   │   │   │   │   ├── CustomerRepository.java
│   │   │   │   │   └── TeamRepository.java
│   │   │   │   ├── service/             # Lógica de negócio
│   │   │   │   │   ├── impl/
│   │   │   │   │   │   └── DistributionService.java
│   │   │   │   │   └── IDistributionService.java
│   │   │   │   └── DistributionApplication.java
│   │   │   └── resources/
│   │   │       ├── db/migration/        # SQL Migrations
│   │   │       │   ├── V1__create_initial_schema.sql
│   │   │       │   └── V2__insert_initial_data.sql
│   │   │       └── application.yml      # Configuração Spring
│   │   └── test/                        # Testes
│   ├── .env.docker                      # Env vars para Docker (prod)
│   ├── .env.external                    # Env vars para prod externo
│   ├── Dockerfile                       # Imagem Docker do backend
│   └── pom.xml                          # Dependências Maven
│
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── components/                  # Componentes React
│   │   │   ├── AgentBadge.tsx
│   │   │   ├── Dashboard.tsx
│   │   │   ├── NewAttendanceForm.tsx
│   │   │   ├── QueueList.tsx
│   │   │   └── TeamCard.tsx
│   │   ├── services/                    # Serviços
│   │   │   ├── api.ts                   # Cliente HTTP
│   │   │   └── websocket.ts             # Cliente WebSocket
│   │   ├── types/                       # TypeScript types
│   │   │   └── index.ts
│   │   ├── App.tsx                      # Componente principal
│   │   ├── App.css                      # Estilos globais
│   │   └── index.tsx                    # Entry point
│   ├── Dockerfile                       # Imagem Docker do frontend
│   ├── nginx.conf                       # Configuração Nginx
│   └── package.json                     # Dependências npm
│
├── docker-compose.yml                   # Orquestração Docker
├── .gitignore
└── README.md                            # Este arquivo
```


---

## 💡 Decisões Técnicas

### Arquitetura

#### Clean Architecture
- **Separação em camadas:** Controller → Service → Repository
- **Injeção de dependência** via Spring
- **DTOs** para comunicação entre camadas
- **Interfaces** para desacoplamento (IDistributionService, IQueueProducer)

#### Design Patterns
- **Strategy:** Distribuição de atendimentos baseada em disponibilidade
- **Observer:** WebSocket para notificações em tempo real
- **Repository:** Spring Data JPA
- **Dependency Injection:** Spring IoC
- **Builder:** Lombok @Builder nos DTOs e entidades

### Backend

#### Por que Spring Boot?
- ✅ Ecossistema maduro e completo
- ✅ Spring Data JPA reduz boilerplate
- ✅ WebSocket nativo via STOMP
- ✅ Documentação Swagger automática
- ✅ Excelente para microserviços

#### Por que PostgreSQL?
- ✅ Banco relacional robusto
- ✅ ACID completo
- ✅ Open-source
- ✅ Excelente performance
- ✅ Suporte a índices para otimização

#### Por que H2 para dev?
- ✅ Rápido para iniciar
- ✅ Não requer instalação externa
- ✅ Console web integrado
- ✅ Ideal para testes

#### AWS SQS (Opcional)
- ✅ Fila FIFO garante ordem
- ✅ Escalabilidade horizontal
- ✅ Retry automático
- ✅ Fallback: distribuição direta sem fila

### Frontend

#### Por que React?
- ✅ Component-based
- ✅ Virtual DOM para performance
- ✅ Hooks para state management
- ✅ Ecossistema rico

#### Por que TypeScript?
- ✅ Type safety
- ✅ Autocomplete melhorado
- ✅ Refatoração mais segura
- ✅ Documentação implícita

#### Por que WebSocket?
- ✅ Atualizações em tempo real
- ✅ Menos overhead que polling
- ✅ Bidirecional
- ✅ STOMP sobre SockJS para compatibilidade

### Docker

#### Multi-stage Build
- ✅ Imagem final menor
- ✅ Separação build/runtime
- ✅ Cache de dependências

#### Docker Compose Profiles
- ✅ Múltiplos ambientes (dev/prod)
- ✅ Serviços condicionais
- ✅ Reutilização de configuração

---

## 📞 Contato

**Lucas Lacerda**

- 📧 Email: lrclacerda@gmail.com
- 📱 WhatsApp: (31) 9 9200-6642
- 📱 Ligação Normal: (31) 9 9875-0825
- 💼 LinkedIn: [https://www.linkedin.com/in/lucas-lacerda-a6a5a970/](#)

---

Este projeto foi desenvolvido como parte do desafio técnico para a vaga de Desenvolvedor Fullstack Sênior na **Ubots**.

---

**Desenvolvido por Lucas Lacerda**

