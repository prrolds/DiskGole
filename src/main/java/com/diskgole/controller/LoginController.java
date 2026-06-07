package com.diskgole.controller;

import com.diskgole.MainApp;
import com.diskgole.dao.UsuarioDAO;
import com.diskgole.model.Usuario;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField     txtLogin;
    @FXML private PasswordField txtSenha;
    @FXML private Label         lblErro;

    private final UsuarioDAO dao = new UsuarioDAO();

    @FXML
    private void fazerLogin() {
        lblErro.setText("");
        String login = txtLogin.getText().trim();
        String senha = txtSenha.getText().trim();

        if (login.isEmpty() || senha.isEmpty()) {
            lblErro.setText("Preencha usuário e senha.");
            return;
        }

        try {
            Usuario u = dao.autenticar(login, senha);
            if (u != null) {
                MainApp.irParaMain();
            } else {
                lblErro.setText("Usuário ou senha inválidos.");
            }
        } catch (Exception e) {
            lblErro.setText("Erro ao conectar: " + e.getMessage());
        }
    }

    @FXML
    private void abrirCadastro() {
        // Para simplificar, cria usuário admin se não existir
        lblErro.setText("Use admin / admin123 para o primeiro acesso.");
    }
}
