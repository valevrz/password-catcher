package catcher.logic;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PowerUpTest {

    private GameEngine engine;
    private TestListener events;

    @BeforeEach
    void setUp() {
        engine = new GameEngine();
        engine.setSpawningEnabled(false);
        events = new TestListener();
        engine.addGameEventListener(events);
        engine.startGame(DifficultyLevel.EASY);
    }

    private void catchPassword(boolean secure) {
        Player p = engine.getPlayer();
        Password pw = new Password(secure ? "Xk9#mP2$vL7!qR" : "123456", secure, "");
        engine.addFallingObject(new FallingObject(p.getX(), p.getY(), 0, pw));
        engine.updateGameTick();
    }

    private void catchSecure(int n) { for (int i = 0; i < n; i++) catchPassword(true); }

    private void tick(int n) { for (int i = 0; i < n; i++) engine.updateGameTick(); }

    @Test
    void tenSecureInARowTriggersPowerUpWithOneTimeBonus() {
        catchSecure(GameEngine.STREAK_FOR_POWERUP);

        assertEquals(GameState.POWERUP_ACTIVE, engine.getState());
        assertEquals(10 * GameEngine.SECURE_POINTS + GameEngine.POWERUP_BONUS, engine.getScore());
        assertEquals(1, events.powerUpTriggered);
        assertEquals(GameEngine.POWERUP_SECONDS, events.lastPowerUpSeconds);
    }

    @Test
    void streakRemainsAtTriggerCountWhilePowerUpStarts() {
        catchSecure(GameEngine.STREAK_FOR_POWERUP);
        assertEquals(GameEngine.STREAK_FOR_POWERUP, engine.getStreakCount());
    }

    @Test
    void playerChangesStateWhilePowerUpIsActive() {
        assertFalse(engine.getPlayer().isShieldActive());
        catchSecure(GameEngine.STREAK_FOR_POWERUP);
        assertTrue(engine.getPlayer().isShieldActive());
    }

    @Test
    void noSecondBonusWhilePowerUpIsActive() {
        catchSecure(GameEngine.STREAK_FOR_POWERUP);
        int scoreAfterTrigger = engine.getScore();

        catchSecure(GameEngine.STREAK_FOR_POWERUP);

        assertEquals(scoreAfterTrigger + 10 * GameEngine.SECURE_POINTS, engine.getScore(),
                "Waehrend POWERUP_ACTIVE gibt es nur die normalen Punkte, keinen neuen Bonus");
        assertEquals(1, events.powerUpTriggered);
        assertEquals(GameState.POWERUP_ACTIVE, engine.getState());
    }

    @Test
    void weakPasswordCostsNoLifeWhilePowerUpIsActive() {
        catchSecure(GameEngine.STREAK_FOR_POWERUP);
        catchPassword(false);

        assertEquals(GameEngine.START_LIVES, engine.getLives());
        assertEquals(0, events.livesLost);
        assertEquals(0, events.warnSounds);
        assertEquals(GameState.POWERUP_ACTIVE, engine.getState());
    }

    @Test
    void missedSecurePasswordDuringPowerUpDoesNotPlayWarning() {
        engine.startGame(DifficultyLevel.HARD);
        catchSecure(GameEngine.STREAK_FOR_POWERUP);
        Password secure = new Password("Xk9#mP2$vL7!qR", true, "");
        engine.addFallingObject(new FallingObject(0, GameEngine.FIELD_HEIGHT + 10, 0, secure));

        engine.updateGameTick();

        assertEquals(GameEngine.START_LIVES, engine.getLives());
        assertEquals(0, events.livesLost);
        assertEquals(0, events.warnSounds);
        assertEquals(GameState.POWERUP_ACTIVE, engine.getState());
    }

    @Test
    void weakPasswordResetsStreakEvenWithPowerUp() {
        catchSecure(GameEngine.STREAK_FOR_POWERUP);
        catchSecure(3);
        assertEquals(GameEngine.STREAK_FOR_POWERUP + 3, engine.getStreakCount());

        catchPassword(false);
        assertEquals(0, engine.getStreakCount());
    }

    @Test
    void countdownRunsDownAndPowerUpEnds() {
        catchSecure(GameEngine.STREAK_FOR_POWERUP);
        int start = engine.getPowerUpTicksRemaining();
        assertTrue(start >= GameEngine.POWERUP_TICKS - 1 && start <= GameEngine.POWERUP_TICKS,
                "Countdown startet bei POWERUP_TICKS, war " + start);

        tick(1);
        assertTrue(engine.getPowerUpTicksRemaining() < start, "Countdown muss pro Tick sinken");

        tick(GameEngine.POWERUP_TICKS - 100);      // noch nicht vorbei
        assertEquals(GameState.POWERUP_ACTIVE, engine.getState());
        assertEquals(0, events.powerUpEnded);

        tick(100 + 1);                              // jetzt ist es vorbei
        assertEquals(GameState.RUNNING, engine.getState());
        assertFalse(engine.getPlayer().isShieldActive());
        assertEquals(1, events.powerUpEnded);
        assertEquals(0, engine.getPowerUpTicksRemaining());
    }

    @Test
    void streakIsPreservedWhenPowerUpEnds() {
        catchSecure(GameEngine.STREAK_FOR_POWERUP);
        catchSecure(4);                                   // Streak zählt im Power-Up weiter
        assertEquals(GameEngine.STREAK_FOR_POWERUP + 4, engine.getStreakCount());

        tick(GameEngine.POWERUP_TICKS + 1);
        assertEquals(GameEngine.STREAK_FOR_POWERUP + 4, engine.getStreakCount());
    }

    @Test
    void newPowerUpNeedsAFullNewStreak() {
        catchSecure(GameEngine.STREAK_FOR_POWERUP);
        tick(GameEngine.POWERUP_TICKS + 1);
        assertEquals(GameState.RUNNING, engine.getState());

        catchSecure(GameEngine.STREAK_FOR_POWERUP - 1);
        assertEquals(GameState.RUNNING, engine.getState());
        catchSecure(1);
        assertEquals(GameState.POWERUP_ACTIVE, engine.getState());
        assertEquals(2, events.powerUpTriggered);
    }

    @Test
    void weakPasswordCostsLifeAgainAfterPowerUpEnded() {
        catchSecure(GameEngine.STREAK_FOR_POWERUP);
        tick(GameEngine.POWERUP_TICKS + 1);
        assertEquals(GameState.RUNNING, engine.getState());

        catchPassword(false);
        assertEquals(GameEngine.START_LIVES - 1, engine.getLives());
        assertEquals(1, events.warnSounds);
    }
}
