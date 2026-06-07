package com.diskgole.model;

public class Produto {
    private int id;
    private String nome;
    private Categoria categoria;
    private double precoVenda;
    private int quantidade;
    private String codBarrasSku;
    private boolean ativo;

    public Produto() {}
    public Produto(int id, String nome, Categoria categoria, double precoVenda,
                   int quantidade, String codBarrasSku, boolean ativo) {
        this.id = id; this.nome = nome; this.categoria = categoria;
        this.precoVenda = precoVenda; this.quantidade = quantidade;
        this.codBarrasSku = codBarrasSku; this.ativo = ativo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria c) { this.categoria = c; }
    public double getPrecoVenda() { return precoVenda; }
    public void setPrecoVenda(double p) { this.precoVenda = p; }
    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int q) { this.quantidade = q; }
    public String getCodBarrasSku() { return codBarrasSku; }
    public void setCodBarrasSku(String c) { this.codBarrasSku = c; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    /** Status de estoque para exibição na tabela */
    public String getStatus() {
        if (quantidade <= 0) return "SEM ESTOQUE";
        if (quantidade < 10) return "ESTOQUE BAIXO";
        return "OK";
    }

    @Override public String toString() { return nome; }
}
