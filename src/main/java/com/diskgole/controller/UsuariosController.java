package com.diskgole.controller;

import com.diskgole.exception.ValidacaoException;
import com.diskgole.model.Usuario;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Tela de usuários - dados em COLEÇÃO (sem banco de dados).
 * Demonstra: ArrayList, busca, CRUD em memória.
 */
public class UsuariosController {

    @FXML private TextField    txtNome, txtLogin, txtBusca;
    @FXML private PasswordField txtSenha;
    @FXML private ComboBox<String> cbPerfil;
    @FXML private Label        lblMsg;

    @FXML private TableView<Usuario>            tabelaUsuarios;
    @FXML private TableColumn<Usuario,Integer>  colId;
    @FXML private TableColumn<Usuario,String>   colNome, colLogin, colPerfil;
    @FXML private TableColumn<Usuario,Boolean>  colAtivo;

    // ---- COLEÇÃO em memória ----
    private static final List<Usuario>    colecao  = new ArrayList<>();
    private static final AtomicInteger    contador = new AtomicInteger(1);
    private final ObservableList<Usuario> exibidos = FXCollections.observableArrayList();

    private Usuario selecionado = null;

    static {
        // Carrega com o admin padrão para não ficar vazio
        colecao.add(new Usuario(contador.getAndIncrement(), "Administrador", "admin", "admin123", "ADMIN", true));
    }

    @FXML
    public void initialize() {
        cbPerfil.setItems(FXCollections.observableArrayList("ADMIN", "OPERADOR", "GERENTE"));
        cbPerfil.setValue("OPERADOR");

        colId.setCellValueFactory(cd -> new SimpleIntegerProperty(cd.getValue().getId()).asObject());
        colNome.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getNome()));
        colLogin.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getLogin()));
        colPerfil.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getPerfil()));
        colAtivo.setCellValueFactory(cd -> new SimpleBooleanProperty(cd.getValue().isAtivo()).asObject());

        // Coluna ativo como "Sim/Não"
        TableColumn<Usuario, String> colAtivoStr = new TableColumn<>("ATIVO");
        colAtivoStr.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().isAtivo() ? "Sim" : "Não"));

        tabelaUsuarios.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) { selecionado = sel; preencherForm(sel); }
        });

        tabelaUsuarios.setItems(exibidos);
        listar();
    }

    @FXML
    private void adicionar() {
        try {
            validarCampos();
            // Verifica login duplicado
            boolean loginExiste = colecao.stream()
                    .anyMatch(u -> u.getLogin().equalsIgnoreCase(txtLogin.getText().trim())
                            && (selecionado == null || u.getId() != selecionado.getId()));
            if (loginExiste) throw new ValidacaoException("Login '" + txtLogin.getText().trim() + "' já está em uso.");

            if (selecionado != null) {
                // Alterar na coleção
                selecionado.setNome(txtNome.getText().trim());
                selecionado.setLogin(txtLogin.getText().trim());
                selecionado.setSenha(txtSenha.getText().trim());
                selecionado.setPerfil(cbPerfil.getValue());
                sucesso("Usuário '" + selecionado.getNome() + "' atualizado na coleção.");
            } else {
                Usuario novo = new Usuario(
                        contador.getAndIncrement(),
                        txtNome.getText().trim(),
                        txtLogin.getText().trim(),
                        txtSenha.getText().trim(),
                        cbPerfil.getValue(),
                        true
                );
                colecao.add(novo);
                sucesso("Usuário '" + novo.getNome() + "' adicionado à coleção.");
            }
            limpar();
            listar();
        } catch (ValidacaoException ve) {
            erro(ve.getMessage());
        }
    }

    @FXML
    private void alterar() {
        Usuario sel = tabelaUsuarios.getSelectionModel().getSelectedItem();
        if (sel == null) { erro("Selecione um usuário na tabela."); return; }
        selecionado = sel;
        preencherForm(sel);
        sucesso("Edite os campos e clique em ADICIONAR para salvar.");
    }

    @FXML
    private void excluir() {
        Usuario sel = tabelaUsuarios.getSelectionModel().getSelectedItem();
        if (sel == null) { erro("Selecione um usuário para excluir."); return; }
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "Excluir usuário '" + sel.getNome() + "' da coleção?", ButtonType.YES, ButtonType.NO);
        alerta.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                colecao.removeIf(u -> u.getId() == sel.getId());
                sucesso("Usuário excluído da coleção.");
                listar();
            }
        });
    }

    @FXML
    private void buscar() {
        String termo = txtBusca.getText().trim().toLowerCase();
        List<Usuario> filtrado = colecao.stream()
                .filter(u -> u.getNome().toLowerCase().contains(termo)
                        || u.getLogin().toLowerCase().contains(termo))
                .collect(Collectors.toList());
        exibidos.setAll(filtrado);
        lblMsg.setText("Encontrados: " + filtrado.size() + " usuário(s).");
    }

    @FXML
    public void listar() {
        exibidos.setAll(colecao);
        lblMsg.setText("Total na coleção: " + colecao.size() + " usuário(s). (dados em memória — não persistidos)");
    }

    @FXML
    private void limpar() {
        txtNome.clear(); txtLogin.clear(); txtSenha.clear();
        cbPerfil.setValue("OPERADOR");
        selecionado = null;
    }

    private void preencherForm(Usuario u) {
        txtNome.setText(u.getNome());
        txtLogin.setText(u.getLogin());
        txtSenha.setText(u.getSenha());
        cbPerfil.setValue(u.getPerfil());
    }

    private void validarCampos() {
        if (txtNome.getText().isBlank())  throw new ValidacaoException("Nome é obrigatório.");
        if (txtLogin.getText().isBlank()) throw new ValidacaoException("Login é obrigatório.");
        if (txtSenha.getText().isBlank()) throw new ValidacaoException("Senha é obrigatória.");
        if (cbPerfil.getValue() == null)  throw new ValidacaoException("Selecione um perfil.");
    }

    private void sucesso(String m) { lblMsg.setStyle("-fx-text-fill: #4caf50; -fx-font-size: 12px;"); lblMsg.setText(m); }
    private void erro(String m)    { lblMsg.setStyle("-fx-text-fill: #ff6b6b; -fx-font-size: 12px;"); lblMsg.setText(m); }
}
