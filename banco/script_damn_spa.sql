SET NAMES utf8mb4;
DROP DATABASE IF EXISTS damn_spa;
CREATE DATABASE damn_spa;
USE damn_spa;

CREATE TABLE cliente (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    telefone VARCHAR(20) NOT NULL 
);

CREATE TABLE funcionario (
    id_funcionario INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    telefone VARCHAR(20) NOT NULL,
    cargo VARCHAR(100) NOT NULL
);

CREATE TABLE sala (
    numero_sala INT PRIMARY KEY
);

CREATE TABLE servico (
    id_servico INT AUTO_INCREMENT PRIMARY KEY,
    nome_servico VARCHAR(100) NOT NULL,
    categoria VARCHAR(100) NOT NULL,
    duracao_em_minutos INT NOT NULL,
    valor DECIMAL(10, 2) NOT NULL,

    CONSTRAINT valor_duracao_positivo CHECK (valor >= 0 AND duracao_em_minutos > 0 
                                                AND duracao_em_minutos <= 90)
);

CREATE TABLE habilitacao_servico ( -- associativa
    id_funcionario INT NOT NULL,
    id_servico INT NOT NULL,
    
    PRIMARY KEY (id_funcionario, id_servico),
    FOREIGN KEY (id_funcionario) REFERENCES funcionario(id_funcionario),
    FOREIGN KEY (id_servico) REFERENCES servico(id_servico)
);

CREATE TABLE sessao (
    id_sessao INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT NOT NULL,
    data_sessao DATE NOT NULL,
    horario TIME NOT NULL,
    id_funcionario INT NOT NULL,
    numero_sala INT NOT NULL,
    id_servico INT NOT NULL,

    CONSTRAINT horarios_disponiveis CHECK (horario IN ('07:00:00', '08:30:00', '10:00:00', 
    '11:30:00', '13:00:00', '14:30:00', '16:00:00', '17:30:00', '19:00:00', '20:30:00')),
    
    CONSTRAINT sessao_habilitacao FOREIGN KEY (id_funcionario, id_servico) 
        REFERENCES habilitacao_servico (id_funcionario, id_servico),
    
    UNIQUE (id_cliente, data_sessao, horario),
    UNIQUE (id_funcionario, data_sessao, horario),
    UNIQUE (numero_sala, data_sessao, horario),
    FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente),
    FOREIGN KEY (id_funcionario) REFERENCES funcionario(id_funcionario),
    FOREIGN KEY (numero_sala) REFERENCES sala(numero_sala),
    FOREIGN KEY (id_servico) REFERENCES servico(id_servico)
);

CREATE TABLE pagamento ( -- fraca
    id_sessao INT PRIMARY KEY,
    forma VARCHAR(20) NOT NULL,
    FOREIGN KEY (id_sessao) REFERENCES sessao(id_sessao),

    CONSTRAINT forma_pagamento CHECK (forma IN ('Crédito', 'Débito', 'Pix', 'Dinheiro'))
);

INSERT INTO cliente (id_cliente, nome, telefone) VALUES
    (1, 'Katsuki Bakugo', '51991000001'),
    (2, 'Izuku Midoriya', '51991000002'),
    (3, 'Himiko Toga', '51991000003'),
    (4, 'All Might', '51991000004'),
    (5,'Shoto Todoroki', '51991000005'),
    (6,'Momo Yaoyorozu', '51991000006'),
    (7,'Eijiro Kirishima', '51991000007'),
    (8,'Star and Stripe', '51991000008'),
    (9,'Tsuyu Asui', '51991000009'),
    (10,'Dabi', '51991000010');

INSERT INTO funcionario (id_funcionario, nome, telefone, cargo) VALUES
    (1,'Maria Rita Winck', '51992000001', 'Manicure'),
    (2,'Daniel Hebe', '51992000002', 'Esteticista'),
    (3,'Alanis Alejandra', '51992000003', 'Manicure'),
    (4,'Natasha de Oliveira', '51992000004', 'Esteticista'),
    (5,'Clarke Griffin', '51992000005', 'Massoterapeuta'),
    (6,'Olivia Rodrigo', '51992000006', 'Esteticista'),
    (7,'Selena Gomez', '51992000007', 'Banhista'),
    (8,'Ochako Uraraka', '51992000008', 'Massoterapeuta'),
    (9,'Larissa Manuela', '51992000009', 'Banhista'),
    (10,'J-Hope', '51992000010', 'Acupunturista');

INSERT INTO sala (numero_sala) VALUES
    (1), (2), (3), (4), (5), (6), (7), (8), (9), (10);

INSERT INTO servico (id_servico, nome_servico, categoria, duracao_em_minutos, valor) VALUES
    (1,'Sauna', 'Banho', 20, 60.00),
    (2,'Shiatsu', 'Técnica terapêutica', 90, 100.00),
    (3,'Lama Rejuvenescedora', 'Banho', 60, 200.00),
    (4,'Manicure', 'Manicure', 60, 45.00),
    (5,'Pedicure', 'Manicure', 60, 40.00),
    (6,'Limpeza Facial Premium', 'Estética', 90, 120.00),
    (7,'Acupuntura', 'Técnica terapêutica', 60, 150.00),
    (8,'Hidratação Capilar', 'Estética', 90, 90.00),
    (9,'Pedras Quentes', 'Massagem', 60, 120.00),
    (10,'Massagem Relaxante', 'Massagem', 60, 70.00);

INSERT INTO habilitacao_servico (id_funcionario, id_servico) VALUES
    (1, 4),
    (1, 5),
    (2, 6),
    (2, 8),
    (3, 4),
    (3, 5),
    (4, 6),
    (4, 8),
    (5, 2),
    (5, 9),
    (5, 10),
    (6, 6),
    (6, 8),
    (7, 1),
    (7, 3),
    (8, 2),
    (8, 9),
    (8, 10),
    (9, 1),
    (9, 3),
    (10, 7);

INSERT INTO sessao (id_sessao, id_cliente, id_funcionario, id_servico, data_sessao, horario, numero_sala) VALUES
    (1, 1, 8, 10, '2026-9-20', '17:30:00', 1),
    (2, 2, 5, 9, '2026-9-20', '19:00:00', 2),
    (3, 3, 5, 2, '2026-10-21', '10:00:00', 3),
    (4, 4, 7, 1, '2026-10-21', '10:00:00', 4),
    (5, 5, 7, 3, '2026-10-23', '11:30:00', 5),
    (6, 6, 3, 4, '2026-10-23', '19:00:00', 6),
    (7, 7, 2, 8, '2026-10-24', '07:00:00', 7),
    (8, 8, 1, 5, '2026-10-24', '16:00:00', 8),
    (9, 9, 7, 3, '2026-10-25', '13:00:00', 9),
    (10, 10, 10, 7, '2026-10-25', '14:30:00', 10),
    (11, 5, 7, 1, '2026-10-25', '20:30:00', 5),
    (12, 2, 1, 5, '2026-10-26', '08:30:00', 7);

INSERT INTO pagamento (id_sessao, forma) VALUES
    (1, 'Pix'),
    (2, 'Crédito'),
    (3, 'Pix'),
    (4, 'Dinheiro'),
    (5, 'Débito'),
    (6, 'Pix'),
    (7, 'Débito'),
    (8, 'Crédito'),
    (9, 'Dinheiro'),
    (10, 'Dinheiro'),
    (11, 'Pix'),
    (12, 'Crédito');

UPDATE cliente SET nome = 'Toyah Todoroki' WHERE nome = 'Dabi';
UPDATE sessao SET horario = '17:30:00' WHERE id_sessao = 8;

DELETE FROM pagamento WHERE id_sessao = 11;
DELETE FROM sessao WHERE id_sessao = 11;

SELECT '1 - Tabela cliente: ';
SELECT * FROM cliente;
SELECT ' ';

SELECT '2 - Nome e telefone dos esteticistas: ';
SELECT nome, telefone FROM funcionario WHERE cargo = 'Esteticista';
SELECT ' ';

SELECT '3 - Nome e telefone dos clientes com id menor igual a 5 (exceto Izuku Midoriya)';
SELECT nome, telefone FROM cliente WHERE id_cliente <= 5 AND nome <> 'Izuku Midoriya';
SELECT ' ';

SELECT '4 - Nome e cargo dos funcionários em ordem alfabética: ';
SELECT nome, cargo FROM funcionario ORDER BY nome ASC;
SELECT ' ';

SELECT '5 - Média de minutos dos serviços: ';
SELECT CONCAT(AVG(duracao_em_minutos), ' minutos') FROM servico;
SELECT ' ';

SELECT '6 - Quantidade de serviços por categoria: ';
SELECT categoria, COUNT(categoria) FROM servico GROUP BY categoria;
SELECT ' ';

SELECT '7 - Clientes com mais de uma sessão: ';
SELECT c.nome AS nome, COUNT(s.id_cliente) FROM sessao s
    INNER JOIN cliente c ON c.id_cliente = s.id_cliente
    GROUP BY c.id_cliente HAVING COUNT(s.id_cliente) > 1;
SELECT ' ';

SELECT '8 - Cargos em ordem alfabética: ';
SELECT DISTINCT cargo FROM funcionario WHERE cargo LIKE '%a%' ORDER BY cargo;