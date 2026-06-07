package com.diskgole.dao;

import com.diskgole.model.*;
import com.diskgole.util.ConexaoBanco;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO {

    private final ProdutoDAO produtoDAO = new ProdutoDAO();

    public void inserir(Pedido pedido) throws SQLException {
        Connection con = ConexaoBanco.getConexao();
        try {
            con.setAutoCommit(false);

            // Insere o pedido
            String sqlPedido = "INSERT INTO pedidos (cliente_id, forma_pagamento, valor_total, status) VALUES (?,?,?,?)";
            int pedidoId;
            try (PreparedStatement ps = con.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, pedido.getCliente().getId());
                ps.setString(2, pedido.getFormaPagamento());
                ps.setDouble(3, pedido.getValorTotal());
                ps.setString(4, "FINALIZADO");
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    pedidoId = rs.getInt(1);
                }
            }

            // Insere itens e atualiza estoque
            String sqlItem = "INSERT INTO itens_pedido (pedido_id, produto_id, quantidade, preco_unit, subtotal) VALUES (?,?,?,?,?)";
            for (ItemPedido item : pedido.getItens()) {
                try (PreparedStatement ps = con.prepareStatement(sqlItem)) {
                    ps.setInt(1, pedidoId);
                    ps.setInt(2, item.getProduto().getId());
                    ps.setInt(3, item.getQuantidade());
                    ps.setDouble(4, item.getPrecoUnit());
                    ps.setDouble(5, item.getSubtotal());
                    ps.executeUpdate();
                }
                produtoDAO.atualizarEstoque(item.getProduto().getId(), item.getQuantidade());
            }

            con.commit();
        } catch (Exception e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }

    public List<Pedido> listar() throws SQLException {
        return buscarPor(null, null, null);
    }

    public List<Pedido> buscar(String cliente, String dataInicio, String dataFim) throws SQLException {
        return buscarPor(cliente, dataInicio, dataFim);
    }

    private List<Pedido> buscarPor(String cliente, String dataInicio, String dataFim) throws SQLException {
        List<Pedido> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT p.id, p.forma_pagamento, p.valor_total, p.status, p.criado_em,
                   c.id as cli_id, c.nome_razao, c.cpf_cnpj, c.telefone, c.endereco_entrega, c.ativo
            FROM pedidos p
            JOIN clientes c ON p.cliente_id = c.id
            WHERE 1=1
            """);

        List<Object> params = new ArrayList<>();
        if (cliente != null && !cliente.isBlank()) {
            sql.append(" AND c.nome_razao LIKE ?");
            params.add("%" + cliente + "%");
        }
        if (dataInicio != null && !dataInicio.isBlank()) {
            sql.append(" AND DATE(p.criado_em) >= ?");
            params.add(dataInicio);
        }
        if (dataFim != null && !dataFim.isBlank()) {
            sql.append(" AND DATE(p.criado_em) <= ?");
            params.add(dataFim);
        }
        sql.append(" ORDER BY p.criado_em DESC");

        try (Connection con = ConexaoBanco.getConexao();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pedido ped = new Pedido();
                    ped.setId(rs.getInt("id"));
                    ped.setFormaPagamento(rs.getString("forma_pagamento"));
                    ped.setValorTotal(rs.getDouble("valor_total"));
                    ped.setStatus(rs.getString("status"));
                    ped.setCriadoEm(rs.getString("criado_em"));
                    Cliente c = new Cliente(rs.getInt("cli_id"), rs.getString("nome_razao"),
                        rs.getString("cpf_cnpj"), rs.getString("telefone"),
                        rs.getString("endereco_entrega"), rs.getInt("ativo") == 1);
                    ped.setCliente(c);
                    lista.add(ped);
                }
            }
        }
        return lista;
    }

    public double faturamentoHoje() throws SQLException {
        String sql = "SELECT COALESCE(SUM(valor_total),0) FROM pedidos WHERE DATE(criado_em) = DATE('now','localtime')";
        try (Connection con = ConexaoBanco.getConexao();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getDouble(1) : 0;
        }
    }

    public int vendasHoje() throws SQLException {
        String sql = "SELECT COUNT(*) FROM pedidos WHERE DATE(criado_em) = DATE('now','localtime')";
        try (Connection con = ConexaoBanco.getConexao();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
