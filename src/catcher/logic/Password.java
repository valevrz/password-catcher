package catcher.logic;

/** Ein Passwort mit Bewertung und Erklärung */
public class Password {
    private final String text;
    private final boolean secure;
    private final String explanation;

    public Password(String text, boolean secure, String explanation) {
        if (text == null || text.isEmpty()) {
            throw new IllegalArgumentException("Passwort darf nicht leer sein");
        }
        this.text = text;
        this.secure = secure;
        this.explanation = explanation == null ? "" : explanation;
    }

    public String getText() { return text; }
    public boolean isSecure() { return secure; }
    public String getExplanation() { return explanation; }
}
