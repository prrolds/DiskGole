package com.diskgole.controller;

import com.diskgole.dao.PedidoDAO;
import com.diskgole.model.Pedido;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.List;

public class HistoricoVendasController {

    @FXML private Label         lblFaturamento;
    @FXML private TextField     txtCliente;
    @FXML private DatePicker    dpInicio, dpFim;
    @FXML private TableView<Pedido>            tabelaPedidos;
    @FXML private TableColumn<Pedido,Integer>   colId;
    @FXML private TableColumn<Pedido,String>    colCliente, colDataHora, colPagamento, colTotal;

    private final PedidoDAO dao = new PedidoDAO();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCliente.setCellValueFactory(cd ->
                new SimpleStringProperty(cd.getValue().getNomeCliente()));
        colDataHora.setCellValueFactory(new PropertyValueFactory<>("criadoEm"));
        colPagamento.setCellValueFactory(new PropertyValueFactory<>("formaPagamento"));
        colTotal.setCellValueFactory(cd ->
                new SimpleStringProperty(String.format("R$ %,.2f", cd.getValue().getValorTotal())));

        filtrar();
    }

    @FXML
    private void filtrar() {
        try {
            String cli   = txtCliente != null ? txtCliente.getText() : "";
            String ini   = dpInicio != null && dpInicio.getValue() != null ? dpInicio.getValue().toString() : null;
            String fim   = dpFim    != null && dpFim.getValue()    != null ? dpFim.getValue().toString()    : null;

            List<Pedido> lista = dao.buscar(cli, ini, fim);
            tabelaPedidos.setItems(FXCollections.observableArrayList(lista));

            double fat = dao.faturamentoHoje();
            lblFaturamento.setText(String.format("R$ %,.2f", fat));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void limparFiltro() {
        txtCliente.clear();
        dpInicio.setValue(null);
        dpFim.setValue(null);
        filtrar();
    }
}
