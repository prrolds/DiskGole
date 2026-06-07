package com.diskgole;

/**
 * Classe de entrada separada — necessária para JavaFX + Maven.
 * O NetBeans/JVM não reconhece diretamente uma classe que estende
 * Application como ponto de entrada. Esta classe resolve isso.
 */
public class Launcher {
    public static void main(String[] args) {
        MainApp.main(args);
    }
}
