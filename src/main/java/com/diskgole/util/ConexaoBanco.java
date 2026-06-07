package com.diskgole.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Singleton de conexão com banco SQLite.
 */
public class ConexaoBanco {

    private static final String URL = "jdbc:sqlite:diskgole.db";
    private static Connection instancia;

    private ConexaoBanco() {}

    public static Connection getConexao() throws SQLException {
        if (instancia == null || instancia.isClosed()) {
            instancia = DriverManager.getConnection(URL);
            instancia.setAutoCommit(true);
            inicializarBanco(instancia);
        }
        return instancia;
    }

    private static void inicializarBanco(Connection con) throws SQLException {
        try (Statement st = con.createStatement()) {
            st.executeUpdate("PRAGMA foreign_keys = ON");

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS usuarios (
                    id         INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome       TEXT    NOT NULL,
                    login      TEXT    NOT NULL UNIQUE,
                    senha      TEXT    NOT NULL,
                    perfil     TEXT    NOT NULL DEFAULT 'OPERADOR',
                    ativo      INTEGER NOT NULL DEFAULT 1,
                    criado_em  TEXT    NOT NULL DEFAULT (datetime('now','localtime'))
                )""");

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS clientes (
                    id               INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome_razao       TEXT    NOT NULL,
                    cpf_cnpj         TEXT    NOT NULL UNIQUE,
                    telefone         TEXT    NOT NULL,
                    endereco_entrega TEXT    NOT NULL,
                    ativo            INTEGER NOT NULL DEFAULT 1,
                    criado_em        TEXT    NOT NULL DEFAULT (datetime('now','localtime'))
                )""");

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS categorias (
                    id        INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome      TEXT    NOT NULL UNIQUE,
                    descricao TEXT
                )""");

            st.executeUpdate("""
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
                )""");

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS pedidos (
                    id              INTEGER PRIMARY KEY AUTOINCREMENT,
                    cliente_id      INTEGER NOT NULL,
                    forma_pagamento TEXT    NOT NULL,
                    valor_total     REAL    NOT NULL DEFAULT 0,
                    status          TEXT    NOT NULL DEFAULT 'FINALIZADO',
                    criado_em       TEXT    NOT NULL DEFAULT (datetime('now','localtime')),
                    FOREIGN KEY (cliente_id) REFERENCES clientes(id)
                )""");

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS itens_pedido (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    pedido_id   INTEGER NOT NULL,
                    produto_id  INTEGER NOT NULL,
                    quantidade  INTEGER NOT NULL,
                    preco_unit  REAL    NOT NULL,
                    subtotal    REAL    NOT NULL,
                    FOREIGN KEY (pedido_id)  REFERENCES pedidos(id),
                    FOREIGN KEY (produto_id) REFERENCES produtos(id)
                )""");

            // Dados iniciais
            st.executeUpdate("""
                INSERT OR IGNORE INTO usuarios (nome, login, senha, perfil)
                VALUES ('Administrador','admin','admin123','ADMIN')""");

            String[] cats = {"Cervejas","Refrigerantes","Águas","Destilados","Energéticos"};
            for (String c : cats) {
                st.executeUpdate("INSERT OR IGNORE INTO categorias (nome) VALUES ('" + c + "')");
            }
        }
    }

    public static void fechar() {
        try {
            if (instancia != null && !instancia.isClosed()) instancia.close();
        } catch (SQLException ignored) {}
    }
}
