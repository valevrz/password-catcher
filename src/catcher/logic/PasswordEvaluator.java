package catcher.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Liefert Passwörter für das Spiel und bewertet ihre Stärke.
 */
public class PasswordEvaluator {

    public static final int MIN_LENGTH = 8;

    /** Häufige Wörter und Muster, die ein Passwort unsicher machen. */
    private static final List<String> COMMON_PARTS = List.of(
            "passwort", "password", "hallo", "qwert", "1234", "abc", "admin",
            "sommer", "schatz", "fussball", "fußball", "iloveyou", "letmein", "geheim");

    /** Sichere Passwörter: lang, gemischt, ohne häufige Wörter. */
    private static final List<String> SECURE = List.of(
            "WsiHzs!83*", "KoK*7!msve", "NnbA!42?SiHss", "Xk9#mP2$vL7!",
            "Pmesgk#9Eisl!", "Dkshf&5dBisg?", "dMieF$Tsms71", "RfhinW!6udmbN",
            "BkvdD#82dWig", "Wal*Ksms3eDig", "SMuS&Zfnu47!", "EkiKd?Bsl#58",
            "TssB+9iFfW!", "SsdaR$4dMiiH", "FssT!aeIwigw27", "KbmvS#Psgug62?",
            "ZhsvS%3WmaaF!", "AhmS&Qseug8", "hegSg?iwjaj5#", "dVfawsf#aHfS91");

    /** schwache Passwörter. */
    private static final List<String> WEAK_EASY = List.of(
            "123456", "passwort", "hallo2026", "sommer123", "qwertz", "abc123",
            "password1", "schatz", "fussball99", "iloveyou", "12345678", "geheim",
            "katze2015", "hallo", "admin123", "MeinHund");

    /** sehen stark aus, sind es aber nicht. */
    private static final List<String> WEAK_TRICKY = List.of(
            "Passwort1!", "Hallo123!", "Sommer2024!", "Admin#2026", "Qwertz!2024",
            "Ab3!x", "Aa1!", "Schatz#1234", "Fussball#9", "Geheim!77A", "Abc!1234Xy");

    private final Random random;
    private String lastText = "";

    public PasswordEvaluator() {
        this(new Random());
    }

    PasswordEvaluator(Random random) {
        this.random = random;
    }

    /** @return true, wenn das Passwort alle Kriterien erfüllt */
    public boolean evaluate(String passwordText) {
        return problems(passwordText).isEmpty();
    }

    /** Erklärung */
    public String explain(String passwordText) {
        List<String> problems = problems(passwordText);
        if (problems.isEmpty()) {
            return "Sicher: lang genug und gemischt aus Groß- und Kleinbuchstaben, Zahlen und Sonderzeichen.";
        }
        return String.join(", ", problems) + ".";
    }

    /** Liefert ein zufälliges Passwort passend zur Schwierigkeit. */
    public Password getRandomPassword(DifficultyLevel level) {
        DifficultyLevel lv = level == null ? DifficultyLevel.EASY : level;
        double secureShare;
        double trickyShare;
        switch (lv) {
            case HARD:
                secureShare = 0.45;
                trickyShare = 0.6;
                break;
            case MEDIUM:
                secureShare = 0.50;
                trickyShare = 0.3;
                break;
            default:
                secureShare = 0.55;
                trickyShare = 0.0;
                break;
        }
        List<String> pool;
        if (random.nextDouble() < secureShare) {
            pool = SECURE;
        } else {
            pool = random.nextDouble() < trickyShare ? WEAK_TRICKY : WEAK_EASY;
        }
        String text = pool.get(random.nextInt(pool.size()));
        for (int tries = 0; text.equals(lastText) && tries < 5; tries++) {
            text = pool.get(random.nextInt(pool.size()));
        }
        lastText = text;
        return new Password(text, evaluate(text), explain(text));
    }

    /** Alle Gründe, warum ein Passwort nicht sicher ist. */
    List<String> problems(String text) {
        List<String> problems = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            problems.add("es ist leer");
            return problems;
        }
        if (text.length() < MIN_LENGTH) {
            problems.add("zu kurz (min. " + MIN_LENGTH + " Zeichen)");
        }
        boolean upper = false;
        boolean lower = false;
        boolean digit = false;
        boolean special = false;
        for (char c : text.toCharArray()) {
            if (Character.isUpperCase(c)) {
                upper = true;
            } else if (Character.isLowerCase(c)) {
                lower = true;
            } else if (Character.isDigit(c)) {
                digit = true;
            } else if (!Character.isLetter(c) && !Character.isWhitespace(c)) {
                special = true;
            }
        }
        if (!upper) problems.add("kein Großbuchstabe");
        if (!lower) problems.add("kein Kleinbuchstabe");
        if (!digit) problems.add("keine Zahl");
        if (!special) problems.add("kein Sonderzeichen");
        String lowerText = text.toLowerCase(Locale.ROOT);
        for (String part : COMMON_PARTS) {
            if (lowerText.contains(part)) {
                problems.add("enthält ein sehr häufiges Wort oder eine Zahlenfolge (\"" + part + "\")");
                break;
            }
        }
        return problems;
    }

    // Zugriff für Tests
    static List<String> secureCandidates() { return Collections.unmodifiableList(SECURE); }
    static List<String> weakCandidates() {
        List<String> all = new ArrayList<>(WEAK_EASY);
        all.addAll(WEAK_TRICKY);
        return all;
    }
}
