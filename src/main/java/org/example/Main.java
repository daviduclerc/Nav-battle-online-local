package org.example;

import javafx.application.Application;
import org.example.ui.GameWindow;

/** Ponto de entrada da aplicação. */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        Application.launch(GameWindow.class, args);
    }
}
