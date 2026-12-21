# KI-Nutzungsprotokoll – Passwort Catcher

## Überblick der Einsatzbereiche

| Einsatzbereich | Unterstützung durch KI                                                     |
|---|----------------------------------------------------------------------------|
| Dokumentation | Entwurf dieser Dokumentation                                               |
| Testen | Unterstützung beim Testen: Ausführen der vorhandenen Tests nach Änderungen |
| Implementierung | Codeabschnitte erklären, Tonausgabe überarbeiten                           |
| Fehlersuche | Fehlermeldungen erklären, Ursachen für Fehler beim Ton finden und beheben  |

## Eintrag 1: Dokumentation

| Angabe | Eintrag                                                                                  |
|---|------------------------------------------------------------------------------------------|
| Datum und Uhrzeit | 21.12.2026, ab 22:37 Uhr                                                                 |
| Projektteil oder Datei | Projektdokumentation, KI-Nutzungsprotokoll                                               |
| KI-Werkzeug und Modell | Claude (Anthropic), Claude Sonnet 5.6                                                    |
| Zweck der Nutzung | Dokumentation nach vorgegebener LaTeX-Vorlage erstellen                                  |
| Prompt oder Kurzfassung | Dokumentation überarbeiten und an die Formatierung der gegebenen LaTeX-Vorlage anpassen. |
| Wesentliche KI-Ausgabe | LaTeX-Dokument mit überarbeiteter Grammatik und fromatierter Dokumentation.              |
| Übernommene Bestandteile | Formatierung, Grammatikkorrekturen, Ablaufdiagramm, überarbeitete Texte                  | |
| Prüfungen und Tests | Dokumentation nochmals gelesen und sinnlose Abschnitte entfernt                          | |

## Eintrag 2: Tonausgabe überarbeiten

| Angabe | Eintrag                                                                                                                                               |
|---|-------------------------------------------------------------------------------------------------------------------------------------------------------|
| Datum und Uhrzeit | 21.12.2026, ab 23:26 Uhr                                                                                                                              |
| Projektteil oder Datei | `SoundPlayer.java`, `GamePanel.java`, Sounddateien, JAR                                                                                               |
| KI-Werkzeug und Modell | Claude (Anthropic), Claude Sonnet 5.6                                                                                                                 |
| Zweck der Nutzung | Sounds auf allen Betriebssystemen abspielbar machen                                                                                                   |
| Prompt oder Kurzfassung | Behebe das Problem mit den MP3-Dateien und sorge dafür, dass alle Sounds unter jedem Betriebssystem laufen.                                           |
| Wesentliche KI-Ausgabe | MP3 nach WAV umgewandelt, `SoundPlayer` neu geschrieben, Dateinamen angepasst, JAR neu gebaut                                                         ||                                                                                                                                    |
| Prüfungen und Tests | Spiel gestartet, dabei lief die Power-Up-Musik zu lange (siehe Eintrag 3). | |                                   |

## Eintrag 3: Fehler bei Power-Up-Musik und Start über Main

| Angabe | Eintrag                                                                                                                  |
|---|--------------------------------------------------------------------------------------------------------------------------|
| Datum und Uhrzeit | 21.12.2026, ab 23:34 Uhr                                                                                                 |
| Projektteil oder Datei | `GamePanel.java`, `SoundPlayer.java`, `passwort-catcher.iml`                                                             |
| KI-Werkzeug und Modell | Claude (Anthropic), Claude Sonnet 5.6                                                                                    |
| Zweck der Nutzung | Fehlerursache finden, erklären und beheben                                                                               |
| Prompt oder Kurzfassung | Die Power-Up-Musik soll mit dem Power-Up enden. Warum kommt beim Start über `Main.java` kein Ton?                        |
| Wesentliche KI-Ausgabe | Ursachen: `powerup.wav` wurde zusätzlich als Effekt abgespielt; `resources` fehlte im IntelliJ-Modul. Beides korrigiert. |
| Prüfungen und Tests | Tests durchlaufen lassen. Spiel gestartet und alle Sounds einmal ausgelöst.                                              | ||

## Eintrag 4: Testen

| Angabe | Eintrag                                                          |
|---|------------------------------------------------------------------|
| Datum und Uhrzeit | 18.12.2026, ab 18:26 Uhr                                         |
| Projektteil oder Datei | `test/catcher/logic`                                               |
| KI-Werkzeug und Modell | Claude (Anthropic), Claude Sonnet 5.6                            |
| Zweck der Nutzung | Unterstützung beim Testen                                        |
| Prompt oder Kurzfassung | Ergänze sinvolle Testfälle, um die Akzeptanzkriterien abzudecken |
| Wesentliche KI-Ausgabe | Ergänzung weiterer Tests, wie dem `PlayerTest`                   |||
| Prüfungen und Tests | Durchführung der Tests                                           ||

## Eintrag 5: Codeabschnitte erklären

| Angabe | Eintrag                                                            |
|---|--------------------------------------------------------------------|
| Datum und Uhrzeit | 12.12.2026, ab 15:04 Uhr                                           |
| Projektteil oder Datei | `catcher.logic`                                                      |
| KI-Werkzeug und Modell | Claude (Anthropic), Claude Sonnet 5.6                              |
| Zweck der Nutzung | Codeabschnitte erklären lassen                                     |
| Prompt oder Kurzfassung | Erklärung von Codeabschnitten, um die Funktionsweise besser zu verstehen |
| Wesentliche KI-Ausgabe | Erklärung des Codes Zeile für Zeile                                ||

## Eintrag 6: Fehlermeldungen erklären

| Angabe | Eintrag                                                                               |
|---|---------------------------------------------------------------------------------------|
| Datum und Uhrzeit | 12.12.2026, ab 14:30 Uhr                                                              |
| Projektteil oder Datei | 'catcher.logic'                                                                         |
| KI-Werkzeug und Modell | Claude (Anthropic), Claude Sonnet 5.6                                                 |
| Zweck der Nutzung | Fehlermeldungen erklären lassen                                                       |
| Prompt oder Kurzfassung | Hilfe bei Fehlern, Erläuterung von Fehlermeldungen                                    |
| Wesentliche KI-Ausgabe | Die KI hat die Fehlermeldung erklärt und mögliche Ursachen für den Fehler aufgezeigt. | |