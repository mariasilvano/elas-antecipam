-- Usuária analista da demonstração (não existe cadastro de analista na API)
-- Senha de teste: senha-de-teste (gravada com BCrypt)
INSERT INTO usuario (nome, email, data_nascimento, perfil, senha) VALUES
('Analista Demo', 'analista@elasantecipam.test', '1990-01-01', 'ANALISTA', '$2a$10$FlOhTZLMzmo7fYXiOz8ujOsWcX5tTUt2cZ3rmo7mZ9eIaXsC21AU2');

-- Vendas de ml/dados/vendas_reservadas.csv (outubro, fora do treino do modelo), sem a coluna fraude.
-- A base é simulada. As 30 foram ESCOLHIDAS para a demonstração: cada bloco de 5 tem,
-- segundo o modelo, 3 de risco baixo, 1 médio e 1 alto. Não é uma amostra aleatória.
-- id_venda no CSV, na ordem: 75464, 75527, 75484, 75594, 75499, 75657, 75724, 75715, 75785, 75690, 75857, 75919, 75801, 75985, 75832, 76047, 76114, 75866, 76178, 76008, 76241, 76304, 76185, 76365, 76288, 76431, 76494, 76264, 76559, 76513
INSERT INTO venda (valor, parcelas, data_venda, status, tipo_pagamento, modo_captura, cliente_novo, vendas_cartao_10min, categoria_loja, ticket_medio_loja) VALUES
(27.01, 1, '2026-10-01 00:20:00', 'DISPONIVEL', 'debito', 'chip', FALSE, 1, 'lanchonete', 35.55),
(27.83, 1, '2026-10-02 21:56:00', 'DISPONIVEL', 'debito', 'aproximacao', FALSE, 1, 'lanchonete', 34.19),
(473.67, 10, '2026-10-01 14:47:00', 'DISPONIVEL', 'credito', 'digitada', TRUE, 1, 'salao_de_beleza', 72.41),
(41.76, 1, '2026-10-04 17:39:00', 'DISPONIVEL', 'debito', 'chip', FALSE, 1, 'acaiteria', 27.16),
(2907.02, 12, '2026-10-02 00:16:00', 'DISPONIVEL', 'credito', 'digitada', TRUE, 1, 'farmacia', 64.83),
(74.67, 1, '2026-10-06 12:00:00', 'DISPONIVEL', 'credito', 'aproximacao', FALSE, 1, 'salao_de_beleza', 84.28),
(90.64, 1, '2026-10-08 08:07:00', 'DISPONIVEL', 'debito', 'aproximacao', FALSE, 1, 'farmacia', 106.1),
(11.45, 1, '2026-10-07 22:14:00', 'DISPONIVEL', 'credito', 'aproximacao', TRUE, 2, 'acaiteria', 36.77),
(105.88, 1, '2026-10-10 08:19:00', 'DISPONIVEL', 'debito', 'aproximacao', FALSE, 1, 'pet_shop', 113.05),
(1402.59, 3, '2026-10-07 10:27:00', 'DISPONIVEL', 'credito', 'chip', TRUE, 1, 'farmacia', 102.78),
(107.73, 1, '2026-10-11 20:27:00', 'DISPONIVEL', 'debito', 'aproximacao', TRUE, 1, 'farmacia', 73.01),
(166.75, 1, '2026-10-13 13:27:00', 'DISPONIVEL', 'credito', 'aproximacao', TRUE, 1, 'pet_shop', 183.52),
(256.26, 1, '2026-10-10 13:01:00', 'DISPONIVEL', 'credito', 'digitada', TRUE, 1, 'loja_de_roupas', 177.56),
(46.89, 1, '2026-10-14 17:16:00', 'DISPONIVEL', 'credito', 'aproximacao', FALSE, 1, 'padaria', 28.05),
(67.63, 1, '2026-10-11 09:13:00', 'DISPONIVEL', 'credito', 'digitada', TRUE, 4, 'papelaria', 69.94),
(111.75, 1, '2026-10-16 10:05:00', 'DISPONIVEL', 'debito', 'chip', FALSE, 1, 'pet_shop', 183.52),
(121.7, 1, '2026-10-18 08:55:00', 'DISPONIVEL', 'debito', 'chip', FALSE, 1, 'pet_shop', 166.06),
(103.59, 3, '2026-10-12 09:26:00', 'DISPONIVEL', 'credito', 'aproximacao', TRUE, 2, 'farmacia', 42.47),
(84.7, 1, '2026-10-20 08:15:00', 'DISPONIVEL', 'credito', 'chip', FALSE, 1, 'farmacia', 73.26),
(612.49, 1, '2026-10-15 09:31:00', 'DISPONIVEL', 'credito', 'aproximacao', TRUE, 1, 'padaria', 44.03),
(97.24, 1, '2026-10-21 19:48:00', 'DISPONIVEL', 'debito', 'aproximacao', FALSE, 1, 'salao_de_beleza', 160.02),
(81.72, 1, '2026-10-23 13:49:00', 'DISPONIVEL', 'credito', 'aproximacao', FALSE, 1, 'pet_shop', 113.05),
(105.71, 1, '2026-10-20 11:11:00', 'DISPONIVEL', 'credito', 'digitada', TRUE, 1, 'farmacia', 106.1),
(23.19, 1, '2026-10-24 20:48:00', 'DISPONIVEL', 'credito', 'chip', TRUE, 1, 'acaiteria', 31.96),
(1763.37, 10, '2026-10-23 01:58:00', 'DISPONIVEL', 'credito', 'digitada', TRUE, 1, 'salao_de_beleza', 154.33),
(16.2, 1, '2026-10-26 17:04:00', 'DISPONIVEL', 'credito', 'chip', FALSE, 1, 'lanchonete', 41.06),
(237.54, 1, '2026-10-28 15:51:00', 'DISPONIVEL', 'debito', 'aproximacao', TRUE, 1, 'salao_de_beleza', 175.95),
(27.16, 1, '2026-10-22 14:05:00', 'DISPONIVEL', 'credito', 'digitada', TRUE, 1, 'farmacia', 42.47),
(37.28, 1, '2026-10-30 08:16:00', 'DISPONIVEL', 'credito', 'chip', FALSE, 1, 'farmacia', 93.47),
(1977.27, 12, '2026-10-29 01:37:00', 'DISPONIVEL', 'credito', 'digitada', TRUE, 1, 'pet_shop', 167.56);
