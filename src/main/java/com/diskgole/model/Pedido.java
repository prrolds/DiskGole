package com.diskgole.model;

import java.util.ArrayList;
import java.util.List;

public class Pedido {
    private int id;
    private Cliente cliente;
    private String formaPagamento;
    private double valorTotal;
    private String status;
    private String criadoEm;
    private List<ItemPedido> itens = new ArrayList<>();

    public Pedido() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente c) { this.cliente = c; }
    public String getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(String f) { this.formaPagamento = f; }
    public double getValorTotal() { return valorTotal; }
    public void setValorTotal(double v) { this.valorTotal = v; }
    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }
    public String getCriadoEm() { return criadoEm; }
    public void setCriadoEm(String c) { this.criadoEm = c; }
    public List<ItemPedido> getItens() { return itens; }
    public void setItens(List<ItemPedido> itens) { this.itens = itens; }

    public void adicionarItem(ItemPedido item) {
        itens.add(item);
        recalcularTotal();
    }

    public void removerItem(ItemPedido item) {
        itens.remove(item);
        recalcularTotal();
    }

    public void recalcularTotal() {
        valorTotal = itens.stream().mapToDouble(ItemPedido::getSubtotal).sum();
    }

    public String getNomeCliente() {
        return cliente != null ? cliente.getNomeRazao() : "";
    }
}
