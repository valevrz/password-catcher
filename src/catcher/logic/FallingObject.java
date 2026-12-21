package catcher.logic;

import java.awt.Rectangle;

/** Eine fallende Passwort-Karte. */
public class FallingObject {
    public static final int WIDTH = 120;
    public static final int HEIGHT = 35;

    private final double x;
    private double y;
    private final double speedY;
    private final Password password;

    public FallingObject(double x, double y, double speedY, Password password) {
        this.x = x;
        this.y = y;
        this.speedY = speedY;
        this.password = password;
    }

    public void updatePosition() { y += speedY; }

    public boolean isOutOfBounds(int screenHeight) { return y > screenHeight; }

    public Rectangle getBounds() { return new Rectangle((int) x, (int) y, WIDTH, HEIGHT); }

    public double getX() { return x; }
    public double getY() { return y; }
    public Password getPassword() { return password; }
}
