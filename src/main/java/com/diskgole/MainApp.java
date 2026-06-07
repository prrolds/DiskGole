package com.diskgole;

import com.diskgole.util.ConexaoBanco;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        // Inicializa banco na abertura
        ConexaoBanco.getConexao();
        irParaLogin();
    }

    public static void irParaLogin() throws Exception {
        Parent root = FXMLLoader.load(MainApp.class.getResource("/com/diskgole/view/Login.fxml"));
        Scene scene = new Scene(root, 800, 600);
        primaryStage.setTitle("Disk'Gole Distribuidora — Login");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    public static void irParaMain() throws Exception {
        Parent root = FXMLLoader.load(MainApp.class.getResource("/com/diskgole/view/Main.fxml"));
        Scene scene = new Scene(root, 1200, 750);
        primaryStage.setTitle("Disk'Gole Distribuidora — Sistema de Gerenciamento");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    public static Stage getPrimaryStage() { return primaryStage; }

    @Override
    public void stop() { ConexaoBanco.fechar(); }

    public static void main(String[] args) { launch(args); }
}
