package com.diskgole.dao;

import com.diskgole.exception.ValidacaoException;
import com.diskgole.model.Categoria;
import com.diskgole.util.ConexaoBanco;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO {

    public void inserir(Categoria c) throws SQLException {
        if (c.getNome() == null || c.getNome().isBlank())
            throw new ValidacaoException("Nome da categoria é obrigatório.");
        String sql = "INSERT INTO categorias (nome, descricao) VALUES (?,?)";
        try (Connection con = ConexaoBanco.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNome());
            ps.setString(2, c.getDescricao());
            ps.executeUpdate();
        }
    }

    public void atualizar(Categoria c) throws SQLException {
        String sql = "UPDATE categorias SET nome=?, descricao=? WHERE id=?";
        try (Connection con = ConexaoBanco.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNome());
            ps.setString(2, c.getDescricao());
            ps.setInt(3, c.getId());
            ps.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM categorias WHERE id=?";
        try (Connection con = ConexaoBanco.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Categoria> listar() throws SQLException {
        List<Categoria> lista = new ArrayList<>();
        String sql = "SELECT * FROM categorias ORDER BY nome";
        try (Connection con = ConexaoBanco.getConexao();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                lista.add(new Categoria(rs.getInt("id"), rs.getString("nome"), rs.getString("descricao")));
        }
        return lista;
    }

    public List<Categoria> buscar(String termo) throws SQLException {
        List<Categoria> lista = new ArrayList<>();
        String sql = "SELECT * FROM categorias WHERE nome LIKE ? ORDER BY nome";
        try (Connection con = ConexaoBanco.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + termo + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    lista.add(new Categoria(rs.getInt("id"), rs.getString("nome"), rs.getString("descricao")));
            }
        }
        return lista;
    }
}
