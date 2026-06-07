-- ============================================================
--  Script de Criação do Banco de Dados - Disk'Gole Distribuidora
--  Banco: SQLite (arquivo diskgole.db)
-- ============================================================

-- Tabela: usuarios (entidade FORTE - sem dependências)
CREATE TABLE IF NOT EXISTS usuarios (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    nome       TEXT    NOT NULL,
    login      TEXT    NOT NULL UNIQUE,
    senha      TEXT    NOT NULL,
    perfil     TEXT    NOT NULL DEFAULT 'OPERADOR', -- ADMIN / OPERADOR
    ativo      INTEGER NOT NULL DEFAULT 1,
    criado_em  TEXT    NOT NULL DEFAULT (datetime('now','localtime'))
);

-- Tabela: clientes (entidade FORTE)
CREATE TABLE IF NOT EXISTS clientes (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    nome_razao       TEXT    NOT NULL,
    cpf_cnpj         TEXT    NOT NULL UNIQUE,
    telefone         TEXT    NOT NULL,
    endereco_entrega TEXT    NOT NULL,
    ativo            INTEGER NOT NULL DEFAULT 1,
    criado_em        TEXT    NOT NULL DEFAULT (datetime('now','localtime'))
);

-- Tabela: categorias (entidade FORTE - usada em ComboBox)
CREATE TABLE IF NOT EXISTS categorias (
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    nome      TEXT    NOT NULL UNIQUE,
    descricao TEXT
);

-- Tabela: produtos (relacionamento N:1 com categorias - usa ComboBox)
CREATE TABLE IF NOT EXISTS produtos (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    nome           TEXT    NOT NULL,
    categoria_id   INTEGER NOT NULL,
    preco_venda    REAL    NOT NULL,
    quantidade     INTEGER NOT NULL DEFAULT 0,
    cod_barras_sku TEXT    NOT NULL UNIQUE,
    ativo          INTEGER NOT NULL DEFAULT 1,
    criado_em      TEXT    NOT NULL DEFAULT (datetime('now','localtime')),
    FOREIGN KEY (categoria_id) REFERENCES categorias(id)
);

-- Tabela: pedidos (relacionamento N:1 com clientes)
CREATE TABLE IF NOT EXISTS pedidos (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    cliente_id      INTEGER NOT NULL,
    forma_pagamento TEXT    NOT NULL, -- DINHEIRO / CARTAO_CREDITO / PIX
    valor_total     REAL    NOT NULL DEFAULT 0,
    status          TEXT    NOT NULL DEFAULT 'FINALIZADO',
    criado_em       TEXT    NOT NULL DEFAULT (datetime('now','localtime')),
    FOREIGN KEY (cliente_id) REFERENCES clientes(id)
);

-- Tabela: itens_pedido (relacionamento com pedidos e produtos)
CREATE TABLE IF NOT EXISTS itens_pedido (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    pedido_id   INTEGER NOT NULL,
    produto_id  INTEGER NOT NULL,
    quantidade  INTEGER NOT NULL,
    preco_unit  REAL    NOT NULL,
    subtotal    REAL    NOT NULL,
    FOREIGN KEY (pedido_id)  REFERENCES pedidos(id),
    FOREIGN KEY (produto_id) REFERENCES produtos(id)
);

-- ============================================================
-- Dados Iniciais
-- ============================================================
INSERT OR IGNORE INTO usuarios (nome, login, senha, perfil)
VALUES ('Administrador', 'admin', 'admin123', 'ADMIN');

INSERT OR IGNORE INTO categorias (nome, descricao) VALUES
    ('Cervejas',    'Cervejas nacionais e importadas'),
    ('Refrigerantes','Refrigerantes em geral'),
    ('Águas',       'Águas minerais e com gás'),
    ('Destilados',  'Whisky, vodka, gin e outros'),
    ('Energéticos', 'Bebidas energéticas');
