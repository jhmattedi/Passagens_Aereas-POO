CREATE DATABASE IF NOT EXISTS passagens_aereas
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE passagens_aereas;

CREATE TABLE aeroportos (
    sigla VARCHAR(5) PRIMARY KEY,
    aeroporto VARCHAR(120) NOT NULL,
    estado VARCHAR(50) NOT NULL,
    cidade VARCHAR(80) NOT NULL
);

CREATE TABLE conexoes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    origem_sigla VARCHAR(5) NOT NULL,
    destino_sigla VARCHAR(5) NOT NULL,
    distancia_km DOUBLE NOT NULL,
    FOREIGN KEY (origem_sigla) REFERENCES aeroportos(sigla),
    FOREIGN KEY (destino_sigla) REFERENCES aeroportos(sigla)
);

-- cada rota suporta ate 3 trechos (maximo de 2 conexoes)
CREATE TABLE rotas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    conexao1_id INT NOT NULL,
    conexao2_id INT NULL,
    conexao3_id INT NULL,
    FOREIGN KEY (conexao1_id) REFERENCES conexoes(id),
    FOREIGN KEY (conexao2_id) REFERENCES conexoes(id),
    FOREIGN KEY (conexao3_id) REFERENCES conexoes(id)
);

-- data em dd/MM/yyyy e hora em HH:mm; preco e calculado em tempo de execucao pela CalcPassagem
CREATE TABLE voos (
    codigo_voo VARCHAR(20) PRIMARY KEY,
    rota_id INT NOT NULL,
    data_voo VARCHAR(10) NOT NULL,
    hora_voo VARCHAR(5) NOT NULL,
    intervalo_retorno_dias INT NOT NULL DEFAULT 0,
    porte_aviao ENUM('PEQUENO', 'MEDIO', 'GRANDE') NOT NULL,
    portao_embarque VARCHAR(10) NOT NULL,
    FOREIGN KEY (rota_id) REFERENCES rotas(id)
);

CREATE TABLE funcionarios (
    matricula VARCHAR(20) PRIMARY KEY,
    nome VARCHAR(100) NOT NULL
);

CREATE TABLE clientes (
    cpf VARCHAR(14) PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    numero_unico_passageiro VARCHAR(60) NULL
);

-- UNIQUE evita venda duplicada do mesmo assento; CHECK obriga matricula no pagamento em dinheiro
CREATE TABLE etickets (
    numero_eticket VARCHAR(50) PRIMARY KEY,
    cliente_cpf VARCHAR(14) NOT NULL,
    codigo_voo VARCHAR(20) NOT NULL,
    num_cadeira VARCHAR(6) NOT NULL,
    valor_total DOUBLE NOT NULL,
    forma_pagamento ENUM('DINHEIRO', 'CRÉDITO', 'DÉBITO') NOT NULL,
    num_cartao VARCHAR(25) NULL,
    matricula_func VARCHAR(20) NULL,
    enviado_servidor BOOLEAN NOT NULL DEFAULT FALSE,
    data_emissao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cliente_cpf) REFERENCES clientes(cpf),
    FOREIGN KEY (codigo_voo) REFERENCES voos(codigo_voo),
    FOREIGN KEY (matricula_func) REFERENCES funcionarios(matricula),
    UNIQUE (codigo_voo, num_cadeira),
    CHECK (forma_pagamento <> 'DINHEIRO' OR matricula_func IS NOT NULL)
);

-- dados iniciais para teste
INSERT INTO funcionarios (matricula, nome) VALUES
('FUNC01', 'Carlos Almeida'),
('FUNC02', 'Mariana Souza');

INSERT INTO aeroportos (sigla, aeroporto, estado, cidade) VALUES
('POA', 'Salgado Filho', 'RS', 'Porto Alegre'),
('GRU', 'Guarulhos', 'SP', 'São Paulo'),
('GIG', 'Galeão', 'RJ', 'Rio de Janeiro'),
('FOR', 'Pinto Martins', 'CE', 'Fortaleza'),
('BSB', 'Juscelino Kubitschek', 'DF', 'Brasília');

INSERT INTO conexoes (origem_sigla, destino_sigla, distancia_km) VALUES
('POA', 'GRU', 852.0),
('GRU', 'BSB', 873.0),
('GRU', 'GIG', 357.0),
('GIG', 'FOR', 2190.0);

INSERT INTO rotas (conexao1_id, conexao2_id, conexao3_id) VALUES
(1, NULL, NULL), -- voo direto: POA -> GRU
(1, 2, NULL),    -- 1 conexao: POA -> GRU -> BSB
(1, 3, 4);       -- 2 conexoes: POA -> GRU -> GIG -> FOR

INSERT INTO voos (codigo_voo, rota_id, data_voo, hora_voo, intervalo_retorno_dias, porte_aviao, portao_embarque) VALUES
('PA101', 1, '20/12/2026', '08:00', 2, 'PEQUENO', 'A1'),
('PA202', 2, '25/12/2026', '10:30', 5, 'MEDIO', 'B3'),
('PA303', 3, '10/01/2027', '14:15', 10, 'GRANDE', 'C2');
