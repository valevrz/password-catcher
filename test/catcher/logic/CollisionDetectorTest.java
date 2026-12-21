package catcher.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CollisionDetectorTest {

    private final CollisionDetector detector = new CollisionDetector();
    private final Player player = new Player(300, 500);
    private final Password pw = new Password("test", true, "");

    @Test
    void overlappingObjectCollides() {
        assertTrue(detector.checkCollision(player, new FallingObject(310, 490, 0, pw)));
    }

    @Test
    void objectFarAwayDoesNotCollide() {
        assertFalse(detector.checkCollision(player, new FallingObject(0, 0, 0, pw)));
    }

    @Test
    void objectNextToPlayerDoesNotCollide() {
        assertFalse(detector.checkCollision(player, new FallingObject(600, 500, 0, pw)));
    }

    @Test
    void objectJustAbovePlayerDoesNotCollide() {
        assertFalse(detector.checkCollision(player, new FallingObject(300, 500 - FallingObject.HEIGHT - 1, 0, pw)));
    }

    @Test
    void nullArgumentsAreHandledWithoutException() {
        assertFalse(detector.checkCollision(null, new FallingObject(0, 0, 0, pw)));
        assertFalse(detector.checkCollision(player, null));
    }
}
