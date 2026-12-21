package catcher.logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

/**
 * Spiellogik.
 * Die GUI ruft updateGameTick() regelmäßig auf (alle {@link #TICK_MS} ms) und hört über
 * {@link GameEventListener} auf Ereignisse.
 */
public class GameEngine {
    public static final int FIELD_WIDTH = 800;
    public static final int FIELD_HEIGHT = 530;
    public static final int START_LIVES = 3;
    public static final int STREAK_FOR_POWERUP = 10;
    public static final int SECURE_POINTS = 100;
    public static final int POWERUP_BONUS = 250;
    public static final int POWERUP_SECONDS = 8;
    public static final int TICK_MS = 16;
    public static final int POWERUP_TICKS = POWERUP_SECONDS * 1000 / TICK_MS;
    private static final int GROUND_MARGIN = 10;
    private static final int FIRST_SPAWN_DELAY_TICKS = 15;
    /** alle 500 Punkte werden die Passwörter um 10 % schneller. */
    private static final int SCORE_PER_SPEEDUP = 500;
    private static final double SPEEDUP_STEP = 0.1;
    private static final double MAX_SPEED_FACTOR = 1.5;
    private static final double MIN_SPAWN_DISTANCE = 140;

    private int score;
    private int lives;
    private int streakCount;
    private int powerUpTicksRemaining;
    private GameState state = GameState.MENU;
    private DifficultyLevel level = DifficultyLevel.EASY;
    private Player player;
    private Password lastWeakPassword;
    private final List<FallingObject> fallingObjects = new ArrayList<>();
    private final List<GameEventListener> listeners = new ArrayList<>();

    private final CollisionDetector collisionDetector = new CollisionDetector();
    private final PasswordEvaluator passwordEvaluator = new PasswordEvaluator();
    private final Random random = new Random();
    private int ticksSinceSpawn;
    private double lastSpawnX = -1000;
    private boolean spawningEnabled = true;

    // --- Testhilfen ---
    /** Schaltet zufälliges Spawnen aus, damit Tests deterministisch sind. */
    void setSpawningEnabled(boolean enabled) { this.spawningEnabled = enabled; }

    /** Legt ein Objekt gezielt ins Spielfeld (z.B. direkt auf den Spieler). */
    void addFallingObject(FallingObject o) { fallingObjects.add(o); }

    // --- Listener ---
    public void addGameEventListener(GameEventListener l) {
        if (l != null && !listeners.contains(l)) listeners.add(l);
    }

    public void removeGameEventListener(GameEventListener l) { listeners.remove(l); }

    // --- Spielablauf ---

    /** neues Spiel mit Schwierigkeit starten. */
    public void startGame(DifficultyLevel level) {
        this.level = level == null ? DifficultyLevel.EASY : level;
        score = 0;
        lives = START_LIVES;
        streakCount = 0;
        powerUpTicksRemaining = 0;
        lastWeakPassword = null;
        lastSpawnX = -1000;
        fallingObjects.clear();
        ticksSinceSpawn = this.level.getSpawnRate() - FIRST_SPAWN_DELAY_TICKS;
        player = new Player((FIELD_WIDTH - Player.WIDTH) / 2.0,
                FIELD_HEIGHT - Player.HEIGHT - GROUND_MARGIN);
        state = GameState.RUNNING;
    }

    /** Ein Spielschritt wird von der GUI alle {@link #TICK_MS} ms aufgerufen. */
    public void updateGameTick() {
        if (state != GameState.RUNNING && state != GameState.POWERUP_ACTIVE) return;

        player.updatePosition(FIELD_WIDTH);

        if (spawningEnabled && ++ticksSinceSpawn >= level.getSpawnRate()) {
            ticksSinceSpawn = 0;
            spawnObject();
        }

        for (FallingObject o : fallingObjects) o.updatePosition();

        checkCollisions();

        for (FallingObject object : new ArrayList<>(fallingObjects)) {
            if (!object.isOutOfBounds(FIELD_HEIGHT)) continue;
            fallingObjects.remove(object);
            if (object.getPassword().isSecure() && level != DifficultyLevel.EASY
                    && state != GameState.GAME_OVER) {
                loseLife();
            }
        }

        if (state == GameState.POWERUP_ACTIVE && --powerUpTicksRemaining <= 0) {
            endPowerUp();
        }
    }

    /** direction: -1 = links, +1 = rechts, 0 = stop. */
    public void handlePlayerInput(int direction) {
        if (player == null || (state != GameState.RUNNING && state != GameState.POWERUP_ACTIVE)) return;
        if (direction < 0) {
            player.moveLeft();
        } else if (direction > 0) {
            player.moveRight();
        } else {
            player.stop();
        }
    }

    /** aktuelle Fallgeschwindigkeit, steigt mit dem Punktestand. */
    public double getCurrentFallSpeed() {
        double factor = Math.min(MAX_SPEED_FACTOR, 1.0 + (score / SCORE_PER_SPEEDUP) * SPEEDUP_STEP);
        return level.getFallSpeed() * factor;
    }

    private void spawnObject() {
        Password password = passwordEvaluator.getRandomPassword(level);
        double maxX = FIELD_WIDTH - FallingObject.WIDTH;
        double x = random.nextDouble() * maxX;
        for (int tries = 0; Math.abs(x - lastSpawnX) < MIN_SPAWN_DISTANCE && tries < 6; tries++) {
            x = random.nextDouble() * maxX; // Karten sollen sich nicht überlappen
        }
        lastSpawnX = x;
        fallingObjects.add(new FallingObject(x, -FallingObject.HEIGHT, getCurrentFallSpeed(), password));
    }

    private void checkCollisions() {
        for (FallingObject o : new ArrayList<>(fallingObjects)) {
            if (!collisionDetector.checkCollision(player, o)) continue;
            fallingObjects.remove(o);
            Password password = o.getPassword();
            fire(l -> l.onPasswordCaught(password));

            if (password.isSecure()) {
                catchSecurePassword();
            } else {
                catchWeakPassword(password);
                if (state == GameState.GAME_OVER) return;
            }
        }
    }

    private void catchSecurePassword() {
        score += SECURE_POINTS;
        streakCount++;
        fire(l -> l.onScoreUpdated(score));
        fire(l -> l.onStreakUpdated(streakCount));
        if (state == GameState.RUNNING && (streakCount % 10 == 0) && streakCount >= STREAK_FOR_POWERUP) {
            startPowerUp();
        } else {
            fire(l -> l.onSoundRequested("success"));
        }
    }

    private void catchWeakPassword(Password password) {
        lastWeakPassword = password;
        streakCount = 0;                       // Streak wird immer zurückgesetzt, auch mit Schild
        fire(l -> l.onStreakUpdated(0));
        loseLife();
    }

    private void loseLife() {
        if (player.isShieldActive()) return;   // Power-Up: keine Leben verlieren oder Warnung abspielen
        lives--;
        fire(l -> l.onLifeLost(lives));
        if (lives <= 0) {
            lives = 0;
            state = GameState.GAME_OVER;
            player.stop();
            fire(l -> l.onSoundRequested("gameover"));
            fire(l -> l.onGameOver(score));
        } else {
            fire(l -> l.onSoundRequested("warn"));
        }
    }

    private void startPowerUp() {
        score += POWERUP_BONUS;
        state = GameState.POWERUP_ACTIVE;
        powerUpTicksRemaining = POWERUP_TICKS;
        player.setPowerUpState(true);
        fire(l -> l.onScoreUpdated(score));
        fire(l -> l.onSoundRequested("powerup"));
        fire(l -> l.onPowerUpTriggered(POWERUP_SECONDS));
    }

    private void endPowerUp() {
        powerUpTicksRemaining = 0;
        state = GameState.RUNNING;
        player.setPowerUpState(false);
        fire(GameEventListener::onPowerUpEnded);
    }

    /** Ein fehlerhafter Listener darf das Spiel nicht beenden. */
    protected void fire(Consumer<GameEventListener> action) {
        for (GameEventListener l : new ArrayList<>(listeners)) {
            try {
                action.accept(l);
            } catch (RuntimeException ignored) {

            }
        }
    }

    // Getter für die GUI
    public int getScore() { return score; }
    public int getLives() { return lives; }
    public int getStreakCount() { return streakCount; }
    public int getPowerUpTicksRemaining() { return powerUpTicksRemaining; }
    public GameState getState() { return state; }
    public DifficultyLevel getLevel() { return level; }

    public Player getPlayer() { return player; }
    public Password getLastWeakPassword() { return lastWeakPassword; }
    public List<FallingObject> getFallingObjects() { return new ArrayList<>(fallingObjects); }
}
