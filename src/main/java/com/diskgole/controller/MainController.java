package com.diskgole.controller;

import com.diskgole.MainApp;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class MainController {

    @FXML private StackPane contentPane;
    @FXML private Button btnPainel, btnVendas, btnEstoque,
                         btnProdutos, btnClientes, btnUsuarios, btnHistorico;

    private final Button[] menuBtns = new Button[7];

    @FXML
    public void initialize() {
        menuBtns[0] = btnPainel;
        menuBtns[1] = btnVendas;
        menuBtns[2] = btnEstoque;
        menuBtns[3] = btnProdutos;
        menuBtns[4] = btnClientes;
        menuBtns[5] = btnUsuarios;
        menuBtns[6] = btnHistorico;
        irPainel();
    }

    @FXML public void irPainel()    { carregar("/com/diskgole/view/Painel.fxml",          0); }
    @FXML public void irVendas()    { carregar("/com/diskgole/view/Vendas.fxml",           1); }
    @FXML public void irEstoque()   { carregar("/com/diskgole/view/Estoque.fxml",          2); }
    @FXML public void irProdutos()  { carregar("/com/diskgole/view/CadastroProdutos.fxml", 3); }
    @FXML public void irClientes()  { carregar("/com/diskgole/view/CadastroClientes.fxml", 4); }
    @FXML public void irUsuarios()  { carregar("/com/diskgole/view/Usuarios.fxml",         5); }
    @FXML public void irHistorico() { carregar("/com/diskgole/view/HistoricoVendas.fxml",  6); }

    private void carregar(String fxml, int btnIdx) {
        try {
            Node page = FXMLLoader.load(getClass().getResource(fxml));

            // Garante que a página preenche todo o espaço disponível
            if (page instanceof VBox vb) {
                VBox.setVgrow(vb, Priority.ALWAYS);
                vb.setMaxWidth(Double.MAX_VALUE);
                vb.setMaxHeight(Double.MAX_VALUE);
            } else if (page instanceof HBox hb) {
                HBox.setHgrow(hb, Priority.ALWAYS);
                hb.setMaxWidth(Double.MAX_VALUE);
                hb.setMaxHeight(Double.MAX_VALUE);
            }

            StackPane.setAlignment(page, javafx.geometry.Pos.TOP_LEFT);
            contentPane.getChildren().setAll(page);

            // Destacar botão ativo na sidebar
            for (int i = 0; i < menuBtns.length; i++) {
                if (menuBtns[i] == null) continue;
                menuBtns[i].getStyleClass().removeAll("menu-btn-active");
                if (i == btnIdx) {
                    menuBtns[i].getStyleClass().add("menu-btn-active");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Erro ao carregar: " + fxml + " — " + e.getMessage());
        }
    }

    @FXML
    private void sair() {
        try { MainApp.irParaLogin(); }
        catch (Exception e) { e.printStackTrace(); }
    }
}
