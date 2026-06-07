package com.diskgole.model;

public class Cliente {
    private int id;
    private String nomeRazao;
    private String cpfCnpj;
    private String telefone;
    private String enderecoEntrega;
    private boolean ativo;

    public Cliente() {}
    public Cliente(int id, String nomeRazao, String cpfCnpj, String telefone, String enderecoEntrega, boolean ativo) {
        this.id = id; this.nomeRazao = nomeRazao; this.cpfCnpj = cpfCnpj;
        this.telefone = telefone; this.enderecoEntrega = enderecoEntrega; this.ativo = ativo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNomeRazao() { return nomeRazao; }
    public void setNomeRazao(String nomeRazao) { this.nomeRazao = nomeRazao; }
    public String getCpfCnpj() { return cpfCnpj; }
    public void setCpfCnpj(String cpfCnpj) { this.cpfCnpj = cpfCnpj; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getEnderecoEntrega() { return enderecoEntrega; }
    public void setEnderecoEntrega(String e) { this.enderecoEntrega = e; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    @Override public String toString() { return nomeRazao + " - " + cpfCnpj; }
}
