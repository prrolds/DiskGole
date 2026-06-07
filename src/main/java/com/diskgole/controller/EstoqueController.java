package com.diskgole.controller;

import com.diskgole.dao.ProdutoDAO;
import com.diskgole.model.Produto;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.util.List;

public class EstoqueController {

    @FXML private TableView<Produto>           tabelaEstoque;
    @FXML private TableColumn<Produto,String>   colCodigo, colNome, colCat, colPreco, colQtd, colStatus;
    @FXML private HBox  alertBanner;
    @FXML private Label lblAlertaMsg;

    private final ProdutoDAO dao = new ProdutoDAO();

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codBarrasSku"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colCat.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getCategoria() != null ? cd.getValue().getCategoria().getNome() : ""));
        colPreco.setCellValueFactory(cd -> new SimpleStringProperty(
                String.format("R$ %.2f", cd.getValue().getPrecoVenda())));
        colQtd.setCellValueFactory(cd -> new SimpleStringProperty(
                String.valueOf(cd.getValue().getQuantidade())));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Colorir linhas com estoque baixo
        tabelaEstoque.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Produto p, boolean empty) {
                super.updateItem(p, empty);
                if (p == null || empty) { setStyle(""); return; }
                if (p.getQuantidade() <= 0)   setStyle("-fx-background-color: #ffcccc;");
                else if (p.getQuantidade() < 10) setStyle("-fx-background-color: #fff3cd;");
                else setStyle("");
            }
        });

        carregarDados();
    }

    private void carregarDados() {
        try {
            List<Produto> lista = dao.listar();
            tabelaEstoque.setItems(FXCollections.observableArrayList(lista));

            long baixos = lista.stream().filter(p -> p.getQuantidade() < 10).count();
            if (baixos > 0) {
                alertBanner.setVisible(true);
                alertBanner.setManaged(true);
                lblAlertaMsg.setText("— " + baixos + " produto(s) com estoque baixo ou zerado!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
