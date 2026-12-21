package catcher.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerTest {

    private static final int WIDTH = 800;

    @Test
    void playerMovesLeftAndRight() {
        Player p = new Player(400, 500);
        p.moveLeft();
        p.updatePosition(WIDTH);
        assertTrue(p.getX() < 400);

        p.stop();
        double x = p.getX();
        p.updatePosition(WIDTH);
        assertEquals(x, p.getX());

        p.moveRight();
        p.updatePosition(WIDTH);
        assertTrue(p.getX() > x);
    }

    @Test
    void playerStaysInsideLeftEdge() {
        Player p = new Player(5, 500);
        p.moveLeft();
        for (int i = 0; i < 50; i++) p.updatePosition(WIDTH);
        assertEquals(0, p.getX());
    }

    @Test
    void playerStaysInsideRightEdge() {
        Player p = new Player(700, 500);
        p.moveRight();
        for (int i = 0; i < 50; i++) p.updatePosition(WIDTH);
        assertEquals(WIDTH - Player.WIDTH, p.getX());
    }
}
