package catcher.gui;

import catcher.logic.DifficultyLevel;
import catcher.logic.GameEngine;
import catcher.logic.Password;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Hauptfenster. Wechselt per CardLayout zwischen den Ansichten.
 * In der Spielesammlung: {@code new GameWindow(() -> zurueckZurSammlung()).setVisible(true);}
 */
public class GameWindow extends JFrame implements Navigator {
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final GameEngine engine = new GameEngine();
    private final SoundPlayer soundPlayer = new SoundPlayer();
    private final Runnable onExit;

    private GamePanel gamePanel;
    private GameOverPanel gameOverPanel;
    private DifficultyLevel lastLevel = DifficultyLevel.EASY;
    private int bestScore;

    /** @param onExit wird beim Beenden aufgerufen (Rückkehr in die Spielesammlung), darf null sein */
    public GameWindow(Runnable onExit) {
        super("Passwort Catcher");
        this.onExit = onExit;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { returnToCollection(); }
        });
        addWindowFocusListener(new WindowAdapter() {
            @Override public void windowLostFocus(WindowEvent e) {
                if (gamePanel != null) gamePanel.releaseKeys();   // keine "hängenden" Tasten
            }
        });

        root.add(new MainMenuPanel(this), "menu");
        root.add(new DifficultyPanel(this), "difficulty");
        root.setPreferredSize(new Dimension(GameEngine.FIELD_WIDTH,
                GameEngine.FIELD_HEIGHT + GamePanel.STATUS_BAR_HEIGHT));
        setContentPane(root);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
        showMenu();
    }

    @Override public void showMenu() {
        stopRunningGame();
        cards.show(root, "menu");
    }

    @Override public void showDifficultySelection() { cards.show(root, "difficulty"); }

    @Override public void showRules() { new RulesDialog(this).setVisible(true); }

    @Override
    public void showGame(DifficultyLevel level) {
        try {
            stopRunningGame();
            lastLevel = level == null ? DifficultyLevel.EASY : level;
            engine.startGame(lastLevel);
            gamePanel = new GamePanel(engine, soundPlayer, this);
            root.add(gamePanel, "game");
            cards.show(root, "game");
            gamePanel.startLoop();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Das Spiel konnte nicht gestartet werden.");
            showDifficultySelection();
        }
    }

    @Override
    public void showGameOver(int finalScore, Password lastWeakPassword) {
        stopRunningGame();
        bestScore = Math.max(bestScore, finalScore);
        if (gameOverPanel != null) root.remove(gameOverPanel);
        gameOverPanel = new GameOverPanel(this, finalScore, bestScore, lastLevel, lastWeakPassword);
        root.add(gameOverPanel, "gameover");
        cards.show(root, "gameover");
    }

    @Override
    public void returnToCollection() {
        stopRunningGame();
        dispose();
        if (onExit != null) onExit.run();
    }

    private void stopRunningGame() {
        if (gamePanel != null) {
            gamePanel.stopLoop();
            root.remove(gamePanel);
            gamePanel = null;
        }
    }
}
