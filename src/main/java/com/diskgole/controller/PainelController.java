package com.diskgole.controller;

import com.diskgole.dao.ClienteDAO;
import com.diskgole.dao.PedidoDAO;
import com.diskgole.dao.ProdutoDAO;
import com.diskgole.model.Produto;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import java.util.List;

public class PainelController {

    @FXML private Label lblTotalProdutos;
    @FXML private Label lblTotalClientes;
    @FXML private Label lblVendasHoje;
    @FXML private Label lblFaturamentoHoje;
    @FXML private HBox  alertBanner;
    @FXML private Label lblAlertaMsg;

    @FXML
    public void initialize() {
        carregarDados();
    }

    private void carregarDados() {
        try {
            ProdutoDAO produtoDAO = new ProdutoDAO();
            ClienteDAO clienteDAO = new ClienteDAO();
            PedidoDAO  pedidoDAO  = new PedidoDAO();

            List<Produto> produtos = produtoDAO.listar();
            lblTotalProdutos.setText(String.valueOf(produtos.size()));
            lblTotalClientes.setText(String.valueOf(clienteDAO.listar().size()));
            lblVendasHoje.setText(String.valueOf(pedidoDAO.vendasHoje()));
            lblFaturamentoHoje.setText(String.format("R$ %,.2f", pedidoDAO.faturamentoHoje()));

            // Alerta estoque baixo
            long baixos = produtos.stream().filter(p -> p.getQuantidade() < 10).count();
            if (baixos > 0) {
                alertBanner.setVisible(true);
                alertBanner.setManaged(true);
                lblAlertaMsg.setText("— " + baixos + " produto(s) com estoque baixo ou zerado!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void navegar(String fxml) {
        try {
            Node page = FXMLLoader.load(getClass().getResource("/com/diskgole/view/" + fxml));
            StackPane content = (StackPane) alertBanner.getScene().lookup("#contentPane");
            if (content != null) content.getChildren().setAll(page);
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML private void irVendas()    { navegar("Vendas.fxml"); }
    @FXML private void irProdutos()  { navegar("CadastroProdutos.fxml"); }
    @FXML private void irHistorico() { navegar("HistoricoVendas.fxml"); }
}
