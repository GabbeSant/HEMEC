-- Instalação em um schema MySQL 8.4 novo e vazio (utf8mb4).
-- A aplicação usa este esquema com o perfil prod e ddl-auto=validate.
CREATE TABLE unidade (
    id_unidade INT PRIMARY KEY,
    nome_unidade VARCHAR(100) NOT NULL,
    UNIQUE (nome_unidade)
);

CREATE TABLE setor (
    id_setor INT PRIMARY KEY,
    id_unidade INT NOT NULL,
    nome_setor VARCHAR(100) NOT NULL,
    UNIQUE (id_unidade, nome_setor)
);

CREATE TABLE equipamento (
    id_equipamento INT PRIMARY KEY,
    num_patrimonio VARCHAR(50) NOT NULL,
    modelo VARCHAR(100) NOT NULL,
    nome VARCHAR(100),
    numero_serie VARCHAR(100),
    status_atual ENUM('ATIVO', 'INATIVO', 'EM_MANUTENCAO', 'DESCARTADO') NOT NULL,
    id_setor INT,
    id_tipo INT,
    id_fabricante INT,
    criticidade ENUM('BAIXA', 'MEDIA', 'ALTA') NOT NULL,
    UNIQUE (num_patrimonio)
);

CREATE TABLE tipo_equipamento (
    id_tipo INT PRIMARY KEY,
    tipo ENUM('ELETRICO', 'MECANICO', 'HIDRAULICO', 'ELETRONICO', 'OUTRO') NOT NULL,
    descricao VARCHAR(255) NOT NULL
);

CREATE TABLE fabricante (
    id_fabricante INT PRIMARY KEY,
    nome_fabricante VARCHAR(100) NOT NULL,
    UNIQUE (nome_fabricante)
);

CREATE TABLE usuario (
    id_usuario INT PRIMARY KEY,
    nome_usuario VARCHAR(100) NOT NULL,
    id_setor INT NOT NULL
);

CREATE TABLE chamado (
    id_chamado INT PRIMARY KEY,
    id_usuario INT NOT NULL,
    id_equipamento INT NOT NULL,
    descricao_problema VARCHAR(500) NOT NULL,
    setor_abertura VARCHAR(100),
    data_abertura DATETIME(6) NOT NULL,
    status_chamado ENUM('ABERTO', 'EM_ATENDIMENTO', 'AGUARDANDO_PECA', 'RESOLVIDO', 'CANCELADO') NOT NULL
);

CREATE TABLE ordem_servico (
    id_os INT PRIMARY KEY,
    status_os ENUM('PENDENTE', 'EM_EXECUCAO', 'CONCLUIDA', 'CANCELADA') NOT NULL,
    data_geracao DATETIME(6) NOT NULL,
    id_chamado INT NOT NULL,
    id_avaliacao INT NOT NULL,
    UNIQUE (id_avaliacao)
);

CREATE TABLE peca (
    id_peca INT PRIMARY KEY,
    codigo_peca VARCHAR(50) NOT NULL,
    nome_peca VARCHAR(100) NOT NULL,
    UNIQUE (codigo_peca, nome_peca)
);

CREATE TABLE ordem_servico_item (
    id_os_item INT PRIMARY KEY AUTO_INCREMENT,
    quantidade INT NOT NULL,
    id_peca INT NOT NULL,
    id_os INT NOT NULL,
    UNIQUE (id_peca, id_os)
);

CREATE TABLE manutencao (
    id_manutencao INT PRIMARY KEY,
    tipo_manutencao ENUM('PREVENTIVA', 'CORRETIVA', 'PREDITIVA') NOT NULL,
    id_os INT NOT NULL,
    id_usuario INT NOT NULL,
    data_execucao DATETIME(6) NOT NULL,
    status_substituicao ENUM('REALIZADA', 'NAO_REALIZADA', 'PARCIAL'),
    checklist_status ENUM('APROVADO', 'REPROVADO', 'PENDENTE'),
    descricao_reparo VARCHAR(500),
    status_corretiva ENUM('CONCLUIDO', 'INCOMPLETO', 'FALHA'),
    testes_finais VARCHAR(500),
    tecnico VARCHAR(100),
    setor_atendimento VARCHAR(100),
    servico_executado VARCHAR(500),
    minutos_trabalhados INT,
    classificacao ENUM('COI', 'COE'),
    empresa VARCHAR(100)
);

CREATE TABLE checklist_item (
    id_item INT PRIMARY KEY,
    tipo_teste ENUM('VISUAL', 'FUNCIONAL', 'SEGURANCA', 'CALIBRACAO') NOT NULL,
    descricao_teste VARCHAR(255) NOT NULL,
    id_manutencao INT NOT NULL
);

CREATE TABLE avaliacao (
    id_avaliacao INT PRIMARY KEY,
    id_chamado INT NOT NULL,
    nivel_urgencia BIT(1) NOT NULL
);

ALTER TABLE setor ADD FOREIGN KEY(id_unidade) REFERENCES unidade (id_unidade);
ALTER TABLE equipamento ADD FOREIGN KEY(id_setor) REFERENCES setor (id_setor);
ALTER TABLE equipamento ADD FOREIGN KEY(id_tipo) REFERENCES tipo_equipamento (id_tipo);
ALTER TABLE equipamento ADD FOREIGN KEY(id_fabricante) REFERENCES fabricante (id_fabricante);
ALTER TABLE usuario ADD FOREIGN KEY(id_setor) REFERENCES setor (id_setor);
ALTER TABLE chamado ADD FOREIGN KEY(id_usuario) REFERENCES usuario (id_usuario);
ALTER TABLE chamado ADD FOREIGN KEY(id_equipamento) REFERENCES equipamento (id_equipamento);
ALTER TABLE ordem_servico ADD FOREIGN KEY(id_chamado) REFERENCES chamado (id_chamado);
ALTER TABLE ordem_servico ADD FOREIGN KEY(id_avaliacao) REFERENCES avaliacao (id_avaliacao);
ALTER TABLE ordem_servico_item ADD FOREIGN KEY(id_peca) REFERENCES peca (id_peca);
ALTER TABLE ordem_servico_item ADD FOREIGN KEY(id_os) REFERENCES ordem_servico (id_os);
ALTER TABLE manutencao ADD FOREIGN KEY(id_os) REFERENCES ordem_servico (id_os);
ALTER TABLE manutencao ADD FOREIGN KEY(id_usuario) REFERENCES usuario (id_usuario);
ALTER TABLE checklist_item ADD FOREIGN KEY(id_manutencao) REFERENCES manutencao (id_manutencao);
ALTER TABLE avaliacao ADD FOREIGN KEY(id_chamado) REFERENCES chamado (id_chamado);
