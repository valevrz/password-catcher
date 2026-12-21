package catcher.gui;

import catcher.logic.FallingObject;
import catcher.logic.GameEngine;
import catcher.logic.GameEventListener;
import catcher.logic.DifficultyLevel;
import catcher.logic.Password;
import catcher.logic.Player;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Spielfeld: zeichnet den Zustand der GameEngine und leitet Eingaben weiter.
 */
public class GamePanel extends JPanel implements GameEventListener {
    static final int STATUS_BAR_HEIGHT = 70;
    private static final int GROUND_HEIGHT = 10;
    private static final int FLASH_TICKS = 40;                          // ~0,6 s rotes Blinken
    private static final int FEEDBACK_TICKS = 170;                      // ~2,7 s Lern-Einblendung
    private static final int GAME_OVER_DELAY_MS = 900;

    private final GameEngine engine;
    private final SoundPlayer soundPlayer;
    private final Navigator nav;
    private final Timer timer;
    private Timer gameOverTimer;
    private boolean leftDown;
    private boolean rightDown;

    private int flashTicks;
    private int feedbackTicks;
    private Password feedbackPassword;

    GamePanel(GameEngine engine, SoundPlayer soundPlayer, Navigator nav) {
        this.engine = engine;
        this.soundPlayer = soundPlayer;
        this.nav = nav;
        setBackground(Color.WHITE);
        setFocusable(true);
        setPreferredSize(new Dimension(GameEngine.FIELD_WIDTH, GameEngine.FIELD_HEIGHT + STATUS_BAR_HEIGHT));
        engine.addGameEventListener(this);
        timer = new Timer(GameEngine.TICK_MS, e -> {
            engine.updateGameTick();
            if (flashTicks > 0) flashTicks--;
            if (feedbackTicks > 0) feedbackTicks--;
            repaint();
        });
        bindKeys();
    }

    void startLoop() {
        timer.start();
        soundPlayer.startMusic("game.wav");
        requestFocusInWindow();
    }

    void stopLoop() {
        timer.stop();
        if (gameOverTimer != null) gameOverTimer.stop();
        soundPlayer.stopMusic();
        engine.removeGameEventListener(this);
    }

    void releaseKeys() {
        leftDown = false;
        rightDown = false;
        sendInput();
    }

    // Eingabe

    private void bindKeys() {
        // Drücken/Loslassen getrennt, damit gleichzeitiges Links+Rechts sauber behandelt wird
        for (String key : new String[] {"LEFT", "A"}) {
            bind("pressed " + key, () -> { leftDown = true; sendInput(); });
            bind("released " + key, () -> { leftDown = false; sendInput(); });
        }
        for (String key : new String[] {"RIGHT", "D"}) {
            bind("pressed " + key, () -> { rightDown = true; sendInput(); });
            bind("released " + key, () -> { rightDown = false; sendInput(); });
        }
        bind("ESCAPE", () -> { stopLoop(); nav.showMenu(); });
    }

    private void bind(String keyStroke, Runnable action) {
        String name = "act-" + keyStroke;
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(keyStroke), name);
        getActionMap().put(name, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { action.run(); }
        });
    }

    private void sendInput() {
        int dir = (leftDown == rightDown) ? 0 : (leftDown ? -1 : 1);
        engine.handlePlayerInput(dir);
    }

    // Zeichnen

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            UiStyle.enableAntialiasing(g);
            drawField(g);
            drawStatusBar(g);
        } finally {
            g.dispose();
        }
    }

    private void drawStatusBar(Graphics2D g) {
        int w = getWidth();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, w, STATUS_BAR_HEIGHT);
        g.setColor(UiStyle.BLACK);
        g.drawLine(0, STATUS_BAR_HEIGHT - 1, w, STATUS_BAR_HEIGHT - 1);

        int[] centers = {w / 6, w / 2, 5 * w / 6};
        String[] labels = {"Leben", "Score", "Streak"};
        g.setFont(UiStyle.label());
        g.setColor(UiStyle.MUTED);
        for (int i = 0; i < 3; i++) {
            drawCentered(g, labels[i], centers[i], 16);
        }

        // Leben als Herzen: verbleibende rot, verlorene nur als Umriss
        for (int i = 0; i < GameEngine.START_LIVES; i++) {
            drawHeart(g, centers[0] + (i - 1) * 30, 44, 9, i < engine.getLives());
        }

        g.setFont(UiStyle.number(28));
        g.setColor(UiStyle.BLACK);
        drawCentered(g, String.valueOf(engine.getScore()), centers[1], 52);
        drawCentered(g, String.valueOf(engine.getStreakCount()), centers[2], 52);
    }

    private static void drawCentered(Graphics2D g, String text, int centerX, int baselineY) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, centerX - fm.stringWidth(text) / 2, baselineY);
    }

    private static void drawHeart(Graphics2D g, int cx, int cy, int s, boolean filled) {
        Path2D heart = new Path2D.Double();
        heart.moveTo(cx, cy + s * 0.95);
        heart.curveTo(cx - s * 1.5, cy + s * 0.1, cx - s * 0.8, cy - s * 1.0, cx, cy - s * 0.3);
        heart.curveTo(cx + s * 0.8, cy - s * 1.0, cx + s * 1.5, cy + s * 0.1, cx, cy + s * 0.95);
        heart.closePath();
        if (filled) {
            g.setColor(UiStyle.WARNING);
            g.fill(heart);
        }
        g.setColor(filled ? UiStyle.BLACK : new Color(170, 170, 178));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(heart);
    }

    private void drawField(Graphics2D parent) {
        Graphics2D g = (Graphics2D) parent.create();
        try {
            int w = GameEngine.FIELD_WIDTH;
            int h = GameEngine.FIELD_HEIGHT;
            g.translate(0, STATUS_BAR_HEIGHT);
            g.setClip(0, 0, w, h);

            for (FallingObject o : engine.getFallingObjects()) {
                drawCard(g, o);
            }
            drawGround(g, w, h);
            Player p = engine.getPlayer();
            if (p != null) drawShield(g, p);
            drawPowerUpBadge(g, w);
            drawFeedback(g, w);

            if (flashTicks > 0 && (flashTicks / 6) % 2 == 0) {          // rotes Aufblinken bei Schaden
                g.setColor(new Color(204, 63, 63, 90));
                g.setStroke(new BasicStroke(12f));
                g.drawRect(6, 6, w - 12, h - 12);
            }
        } finally {
            g.dispose();
        }
    }

    private void drawCard(Graphics2D g, FallingObject o) {
        Password pw = o.getPassword();
        int x = (int) Math.round(o.getX());
        int y = (int) Math.round(o.getY());
        int w = FallingObject.WIDTH;
        int h = FallingObject.HEIGHT;

        g.setColor(UiStyle.MUTED);                       // kleine Fall-Striche über der Karte
        g.setStroke(new BasicStroke(1f));
        g.drawLine(x + w / 2 - 4, y - 12, x + w / 2 - 4, y - 6);
        g.drawLine(x + w / 2 + 4, y - 12, x + w / 2 + 4, y - 6);

        RoundRectangle2D card = new RoundRectangle2D.Double(x + 0.5, y + 0.5, w - 1, h - 1, 12, 12);
        g.setColor(engine.getLevel() == DifficultyLevel.HARD
                ? Color.WHITE
                : (pw.isSecure() ? UiStyle.SUCCESS : UiStyle.WEAK_FILL));
        g.fill(card);
        g.setColor(UiStyle.BLACK);
        g.draw(card);

        g.setFont(UiStyle.label());
        g.setColor(UiStyle.MUTED);
        g.drawString("Passwort", x + 7, y + 12);
        Font font = UiStyle.fit(g, pw.getText(), UiStyle.mono(14), w - 14);
        g.setFont(font);
        g.setColor(UiStyle.BLACK);
        g.drawString(pw.getText(), x + 7, y + 28);
    }

    private void drawGround(Graphics2D g, int w, int h) {
        g.setColor(UiStyle.LIGHT_GREY);
        g.fillRect(0, h - GROUND_HEIGHT, w, GROUND_HEIGHT);
        g.setColor(UiStyle.BLACK);
        g.setStroke(new BasicStroke(1f));
        g.drawLine(0, h - GROUND_HEIGHT, w, h - GROUND_HEIGHT);
    }

    private void drawShield(Graphics2D g, Player p) {
        Rectangle b = p.getBounds();
        double x = b.x;
        double y = b.y;
        double w = b.width;
        double h = b.height;

        Path2D shield = new Path2D.Double();
        shield.moveTo(x, y);
        shield.lineTo(x + w, y);
        shield.lineTo(x + w, y + h * 0.45);
        shield.quadTo(x + w, y + h * 0.88, x + w / 2, y + h);
        shield.quadTo(x, y + h * 0.88, x, y + h * 0.45);
        shield.closePath();

        Color fill = p.isShieldActive() ? UiStyle.BLUE : UiStyle.LIGHT_GREY;
        if (flashTicks > 0 && (flashTicks / 6) % 2 == 0) fill = UiStyle.WARNING;     // Figur blinkt rot
        g.setColor(fill);
        g.fill(shield);
        g.setColor(new Color(255, 255, 255, 110));                                   // kleiner Glanz
        g.setStroke(new BasicStroke(2f));
        g.drawLine((int) (x + 10), (int) (y + 8), (int) (x + 10), (int) (y + h * 0.45));
        g.setColor(UiStyle.BLACK);
        g.setStroke(new BasicStroke(2f));
        g.draw(shield);
    }

    private void drawPowerUpBadge(Graphics2D g, int w) {
        if (engine.getPowerUpTicksRemaining() <= 0 || !engine.getPlayer().isShieldActive()) return;
        int seconds = (int) Math.ceil(engine.getPowerUpTicksRemaining() * GameEngine.TICK_MS / 1000.0);
        String text = String.format("Power-up  %02d s", seconds);
        RoundRectangle2D badge = new RoundRectangle2D.Double(w - 168, 10, 158, 28, 14, 14);
        g.setColor(UiStyle.BLUE);
        g.fill(badge);
        g.setColor(UiStyle.BLACK);
        g.setStroke(new BasicStroke(1f));
        g.draw(badge);
        g.setColor(Color.WHITE);
        g.setFont(UiStyle.mono(14));
        drawCentered(g, text, w - 168 + 79, 29);
    }

    /** Lern-Einblendung */
    private void drawFeedback(Graphics2D g, int w) {
        if (feedbackTicks <= 0 || feedbackPassword == null) return;
        if (!feedbackPassword.isSecure()) {
            String text = "„" + feedbackPassword.getText() + "“  " + feedbackPassword.getExplanation();
            Font font = UiStyle.fit(g, text, UiStyle.text(13).deriveFont(Font.BOLD), w - 60);
            g.setFont(font);
            int boxW = Math.min(w - 40, g.getFontMetrics().stringWidth(text) + 28);
            RoundRectangle2D box = new RoundRectangle2D.Double((w - boxW) / 2.0, 46, boxW, 30, 14, 14);
            g.setColor(feedbackPassword.isSecure() ? UiStyle.SUCCESS : UiStyle.WEAK_FILL);
            g.fill(box);
            g.setColor(UiStyle.BLACK);
            g.setStroke(new BasicStroke(1f));
            g.draw(box);
            drawCentered(g, text, w / 2, 66);
        }
    }

    // GameEventListener

    @Override public void onScoreUpdated(int newScore) { }
    @Override public void onStreakUpdated(int streak) { }
    @Override public void onLifeLost(int remainingLives) { flashTicks = FLASH_TICKS; }
    @Override public void onPowerUpTriggered(int durationSeconds) {
        soundPlayer.startMusic("powerup.wav");
    }
    @Override public void onPowerUpEnded() { soundPlayer.startMusic("game.wav"); }

    @Override
    public void onPasswordCaught(Password password) {
        feedbackPassword = password;
        feedbackTicks = FEEDBACK_TICKS;
    }

    @Override
    public void onGameOver(int finalScore) {
        soundPlayer.stopMusic();
        flashTicks = FLASH_TICKS;
        gameOverTimer = new Timer(GAME_OVER_DELAY_MS, e -> {
            stopLoop();
            nav.showGameOver(finalScore, engine.getLastWeakPassword());
        });
        gameOverTimer.setRepeats(false);
        gameOverTimer.start();
    }

    @Override
    public void onSoundRequested(String soundType) {
        // Die Power-Up-Musik startet in onPowerUpTriggered; als Effekt würde sie 16 s weiterlaufen.
        if (!"powerup".equals(soundType)) soundPlayer.playSound(soundType + ".wav");
    }
}
