package catcher.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordEvaluatorTest {

    private final PasswordEvaluator evaluator = new PasswordEvaluator();

    @Test
    void commonWeakPasswordsAreRejected() {
        assertFalse(evaluator.evaluate("123456"));
        assertFalse(evaluator.evaluate("passwort"));
        assertFalse(evaluator.evaluate("abc"));
    }

    @Test
    void longMixedPasswordIsAccepted() {
        assertTrue(evaluator.evaluate("Xk9#mP2$vL7!qR"));
    }

    @Test
    void nullAndEmptyAreWeak() {
        assertFalse(evaluator.evaluate(null));
        assertFalse(evaluator.evaluate(""));
    }

    @Test
    void randomPasswordsExistForEveryLevelAndHaveExplanation() {
        for (DifficultyLevel level : DifficultyLevel.values()) {
            for (int i = 0; i < 50; i++) {
                Password p = evaluator.getRandomPassword(level);
                assertNotNull(p);
                assertFalse(p.getText().isEmpty());
                assertFalse(p.getExplanation().isEmpty(), "Jedes Passwort braucht eine Erklaerung: " + p.getText());
            }
        }
    }

    @Test
    void secureFlagMatchesEvaluation() {
        for (int i = 0; i < 200; i++) {
            Password p = evaluator.getRandomPassword(DifficultyLevel.MEDIUM);
            assertEquals(evaluator.evaluate(p.getText()), p.isSecure(),
                    "Flag und Bewertung widersprechen sich bei: " + p.getText());
        }
    }

    @Test
    void examplesFromGuiPrototypeAreClassifiedAsInTheDesign() {
        assertTrue(evaluator.evaluate("Wolke!83*"));
        assertTrue(evaluator.evaluate("Kaktus*7!Mond"));
        assertTrue(evaluator.evaluate("Nebel!42?Stern"));
        assertFalse(evaluator.evaluate("sommer123"));
        assertFalse(evaluator.evaluate("hallo2026"));
    }

    @Test
    void everyPasswordInTheGameListsIsClassifiedAsIntended() {
        for (String s : PasswordEvaluator.secureCandidates()) {
            assertTrue(evaluator.evaluate(s), "sollte sicher sein: " + s);
        }
        for (String s : PasswordEvaluator.weakCandidates()) {
            assertFalse(evaluator.evaluate(s), "sollte schwach sein: " + s);
        }
    }

    @Test
    void trickyPasswordsAreRejectedForTheRightReason() {
        assertFalse(evaluator.evaluate("Passwort1!"));        // alle Zeichenarten, aber häufiges Wort
        assertFalse(evaluator.evaluate("Ab3!x"));             // alle Zeichenarten, aber zu kurz
        assertTrue(evaluator.explain("Passwort1!").contains("häufiges Wort"));
        assertTrue(evaluator.explain("Ab3!x").contains("zu kurz"));
    }

    @Test
    void explanationNamesTheMissingParts() {
        String e = evaluator.explain("sommer123");
        assertTrue(e.contains("Großbuchstabe"));
        assertTrue(e.contains("Sonderzeichen"));
        assertTrue(evaluator.explain("Wolke!83*").startsWith("Sicher"));
    }

    @Test
    void hardLevelProducesMoreTrickyPasswordsThanEasy() {
        PasswordEvaluator ev = new PasswordEvaluator(new java.util.Random(7));
        int trickyEasy = 0;
        int trickyHard = 0;
        for (int i = 0; i < 2000; i++) {
            if (isTricky(ev.getRandomPassword(DifficultyLevel.EASY))) trickyEasy++;
            if (isTricky(ev.getRandomPassword(DifficultyLevel.HARD))) trickyHard++;
        }
        assertEquals(0, trickyEasy, "Leicht enthält nur offensichtlich schwache Passwörter");
        assertTrue(trickyHard > 200, "Schwer muss tückische Passwörter enthalten, waren " + trickyHard);
    }

    private boolean isTricky(Password p) {
        if (p.isSecure()) return false;
        String t = p.getText();
        return t.chars().anyMatch(Character::isUpperCase) && t.chars().anyMatch(Character::isDigit)
                && t.chars().anyMatch(c -> !Character.isLetterOrDigit(c));
    }

    @Test
    void bothSecureAndWeakPasswordsAreProduced() {
        boolean secure = false, weak = false;
        for (int i = 0; i < 200; i++) {
            if (evaluator.getRandomPassword(DifficultyLevel.EASY).isSecure()) secure = true; else weak = true;
        }
        assertTrue(secure && weak, "Es muessen sichere UND schwache Passwoerter fallen");
    }
}
