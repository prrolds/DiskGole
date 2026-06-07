package com.diskgole.controller;

import com.diskgole.dao.CategoriaDAO;
import com.diskgole.dao.ProdutoDAO;
import com.diskgole.exception.ValidacaoException;
import com.diskgole.model.Categoria;
import com.diskgole.model.Produto;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.util.List;

public class CadastroProdutosController {

    @FXML private TextField          txtNome, txtPreco, txtQtd, txtCodigo, txtBusca;
    @FXML private ComboBox<Categoria> cbCategoria;
    @FXML private Label              lblMsg;
    @FXML private TableView<Produto>           tabelaProdutos;
    @FXML private TableColumn<Produto,Integer>  colId;
    @FXML private TableColumn<Produto,String>   colNome, colCat, colPreco, colQtd, colCodigo, colStatus;

    private final ProdutoDAO  produtoDAO  = new ProdutoDAO();
    private final CategoriaDAO catDAO     = new CategoriaDAO();
    private Produto produtoSelecionado = null;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colPreco.setCellValueFactory(new PropertyValueFactory<>("precoVenda"));
        colQtd.setCellValueFactory(new PropertyValueFactory<>("quantidade"));
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codBarrasSku"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Categoria como string na tabela
        colCat.setCellValueFactory(cd -> {
            Categoria c = cd.getValue().getCategoria();
            return new javafx.beans.property.SimpleStringProperty(c != null ? c.getNome() : "");
        });

        // Preço formatado
        colPreco.setCellValueFactory(cd ->
            new javafx.beans.property.SimpleStringProperty(
                String.format("R$ %.2f", cd.getValue().getPrecoVenda())));

        cbCategoria.setConverter(new StringConverter<>() {
            public String toString(Categoria c) { return c == null ? "" : c.getNome(); }
            public Categoria fromString(String s) { return null; }
        });

        tabelaProdutos.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) { produtoSelecionado = sel; preencherForm(sel); }
        });

        carregarCategorias();
        listar();
    }

    private void carregarCategorias() {
        try { cbCategoria.setItems(FXCollections.observableArrayList(catDAO.listar())); }
        catch (Exception e) { erro(e.getMessage()); }
    }

    @FXML
    private void salvar() {
        try {
            Produto p = new Produto();
            p.setNome(txtNome.getText().trim());
            p.setCategoria(cbCategoria.getValue());
            p.setPrecoVenda(Double.parseDouble(txtPreco.getText().replace(",", ".").trim()));
            p.setQuantidade(Integer.parseInt(txtQtd.getText().trim()));
            p.setCodBarrasSku(txtCodigo.getText().trim());
            p.setAtivo(true);

            if (produtoSelecionado != null) {
                p.setId(produtoSelecionado.getId());
                produtoDAO.atualizar(p);
                sucesso("Produto atualizado com sucesso!");
            } else {
                produtoDAO.inserir(p);
                sucesso("Produto cadastrado com sucesso!");
            }
            limpar();
            listar();
        } catch (NumberFormatException e) {
            erro("Preço e quantidade devem ser numéricos.");
        } catch (ValidacaoException ve) {
            erro(ve.getMessage());
        } catch (Exception e) {
            erro("Erro: " + (e.getMessage() != null && e.getMessage().contains("UNIQUE") ?
                    "Código de barras/SKU já existe." : e.getMessage()));
        }
    }

    @FXML private void alterar() {
        Produto sel = tabelaProdutos.getSelectionModel().getSelectedItem();
        if (sel == null) { erro("Selecione um produto na tabela."); return; }
        produtoSelecionado = sel;
        preencherForm(sel);
        sucesso("Edite os campos e clique em CADASTRAR PRODUTO.");
    }

    @FXML private void excluir() {
        Produto sel = tabelaProdutos.getSelectionModel().getSelectedItem();
        if (sel == null) { erro("Selecione um produto para excluir."); return; }
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "Excluir produto '" + sel.getNome() + "'?", ButtonType.YES, ButtonType.NO);
        alerta.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                try { produtoDAO.excluir(sel.getId()); sucesso("Produto excluído."); listar(); }
                catch (Exception e) { erro("Não foi possível excluir: " + e.getMessage()); }
            }
        });
    }

    @FXML private void buscar() {
        try { tabelaProdutos.setItems(FXCollections.observableArrayList(produtoDAO.buscar(txtBusca.getText()))); }
        catch (Exception e) { erro(e.getMessage()); }
    }

    @FXML public void listar() {
        try { tabelaProdutos.setItems(FXCollections.observableArrayList(produtoDAO.listar())); }
        catch (Exception e) { erro(e.getMessage()); }
    }

    @FXML private void limpar() {
        txtNome.clear(); txtPreco.clear(); txtQtd.clear(); txtCodigo.clear();
        cbCategoria.getSelectionModel().clearSelection();
        produtoSelecionado = null;
        lblMsg.setText("");
    }

    private void preencherForm(Produto p) {
        txtNome.setText(p.getNome());
        txtPreco.setText(String.format("%.2f", p.getPrecoVenda()));
        txtQtd.setText(String.valueOf(p.getQuantidade()));
        txtCodigo.setText(p.getCodBarrasSku());
        cbCategoria.setValue(p.getCategoria());
    }

    private void sucesso(String m) { lblMsg.setStyle("-fx-text-fill: #9c27b0; -fx-font-size: 12px;"); lblMsg.setText(m); }
    private void erro(String m)    { lblMsg.setStyle("-fx-text-fill: #ff6b6b; -fx-font-size: 12px;"); lblMsg.setText(m); }
}
