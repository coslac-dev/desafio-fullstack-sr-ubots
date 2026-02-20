-- Criação da tabela de times
CREATE TABLE teams (
                       id BIGSERIAL PRIMARY KEY,
                       type VARCHAR(50) NOT NULL UNIQUE,
                       name VARCHAR(255) NOT NULL
);

-- Criação da tabela de agentes/atendentes
CREATE TABLE agents (
                        id BIGSERIAL PRIMARY KEY,
                        name VARCHAR(255) NOT NULL,
                        team_id BIGINT NOT NULL,
                        CONSTRAINT fk_agent_team FOREIGN KEY (team_id) REFERENCES teams(id)
);

-- Criação da tabela de clientes
CREATE TABLE customers (
                           id BIGSERIAL PRIMARY KEY,
                           name VARCHAR(255) NOT NULL,
                           email VARCHAR(255) NOT NULL
);

-- Criação da tabela de atendimentos
CREATE TABLE attendances (
                             id BIGSERIAL PRIMARY KEY,
                             customer_id BIGINT NOT NULL,
                             subject VARCHAR(50) NOT NULL,
                             agent_id BIGINT,
                             status VARCHAR(50) NOT NULL,
                             created_at TIMESTAMP NOT NULL,
                             started_at TIMESTAMP,
                             completed_at TIMESTAMP,
                             CONSTRAINT fk_attendance_customer FOREIGN KEY (customer_id) REFERENCES customers(id),
                             CONSTRAINT fk_attendance_agent FOREIGN KEY (agent_id) REFERENCES agents(id)
);

-- Criação de índices para melhor performance
CREATE INDEX idx_agents_team_id ON agents(team_id);
CREATE INDEX idx_attendances_customer_id ON attendances(customer_id);
CREATE INDEX idx_attendances_agent_id ON attendances(agent_id);
CREATE INDEX idx_attendances_status ON attendances(status);
CREATE INDEX idx_attendances_created_at ON attendances(created_at);
