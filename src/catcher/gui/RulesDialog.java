package catcher.gui;

import catcher.logic.GameEngine;
import catcher.logic.PasswordEvaluator;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import java.awt.BorderLayout;
import java.awt.Color;

/** Regeln für sichere Passwörter */
public class RulesDialog extends JDialog {

    public RulesDialog(JFrame owner) {
        super(owner, "Regeln", true);
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout(10, 10));

        String html = "<html><div style='width:430px;padding:14px;font-family:sans-serif'>"
                + "<h2 style='margin:0 0 8px 0'>So geht's</h2>"
                + "Steuere den Schild mit den <b>Pfeiltasten</b> (oder A und D) nach links und rechts. "
                + "Mit <b>Esc</b> kommst du zurück ins Menü.<br><br>"
                + "<b style='color:#2e9e62'>Grün = sicher:</b> Fange diese Passwörter! Jedes gibt "
                + GameEngine.SECURE_POINTS + " Punkte.<br>"
                + "<b style='color:#cc3f3f'>Rot = schwach:</b> Weiche aus! Jeder Treffer kostet ein Leben. "
                + "Du hast " + GameEngine.START_LIVES + " Leben.<br><br>"
                + "<b>Power-Up:</b> Fängst du " + GameEngine.STREAK_FOR_POWERUP + " sichere Passwörter hintereinander, "
                + "bekommst du " + GameEngine.POWERUP_BONUS + " Bonuspunkte und einen blauen Schild für "
                + GameEngine.POWERUP_SECONDS + " Sekunden. In dieser Zeit verlierst du keine Leben.<br><br>"
                + "Je mehr Punkte du hast, desto schneller fallen die Passwörter.<br><br>"
                + "<h2 style='margin:0 0 8px 0'>Ein sicheres Passwort …</h2>"
                + "• hat mindestens " + PasswordEvaluator.MIN_LENGTH + " Zeichen<br>"
                + "• enthält Groß- und Kleinbuchstaben<br>"
                + "• enthält mindestens eine Zahl<br>"
                + "• enthält ein Sonderzeichen wie ! ? # *<br>"
                + "• enthält keine häufigen Wörter oder Zahlenfolgen (z. B. „hallo“, „1234“)<br><br>"
                + "</div></html>";
        JLabel content = new JLabel(html);
        content.setFont(UiStyle.text(13));
        content.setForeground(UiStyle.BLACK);
        add(content, BorderLayout.CENTER);

        UiStyle.StyledButton ok = new UiStyle.StyledButton("Verstanden", this::dispose);
        ok.setPreferredSize(new java.awt.Dimension(180, 60));
        javax.swing.JPanel south = new javax.swing.JPanel();
        south.setOpaque(false);
        south.add(ok);
        add(south, BorderLayout.SOUTH);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }
}
