package catcher.logic;

/** Merkt sich, welche Ereignisse die Engine gemeldet hat. Hilfsklasse fuer Tests. */
class TestListener implements GameEventListener {
    int lastScore, lastStreak, livesLost, lastRemainingLives;
    int powerUpTriggered, lastPowerUpSeconds, powerUpEnded;
    int gameOver, lastFinalScore;
    int caught;
    int warnSounds;

    @Override public void onScoreUpdated(int newScore) { lastScore = newScore; }
    @Override public void onStreakUpdated(int streak) { lastStreak = streak; }
    @Override public void onLifeLost(int remainingLives) { livesLost++; lastRemainingLives = remainingLives; }
    @Override public void onPowerUpTriggered(int durationSeconds) { powerUpTriggered++; lastPowerUpSeconds = durationSeconds; }
    @Override public void onPowerUpEnded() { powerUpEnded++; }
    @Override public void onGameOver(int finalScore) { gameOver++; lastFinalScore = finalScore; }
    @Override public void onSoundRequested(String soundType) {
        if ("warn".equals(soundType)) warnSounds++;
    }
    @Override public void onPasswordCaught(Password password) { caught++; }
}
