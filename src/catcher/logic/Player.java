package catcher.logic;

import java.awt.Rectangle;

/** Die Spielfigur am unteren Rand. */
public class Player {
    public static final int WIDTH = 60;
    public static final int HEIGHT = 60;
    private static final double SPEED = 7.0;

    private double x;
    private final double y;
    private double speedX;
    private boolean shieldActive;

    public Player(double startX, double startY) {
        this.x = startX;
        this.y = startY;
    }

    public void moveLeft()  { speedX = -SPEED; }
    public void moveRight() { speedX = SPEED; }
    public void stop()      { speedX = 0; }

    public void updatePosition(int screenWidth) {
        x += speedX;
        if (x < 0) x = 0;
        if (x > screenWidth - WIDTH) x = Math.max(0, screenWidth - WIDTH);
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, WIDTH, HEIGHT);
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public boolean isShieldActive() { return shieldActive; }
    public void setPowerUpState(boolean active) { this.shieldActive = active; }
}
