package catcher.logic;

/**
 * Observer-Schnittstelle
 */
public interface GameEventListener {
    void onScoreUpdated(int newScore);
    void onStreakUpdated(int streak);
    void onLifeLost(int remainingLives);
    void onPowerUpTriggered(int durationSeconds);
    void onPowerUpEnded();
    void onGameOver(int finalScore);
    void onSoundRequested(String soundType);
    default void onPasswordCaught(Password password) { }
}
