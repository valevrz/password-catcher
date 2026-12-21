package catcher.logic;

/** Kollisionsprüfung zwischen Spielfigur und fallendem Objekt. */
public class CollisionDetector {

    /** @return true, wenn sich die Kollisionsboxen überschneiden; bei null-Werten false */
    public boolean checkCollision(Player player, FallingObject obj) {
        if (player == null || obj == null) {
            return false;
        }
        return player.getBounds().intersects(obj.getBounds());
    }
}
