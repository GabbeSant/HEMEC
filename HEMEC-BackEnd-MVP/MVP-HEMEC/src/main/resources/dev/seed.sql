INSERT INTO unidade (id_unidade, nome_unidade) VALUES (1, 'Unidade acadêmica');
INSERT INTO setor (id_setor, id_unidade, nome_setor) VALUES (1, 1, 'Laboratório didático');
INSERT INTO usuario (id_usuario, nome_usuario, id_setor) VALUES (1, 'Operador de demonstração', 1);
INSERT INTO fabricante (id_fabricante, nome_fabricante) VALUES (1, 'Fabricante didático');
INSERT INTO tipo_equipamento (id_tipo, tipo, descricao) VALUES (1, 'ELETRONICO', 'Eletrônico de treinamento');
INSERT INTO equipamento (id_equipamento, num_patrimonio, modelo, status_atual, criticidade, id_setor)
VALUES (1, 'LAB-001', 'Monitor de bancada', 'ATIVO', 'ALTA', 1),
       (2, 'LAB-002', 'Bomba de treinamento', 'EM_MANUTENCAO', 'MEDIA', 1),
       (3, 'LAB-003', 'Simulador de ECG', 'INATIVO', 'BAIXA', 1);
INSERT INTO chamado (id_chamado, descricao_problema, data_abertura, status_chamado, id_usuario, id_equipamento, setor_abertura)
VALUES (1, 'Falha no alarme de teste', TIMESTAMP '2026-12-01 09:00:00', 'EM_ATENDIMENTO', 1, 2, 'Laboratório didático');
INSERT INTO avaliacao (id_avaliacao, id_chamado, nivel_urgencia) VALUES (1, 1, TRUE);
INSERT INTO ordem_servico (id_os, data_geracao, status_os, id_chamado, id_avaliacao)
VALUES (1, TIMESTAMP '2026-12-01 09:30:00', 'EM_EXECUCAO', 1, 1);
