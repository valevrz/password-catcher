package catcher.gui;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Spielt Effekte und Musik mit Java Sound ab. Alle Dateien sind WAV (PCM, 16 Bit),
 * daher sind weder Zusatzbibliotheken noch Programme des Betriebssystems nötig.
 */
public class SoundPlayer {
    private final Map<String, byte[]> cache = new HashMap<>();
    private volatile boolean soundMuted;
    private long musicGeneration;
    private Clip musicClip;

    public void playSound(String fileName) {
        if (soundMuted || fileName == null) return;
        startThread("passwort-catcher-audio", () -> {
            try {
                Clip clip = openClip(fileName);
                if (clip == null) return;
                clip.addLineListener(event -> {
                    if (event.getType() == LineEvent.Type.STOP) clip.close();   // Ressourcen freigeben
                });
                clip.start();
            } catch (Exception | LinkageError e) {
                System.err.println("Audio konnte nicht abgespielt werden (" + fileName + "): " + e.getMessage());
            }
        });
    }

    public synchronized void startMusic(String fileName) {
        stopMusic();
        if (soundMuted || fileName == null) return;
        long generation = musicGeneration;
        startThread("passwort-catcher-music", () -> {
            try {
                Clip clip = openClip(fileName);
                if (clip == null) return;
                synchronized (this) {
                    if (musicGeneration != generation) {   // inzwischen gestoppt oder gewechselt
                        clip.close();
                        return;
                    }
                    musicClip = clip;
                    clip.loop(Clip.LOOP_CONTINUOUSLY);
                }
            } catch (Exception | LinkageError e) {
                System.err.println("Hintergrundmusik konnte nicht abgespielt werden: " + e.getMessage());
            }
        });
    }

    public synchronized void stopMusic() {
        musicGeneration++;
        if (musicClip != null) {
            musicClip.stop();
            musicClip.flush();   // bereits gepufferten Ton verwerfen
            musicClip.close();
            musicClip = null;
        }
    }

    public synchronized void setMuted(boolean muted) {
        this.soundMuted = muted;
        if (muted) stopMusic();
    }

    public boolean isMuted() { return soundMuted; }

    private static void startThread(String name, Runnable task) {
        Thread thread = new Thread(task, name);
        thread.setDaemon(true);
        thread.start();
    }

    /** @return geöffneter Clip oder null, wenn die Datei fehlt */
    private Clip openClip(String fileName) throws Exception {
        byte[] data = cachedData(fileName);
        if (data == null) return null;
        try (AudioInputStream in = AudioSystem.getAudioInputStream(
                new BufferedInputStream(new ByteArrayInputStream(data)))) {
            Clip clip = AudioSystem.getClip();
            clip.open(in);
            return clip;
        }
    }

    private synchronized byte[] cachedData(String fileName) throws IOException {
        if (cache.containsKey(fileName)) return cache.get(fileName);
        byte[] data = null;
        try (InputStream raw = SoundPlayer.class.getResourceAsStream("/sounds/" + fileName)) {
            if (raw != null) data = raw.readAllBytes();
        }
        if (data == null) System.err.println("Sounddatei fehlt im Klassenpfad: /sounds/" + fileName);
        cache.put(fileName, data);
        return data;
    }
}
