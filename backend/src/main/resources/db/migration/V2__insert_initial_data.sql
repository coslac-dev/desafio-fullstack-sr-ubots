-- Inserção dos times
INSERT INTO teams (type, name) VALUES
                                   ('CARTOES', 'Time de Cartões'),
                                   ('EMPRESTIMOS', 'Time de Empréstimos'),
                                   ('OUTROS', 'Time de Outros Assuntos');

-- Inserção de agentes/atendentes para cada time
-- Time de Cartões (ID 1)
INSERT INTO agents (name, team_id) VALUES
                                       ('João Silva', 1),
                                       ('Maria Santos', 1),
                                       ('Pedro Costa', 1);

-- Time de Empréstimos (ID 2)
INSERT INTO agents (name, team_id) VALUES
                                       ('Ana Oliveira', 2),
                                       ('Carlos Ferreira', 2),
                                       ('Juliana Lima', 2);

-- Time de Outros Assuntos (ID 3)
INSERT INTO agents (name, team_id) VALUES
                                       ('Roberto Alves', 3),
                                       ('Fernanda Souza', 3);

-- Inserção de alguns clientes de exemplo
INSERT INTO customers (name, email) VALUES
                                        ('Cliente Teste 1', 'cliente1@example.com'),
                                        ('Cliente Teste 2', 'cliente2@example.com'),
                                        ('Cliente Teste 3', 'cliente3@example.com');
