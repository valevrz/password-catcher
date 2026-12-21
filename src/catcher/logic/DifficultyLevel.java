package catcher.logic;

/** Schwierigkeitsgrade */
public enum DifficultyLevel {
    EASY(2.0, 90),
    MEDIUM(3.0, 65),
    HARD(3.0, 65);

    private final double fallSpeed;   // Pixel pro Tick
    private final int spawnRate;      // Ticks zwischen zwei neuen Passwörtern

    DifficultyLevel(double fallSpeed, int spawnRate) {
        this.fallSpeed = fallSpeed;
        this.spawnRate = spawnRate;
    }

    public double getFallSpeed() { return fallSpeed; }
    public int getSpawnRate() { return spawnRate; }
}
