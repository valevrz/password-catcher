package catcher;

import catcher.gui.GameWindow;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameWindow w = new GameWindow(() -> System.exit(0));
            w.setVisible(true);
        });
    }
}
