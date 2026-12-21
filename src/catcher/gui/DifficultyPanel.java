package catcher.gui;

import catcher.logic.DifficultyLevel;

import javax.swing.JPanel;
import java.awt.*;

/** Auswahl des Schwierigkeitsgrads */
public class DifficultyPanel extends JPanel {

    DifficultyPanel(Navigator nav) {
        setLayout(new GridBagLayout());
        setBackground(Color.WHITE);

        JPanel col = UiStyle.column();
        col.add(UiStyle.label("Schwierigkeit", UiStyle.title(36), UiStyle.BLACK));
        col.add(UiStyle.gap(10));
        col.add(UiStyle.divider());
        col.add(UiStyle.gap(14));
        col.add(UiStyle.label("Wähle deinen Schwierigkeitsgrad", UiStyle.text(14), UiStyle.MUTED));
        col.add(UiStyle.gap(40));
        col.add(UiStyle.buttonRow(
                new UiStyle.StyledButton("Leicht", () -> nav.showGame(DifficultyLevel.EASY)),
                new UiStyle.StyledButton("Mittel", () -> nav.showGame(DifficultyLevel.MEDIUM)),
                new UiStyle.StyledButton("Schwer", () -> nav.showGame(DifficultyLevel.HARD))));
        col.add(UiStyle.gap(24));
        col.add(UiStyle.buttonRow(new UiStyle.StyledButton("Zurück", nav::showMenu)));
        add(col);
    }
}
