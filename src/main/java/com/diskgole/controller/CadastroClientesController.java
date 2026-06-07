package com.diskgole.controller;

import com.diskgole.dao.ClienteDAO;
import com.diskgole.exception.ValidacaoException;
import com.diskgole.model.Cliente;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class CadastroClientesController {

    @FXML private TextField  txtNome, txtCpfCnpj, txtTelefone, txtEndereco, txtBusca;
    @FXML private Label      lblMsg;
    @FXML private TableView<Cliente>          tabelaClientes;
    @FXML private TableColumn<Cliente,Integer> colId;
    @FXML private TableColumn<Cliente,String>  colNome, colCpfCnpj, colTelefone, colEndereco;

    private final ClienteDAO dao = new ClienteDAO();
    private Cliente clienteSelecionado = null;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nomeRazao"));
        colCpfCnpj.setCellValueFactory(new PropertyValueFactory<>("cpfCnpj"));
        colTelefone.setCellValueFactory(new PropertyValueFactory<>("telefone"));
        colEndereco.setCellValueFactory(new PropertyValueFactory<>("enderecoEntrega"));

        tabelaClientes.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) { clienteSelecionado = sel; preencherForm(sel); }
        });
        listar();
    }

    @FXML
    private void salvar() {
        try {
            Cliente c = new Cliente();
            c.setNomeRazao(txtNome.getText().trim());
            c.setCpfCnpj(txtCpfCnpj.getText().trim());
            c.setTelefone(txtTelefone.getText().trim());
            c.setEnderecoEntrega(txtEndereco.getText().trim());
            c.setAtivo(true);

            if (clienteSelecionado != null) {
                c.setId(clienteSelecionado.getId());
                dao.atualizar(c);
                sucesso("Cliente atualizado com sucesso!");
            } else {
                dao.inserir(c);
                sucesso("Cliente cadastrado com sucesso!");
            }
            limpar();
            listar();
        } catch (ValidacaoException ve) {
            erro(ve.getMessage());
        } catch (Exception e) {
            erro("Erro: " + (e.getMessage().contains("UNIQUE") ? "CPF/CNPJ já cadastrado." : e.getMessage()));
        }
    }

    @FXML
    private void alterar() {
        Cliente sel = tabelaClientes.getSelectionModel().getSelectedItem();
        if (sel == null) { erro("Selecione um cliente na tabela."); return; }
        clienteSelecionado = sel;
        preencherForm(sel);
        sucesso("Edite os campos e clique em SALVAR CLIENTE.");
    }

    @FXML
    private void excluir() {
        Cliente sel = tabelaClientes.getSelectionModel().getSelectedItem();
        if (sel == null) { erro("Selecione um cliente para excluir."); return; }
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, "Excluir cliente '" + sel.getNomeRazao() + "'?",
                ButtonType.YES, ButtonType.NO);
        alerta.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                try { dao.excluir(sel.getId()); sucesso("Cliente excluído."); listar(); }
                catch (Exception e) { erro("Não foi possível excluir: " + e.getMessage()); }
            }
        });
    }

    @FXML
    private void buscar() {
        try {
            List<Cliente> lista = dao.buscar(txtBusca.getText().trim());
            tabelaClientes.setItems(FXCollections.observableArrayList(lista));
        } catch (Exception e) { erro(e.getMessage()); }
    }

    @FXML
    public void listar() {
        try {
            tabelaClientes.setItems(FXCollections.observableArrayList(dao.listar()));
        } catch (Exception e) { erro(e.getMessage()); }
    }

    @FXML
    private void limpar() {
        txtNome.clear(); txtCpfCnpj.clear(); txtTelefone.clear(); txtEndereco.clear();
        clienteSelecionado = null;
        lblMsg.setText("");
    }

    private void preencherForm(Cliente c) {
        txtNome.setText(c.getNomeRazao());
        txtCpfCnpj.setText(c.getCpfCnpj());
        txtTelefone.setText(c.getTelefone());
        txtEndereco.setText(c.getEnderecoEntrega());
    }

    private void sucesso(String msg) { lblMsg.setStyle("-fx-text-fill: #4caf50; -fx-font-size: 12px;"); lblMsg.setText(msg); }
    private void erro(String msg)    { lblMsg.setStyle("-fx-text-fill: #ff6b6b; -fx-font-size: 12px;"); lblMsg.setText(msg); }
}
