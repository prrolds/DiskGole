package com.diskgole.dao;

import com.diskgole.exception.ValidacaoException;
import com.diskgole.model.Categoria;
import com.diskgole.model.Produto;
import com.diskgole.util.ConexaoBanco;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    public void inserir(Produto p) throws SQLException {
        validar(p);
        String sql = "INSERT INTO produtos (nome, categoria_id, preco_venda, quantidade, cod_barras_sku) VALUES (?,?,?,?,?)";
        try (Connection con = ConexaoBanco.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNome());
            ps.setInt(2, p.getCategoria().getId());
            ps.setDouble(3, p.getPrecoVenda());
            ps.setInt(4, p.getQuantidade());
            ps.setString(5, p.getCodBarrasSku());
            ps.executeUpdate();
        }
    }

    public void atualizar(Produto p) throws SQLException {
        validar(p);
        String sql = "UPDATE produtos SET nome=?, categoria_id=?, preco_venda=?, quantidade=?, cod_barras_sku=?, ativo=? WHERE id=?";
        try (Connection con = ConexaoBanco.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNome());
            ps.setInt(2, p.getCategoria().getId());
            ps.setDouble(3, p.getPrecoVenda());
            ps.setInt(4, p.getQuantidade());
            ps.setString(5, p.getCodBarrasSku());
            ps.setInt(6, p.isAtivo() ? 1 : 0);
            ps.setInt(7, p.getId());
            ps.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM produtos WHERE id=?";
        try (Connection con = ConexaoBanco.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Produto> listar() throws SQLException {
        return buscarPor("SELECT p.*, c.nome as cat_nome, c.descricao as cat_desc FROM produtos p " +
                         "JOIN categorias c ON p.categoria_id = c.id ORDER BY p.nome", null);
    }

    public List<Produto> buscar(String termo) throws SQLException {
        String sql = "SELECT p.*, c.nome as cat_nome, c.descricao as cat_desc FROM produtos p " +
                     "JOIN categorias c ON p.categoria_id = c.id " +
                     "WHERE p.nome LIKE ? OR p.cod_barras_sku LIKE ? OR c.nome LIKE ? ORDER BY p.nome";
        return buscarPor(sql, termo);
    }

    private List<Produto> buscarPor(String sql, String termo) throws SQLException {
        List<Produto> lista = new ArrayList<>();
        try (Connection con = ConexaoBanco.getConexao()) {
            if (termo == null) {
                try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                    while (rs.next()) lista.add(mapear(rs));
                }
            } else {
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    String like = "%" + termo + "%";
                    ps.setString(1, like); ps.setString(2, like); ps.setString(3, like);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) lista.add(mapear(rs));
                    }
                }
            }
        }
        return lista;
    }

    public void atualizarEstoque(int produtoId, int quantidade) throws SQLException {
        String sql = "UPDATE produtos SET quantidade = quantidade - ? WHERE id = ? AND quantidade >= ?";
        try (Connection con = ConexaoBanco.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, quantidade);
            ps.setInt(2, produtoId);
            ps.setInt(3, quantidade);
            int rows = ps.executeUpdate();
            if (rows == 0) throw new ValidacaoException("Estoque insuficiente para o produto ID " + produtoId);
        }
    }

    private Produto mapear(ResultSet rs) throws SQLException {
        Categoria cat = new Categoria(rs.getInt("categoria_id"), rs.getString("cat_nome"), rs.getString("cat_desc"));
        return new Produto(
            rs.getInt("id"), rs.getString("nome"), cat,
            rs.getDouble("preco_venda"), rs.getInt("quantidade"),
            rs.getString("cod_barras_sku"), rs.getInt("ativo") == 1
        );
    }

    private void validar(Produto p) {
        if (p.getNome() == null || p.getNome().isBlank())
            throw new ValidacaoException("Nome do produto é obrigatório.");
        if (p.getCategoria() == null)
            throw new ValidacaoException("Categoria é obrigatória.");
        if (p.getPrecoVenda() <= 0)
            throw new ValidacaoException("Preço de venda deve ser maior que zero.");
        if (p.getQuantidade() < 0)
            throw new ValidacaoException("Quantidade não pode ser negativa.");
        if (p.getCodBarrasSku() == null || p.getCodBarrasSku().isBlank())
            throw new ValidacaoException("Código de barras/SKU é obrigatório.");
    }
}
