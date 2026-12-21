package catcher.logic;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameEngineTest {

    private GameEngine engine;
    private TestListener events;

    @BeforeEach
    void setUp() {
        engine = new GameEngine();
        engine.setSpawningEnabled(false);
        events = new TestListener();
        engine.addGameEventListener(events);
        engine.startGame(DifficultyLevel.MEDIUM);
    }

    private void catchPassword(boolean secure) {
        Player p = engine.getPlayer();
        Password pw = new Password(secure ? "Xk9#mP2$vL7!qR" : "123456", secure, "");
        engine.addFallingObject(new FallingObject(p.getX(), p.getY(), 0, pw));
        engine.updateGameTick();
    }

    @Test
    void newGameStartsWithCleanState() {
        assertEquals(GameState.RUNNING, engine.getState());
        assertEquals(0, engine.getScore());
        assertEquals(GameEngine.START_LIVES, engine.getLives());
        assertEquals(0, engine.getStreakCount());
        assertNotNull(engine.getPlayer());
        assertTrue(engine.getFallingObjects().isEmpty());
    }

    @Test
    void securePasswordGivesPointsAndStreak() {
        catchPassword(true);
        assertEquals(GameEngine.SECURE_POINTS, engine.getScore());
        assertEquals(1, engine.getStreakCount());
        assertEquals(GameEngine.START_LIVES, engine.getLives());
    }

    @Test
    void weakPasswordCostsLifeAndResetsStreak() {
        catchPassword(true);
        catchPassword(true);
        catchPassword(false);

        assertEquals(GameEngine.START_LIVES - 1, engine.getLives());
        assertEquals(0, engine.getStreakCount());
        assertEquals(1, events.livesLost);
        assertEquals(GameEngine.START_LIVES - 1, events.lastRemainingLives);
        assertEquals(1, events.warnSounds);
    }

    @Test
    void caughtObjectIsRemovedFromField() {
        catchPassword(true);
        assertTrue(engine.getFallingObjects().isEmpty());
    }

    @Test
    void gameEndsWhenLastLifeIsLost() {
        catchPassword(true);                       // 100 Punkte
        for (int i = 0; i < GameEngine.START_LIVES; i++) catchPassword(false);

        assertEquals(0, engine.getLives());
        assertEquals(GameState.GAME_OVER, engine.getState());
        assertEquals(1, events.gameOver);
        assertEquals(GameEngine.SECURE_POINTS, events.lastFinalScore);
        assertEquals(2, events.warnSounds, "Beim letzten verlorenen Leben wird der Game-over-Sound statt Warnung gespielt");
    }

    @Test
    void nothingHappensAfterGameOver() {
        for (int i = 0; i < GameEngine.START_LIVES; i++) catchPassword(false);
        int scoreAtEnd = engine.getScore();
        engine.updateGameTick();
        assertEquals(scoreAtEnd, engine.getScore());
        assertEquals(1, events.gameOver, "onGameOver darf nur einmal gefeuert werden");
    }

    @Test
    void missedWeakPasswordIsRemovedWithoutPenalty() {
        Password pw = new Password("123456", false, "");
        engine.addFallingObject(new FallingObject(0, GameEngine.FIELD_HEIGHT + 10, 2, pw));
        engine.updateGameTick();
        assertTrue(engine.getFallingObjects().isEmpty());
        assertEquals(GameEngine.START_LIVES, engine.getLives());
        assertEquals(0, events.warnSounds);
    }

    @Test
    void missedSecurePasswordCostsLifeOnMediumAndHard() {
        for (DifficultyLevel level : new DifficultyLevel[] {
                DifficultyLevel.MEDIUM, DifficultyLevel.HARD}) {
            engine.startGame(level);
            Password secure = new Password("Xk9#mP2$vL7!qR", true, "");
            engine.addFallingObject(new FallingObject(0, GameEngine.FIELD_HEIGHT + 10, 0, secure));

            engine.updateGameTick();

            assertEquals(GameEngine.START_LIVES - 1, engine.getLives(), level.toString());
            assertEquals(GameEngine.START_LIVES - 1, events.lastRemainingLives, level.toString());
            assertEquals(events.livesLost, events.warnSounds, level.toString());
        }
    }

    @Test
    void missedSecurePasswordDoesNotCostLifeOnEasy() {
        engine.startGame(DifficultyLevel.EASY);
        Password secure = new Password("Xk9#mP2$vL7!qR", true, "");
        engine.addFallingObject(new FallingObject(0, GameEngine.FIELD_HEIGHT + 10, 0, secure));

        engine.updateGameTick();

        assertEquals(GameEngine.START_LIVES, engine.getLives());
        assertEquals(0, events.warnSounds);
    }

    @Test
    void startGameResetsEverything() {
        catchPassword(false);
        catchPassword(true);
        engine.startGame(DifficultyLevel.HARD);

        assertEquals(0, engine.getScore());
        assertEquals(GameEngine.START_LIVES, engine.getLives());
        assertEquals(0, engine.getStreakCount());
        assertEquals(DifficultyLevel.HARD, engine.getLevel());
    }

    @Test
    void brokenListenerDoesNotCrashTheGame() {
        engine.addGameEventListener(new TestListener() {
            @Override public void onScoreUpdated(int newScore) { throw new IllegalStateException("kaputt"); }
        });
        catchPassword(true);
        assertEquals(GameEngine.SECURE_POINTS, engine.getScore());
    }

    @Test
    void objectsSpawnWithinFieldAtLevelRhythm() {
        engine.setSpawningEnabled(true);
        engine.startGame(DifficultyLevel.MEDIUM);
        int rate = DifficultyLevel.MEDIUM.getSpawnRate();
        for (int i = 0; i < 2 * rate; i++) engine.updateGameTick();

        int n = engine.getFallingObjects().size();
        assertTrue(n >= 1 && n <= 3, "Nach zwei Spawn-Intervallen sollten 1-3 Karten fallen, waren " + n);
        for (FallingObject o : engine.getFallingObjects()) {
            assertTrue(o.getX() >= 0 && o.getX() + FallingObject.WIDTH <= GameEngine.FIELD_WIDTH,
                    "Karte muss komplett im Spielfeld starten");
            assertNotNull(o.getPassword());
        }
    }

    @Test
    void fallSpeedIncreasesWithScoreAndIsCapped() {
        double base = engine.getCurrentFallSpeed();
        assertTrue(Math.abs(base - DifficultyLevel.MEDIUM.getFallSpeed()) < 1e-9);

        for (int i = 0; i < 10; i++) catchPassword(true);          // 1000 + 250 Bonus
        double faster = engine.getCurrentFallSpeed();
        assertTrue(faster > base, "Mit steigendem Score muss es schneller werden");

        for (int i = 0; i < 60; i++) catchPassword(true);          // weit über 5000 Punkte
        assertTrue(Math.abs(engine.getCurrentFallSpeed() - 1.5 * base) < 1e-9,
                "Höchstens 50 % schneller als am Anfang");
    }

    @Test
    void hardAndMediumHaveTheSameFallSpeed() {
        engine.startGame(DifficultyLevel.MEDIUM);
        double mediumSpeed = engine.getCurrentFallSpeed();

        engine.startGame(DifficultyLevel.HARD);
        assertEquals(mediumSpeed, engine.getCurrentFallSpeed(), 1e-9);
    }

    @Test
    void lastWeakPasswordIsRemembered() {
        assertTrue(engine.getLastWeakPassword() == null);
        catchPassword(false);
        assertNotNull(engine.getLastWeakPassword());
        assertEquals("123456", engine.getLastWeakPassword().getText());
    }

    @Test
    void engineReportsEveryCaughtPassword() {
        catchPassword(true);
        catchPassword(false);
        assertEquals(2, events.caught);
    }

    @Test
    void playerMovesThroughEngineInput() {
        double x = engine.getPlayer().getX();
        engine.handlePlayerInput(1);
        engine.updateGameTick();
        double moved = engine.getPlayer().getX();
        assertTrue(moved > x);

        engine.handlePlayerInput(0);
        engine.updateGameTick();
        assertEquals(moved, engine.getPlayer().getX());
    }

    @Test
    void inputIsIgnoredAfterGameOver() {
        for (int i = 0; i < GameEngine.START_LIVES; i++) catchPassword(false);
        double x = engine.getPlayer().getX();
        engine.handlePlayerInput(1);
        engine.updateGameTick();
        assertEquals(x, engine.getPlayer().getX());
    }

    @Test
    void playerInputWithoutRunningGameDoesNotThrow() {
        GameEngine fresh = new GameEngine();       // startGame wurde nie aufgerufen, player == null
        fresh.handlePlayerInput(-1);
        fresh.updateGameTick();
        assertEquals(GameState.MENU, fresh.getState());
    }
}
