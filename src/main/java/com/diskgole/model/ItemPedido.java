package com.diskgole.model;

public class ItemPedido {
    private int id;
    private Produto produto;
    private int quantidade;
    private double precoUnit;
    private double subtotal;

    public ItemPedido() {}
    public ItemPedido(Produto produto, int quantidade) {
        this.produto = produto;
        this.quantidade = quantidade;
        this.precoUnit = produto.getPrecoVenda();
        this.subtotal = precoUnit * quantidade;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Produto getProduto() { return produto; }
    public void setProduto(Produto p) { this.produto = p; }
    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int q) { this.quantidade = q; subtotal = precoUnit * q; }
    public double getPrecoUnit() { return precoUnit; }
    public void setPrecoUnit(double p) { this.precoUnit = p; }
    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double s) { this.subtotal = s; }

    public String getNomeProduto() { return produto != null ? produto.getNome() : ""; }
}
