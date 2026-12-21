package catcher.gui;

import javax.swing.JPanel;
import java.awt.Color;

/** Startseite: Titel und drei Buttons – Regeln, Spiel starten, Spiel beenden. */
public class MainMenuPanel extends JPanel {

    MainMenuPanel(Navigator nav) {
        setLayout(new java.awt.GridBagLayout());
        setBackground(Color.WHITE);

        JPanel col = UiStyle.column();
        col.add(UiStyle.label("Passwort Catcher", UiStyle.title(40), UiStyle.BLACK));
        col.add(UiStyle.gap(10));
        col.add(UiStyle.divider());
        col.add(UiStyle.gap(14));
        col.add(UiStyle.label("Fange sichere Passwörter – weiche den schwachen aus!",
                UiStyle.text(14), UiStyle.MUTED));
        col.add(UiStyle.gap(40));
        col.add(UiStyle.buttonRow(
                new UiStyle.StyledButton("Regeln", nav::showRules),
                new UiStyle.StyledButton("Spiel starten", nav::showDifficultySelection),
                new UiStyle.StyledButton("Spiel beenden", nav::returnToCollection)));
        add(col);
    }
}
