package catcher.gui;

import catcher.logic.DifficultyLevel;
import catcher.logic.Password;

/** Navigation zwischen den Ansichten. Das GameWindow implementiert sie, die Panels kennen nur diese Schnittstelle. */
interface Navigator {
    void showMenu();
    void showDifficultySelection();
    void showRules();
    void showGame(DifficultyLevel level);
    void showGameOver(int finalScore, Password lastWeakPassword);
    void returnToCollection();
}
