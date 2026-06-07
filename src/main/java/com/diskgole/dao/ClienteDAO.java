package com.diskgole.dao;

import com.diskgole.exception.DadosNaoEncontradosException;
import com.diskgole.exception.ValidacaoException;
import com.diskgole.model.Cliente;
import com.diskgole.util.ConexaoBanco;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    public void inserir(Cliente c) throws SQLException {
        validar(c);
        String sql = "INSERT INTO clientes (nome_razao, cpf_cnpj, telefone, endereco_entrega) VALUES (?,?,?,?)";
        try (Connection con = ConexaoBanco.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNomeRazao());
            ps.setString(2, c.getCpfCnpj());
            ps.setString(3, c.getTelefone());
            ps.setString(4, c.getEnderecoEntrega());
            ps.executeUpdate();
        }
    }

    public void atualizar(Cliente c) throws SQLException {
        validar(c);
        String sql = "UPDATE clientes SET nome_razao=?, cpf_cnpj=?, telefone=?, endereco_entrega=?, ativo=? WHERE id=?";
        try (Connection con = ConexaoBanco.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNomeRazao());
            ps.setString(2, c.getCpfCnpj());
            ps.setString(3, c.getTelefone());
            ps.setString(4, c.getEnderecoEntrega());
            ps.setInt(5, c.isAtivo() ? 1 : 0);
            ps.setInt(6, c.getId());
            ps.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM clientes WHERE id=?";
        try (Connection con = ConexaoBanco.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows == 0) throw new DadosNaoEncontradosException("Cliente ID " + id + " não encontrado.");
        }
    }

    public List<Cliente> listar() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM clientes ORDER BY nome_razao";
        try (Connection con = ConexaoBanco.getConexao();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public List<Cliente> buscar(String termo) throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM clientes WHERE nome_razao LIKE ? OR cpf_cnpj LIKE ? ORDER BY nome_razao";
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

    private Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(
            rs.getInt("id"),
            rs.getString("nome_razao"),
            rs.getString("cpf_cnpj"),
            rs.getString("telefone"),
            rs.getString("endereco_entrega"),
            rs.getInt("ativo") == 1
        );
    }

    private void validar(Cliente c) {
        if (c.getNomeRazao() == null || c.getNomeRazao().isBlank())
            throw new ValidacaoException("Nome/Razão Social é obrigatório.");
        if (c.getCpfCnpj() == null || c.getCpfCnpj().isBlank())
            throw new ValidacaoException("CPF/CNPJ é obrigatório.");
        if (c.getTelefone() == null || c.getTelefone().isBlank())
            throw new ValidacaoException("Telefone é obrigatório.");
        if (c.getEnderecoEntrega() == null || c.getEnderecoEntrega().isBlank())
            throw new ValidacaoException("Endereço de entrega é obrigatório.");
    }
}
