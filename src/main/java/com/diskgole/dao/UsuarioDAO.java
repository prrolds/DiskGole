package com.diskgole.dao;

import com.diskgole.exception.ValidacaoException;
import com.diskgole.model.Usuario;
import com.diskgole.util.ConexaoBanco;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public Usuario autenticar(String login, String senha) throws SQLException {
        String sql = "SELECT * FROM usuarios WHERE login=? AND senha=? AND ativo=1";
        try (Connection con = ConexaoBanco.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, senha);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public void inserir(Usuario u) throws SQLException {
        validar(u);
        String sql = "INSERT INTO usuarios (nome, login, senha, perfil) VALUES (?,?,?,?)";
        try (Connection con = ConexaoBanco.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNome()); ps.setString(2, u.getLogin());
            ps.setString(3, u.getSenha()); ps.setString(4, u.getPerfil());
            ps.executeUpdate();
        }
    }

    public void atualizar(Usuario u) throws SQLException {
        validar(u);
        String sql = "UPDATE usuarios SET nome=?, login=?, senha=?, perfil=?, ativo=? WHERE id=?";
        try (Connection con = ConexaoBanco.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNome()); ps.setString(2, u.getLogin());
            ps.setString(3, u.getSenha()); ps.setString(4, u.getPerfil());
            ps.setInt(5, u.isAtivo() ? 1 : 0); ps.setInt(6, u.getId());
            ps.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM usuarios WHERE id=?";
        try (Connection con = ConexaoBanco.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Usuario> listar() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        try (Connection con = ConexaoBanco.getConexao();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM usuarios ORDER BY nome")) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public List<Usuario> buscar(String termo) throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios WHERE nome LIKE ? OR login LIKE ? ORDER BY nome";
        try (Connection con = ConexaoBanco.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String like = "%" + termo + "%";
            ps.setString(1, like); ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public int contar() throws SQLException {
        try (Connection con = ConexaoBanco.getConexao();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM usuarios WHERE ativo=1")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(rs.getInt("id"), rs.getString("nome"), rs.getString("login"),
                rs.getString("senha"), rs.getString("perfil"), rs.getInt("ativo") == 1);
    }

    private void validar(Usuario u) {
        if (u.getNome() == null || u.getNome().isBlank()) throw new ValidacaoException("Nome é obrigatório.");
        if (u.getLogin() == null || u.getLogin().isBlank()) throw new ValidacaoException("Login é obrigatório.");
        if (u.getSenha() == null || u.getSenha().isBlank()) throw new ValidacaoException("Senha é obrigatória.");
    }
}
