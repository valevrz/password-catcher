package catcher.logic;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameRobustnessTest {

    @Test
    void randomInputsOverManyTicksKeepTheGameConsistent() {
        Random input = new Random(42);
        for (DifficultyLevel level : DifficultyLevel.values()) {
            GameEngine engine = new GameEngine();
            engine.addGameEventListener(new TestListener());
            engine.startGame(level);

            for (int tick = 0; tick < 40_000; tick++) {
                if (input.nextInt(20) == 0) engine.handlePlayerInput(input.nextInt(3) - 1);
                engine.updateGameTick();

                assertTrue(engine.getLives() >= 0 && engine.getLives() <= GameEngine.START_LIVES);
                assertTrue(engine.getScore() >= 0);
                assertTrue(engine.getStreakCount() >= 0);
                assertTrue(engine.getPowerUpTicksRemaining() >= 0
                        && engine.getPowerUpTicksRemaining() <= GameEngine.POWERUP_TICKS);

                Player p = engine.getPlayer();
                assertTrue(p.getX() >= 0 && p.getX() <= GameEngine.FIELD_WIDTH - Player.WIDTH, "Figur im Fenster");
                assertEquals(engine.getState() == GameState.POWERUP_ACTIVE, p.isShieldActive(),
                        "Schild ist genau im Zustand POWERUP_ACTIVE aktiv");

                if (engine.getState() == GameState.GAME_OVER) {
                    assertEquals(0, engine.getLives());
                    engine.startGame(level);
                }
            }
        }
    }

    @Test
    void simultaneousLeftAndRightInputsAreHarmless() {
        GameEngine engine = new GameEngine();
        engine.setSpawningEnabled(false);
        engine.startGame(DifficultyLevel.EASY);
        for (int i = 0; i < 1000; i++) {
            engine.handlePlayerInput(-1);
            engine.handlePlayerInput(1);
            engine.handlePlayerInput(-1);
            engine.updateGameTick();
        }
        Player p = engine.getPlayer();
        assertTrue(p.getX() >= 0 && p.getX() <= GameEngine.FIELD_WIDTH - Player.WIDTH);
    }
}
