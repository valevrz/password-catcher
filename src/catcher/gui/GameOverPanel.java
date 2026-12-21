package catcher.gui;

import catcher.logic.DifficultyLevel;
import catcher.logic.Password;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Component;

/** Ergebnisansicht: Endpunktzahl, ermutigende Rückmeldung, Lerntipp, Replay. */
public class GameOverPanel extends JPanel {

    GameOverPanel(Navigator nav, int finalScore, int bestScore, DifficultyLevel level, Password lastWeak) {
        setLayout(new java.awt.GridBagLayout());
        setBackground(Color.WHITE);

        JPanel col = UiStyle.column();
        col.add(UiStyle.label("Game Over", UiStyle.title(40), UiStyle.BLACK));
        col.add(UiStyle.gap(10));
        col.add(UiStyle.divider());
        col.add(UiStyle.gap(14));
        col.add(UiStyle.label("Score", UiStyle.label(), UiStyle.MUTED));
        col.add(UiStyle.label(String.valueOf(finalScore), UiStyle.number(40), UiStyle.BLACK));
        col.add(UiStyle.label("Highscore: " + bestScore, UiStyle.text(12), UiStyle.MUTED));;
        col.add(UiStyle.gap(14));
        col.add(UiStyle.label(encouragement(finalScore), UiStyle.text(15), UiStyle.BLACK));
        if (lastWeak != null) {
            col.add(UiStyle.gap(8));
            JLabel tip = new JLabel("<html><div style='width:520px;text-align:center'><b>Merke dir:</b> „"
                    + escape(lastWeak.getText()) + "“ war schwach. </div></html>", SwingConstants.CENTER);
            tip.setFont(UiStyle.text(13));
            tip.setForeground(UiStyle.MUTED);
            tip.setAlignmentX(Component.CENTER_ALIGNMENT);
            col.add(tip);
            col.add(UiStyle.gap(4));
            JLabel reason = new JLabel("<html><div style='width:520px;text-align:center'><b>Begründung: </b> „"
                    + escape(lastWeak.getExplanation()) + "</div></html>", SwingConstants.CENTER);
            reason.setFont(UiStyle.text(13));
            reason.setForeground(UiStyle.MUTED);
            reason.setAlignmentX(Component.CENTER_ALIGNMENT);
            col.add(reason);
        }
        col.add(UiStyle.gap(28));
        col.add(UiStyle.buttonRow(
                new UiStyle.StyledButton("Spiel neu starten", () -> nav.showGame(level)),
                new UiStyle.StyledButton("Zurück zum Menü", nav::showMenu)));
        add(col);
    }

    static String encouragement(int score) {
        if (score < 500) return "Gut gespielt – beim nächsten Mal klappt es noch besser!";
        if (score < 1500) return "Stark! Du erkennst schon viele sichere Passwörter.";
        return "Spitze! Du bist ein echter Passwort-Profi!";
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
