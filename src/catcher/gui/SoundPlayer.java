package catcher.gui;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.SourceDataLine;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class SoundPlayer {
    private final Map<String, byte[]> cache = new HashMap<>();
    private volatile boolean soundMuted;
    private long musicGeneration;
    private Clip musicClip;
    private Process musicProcess;

    public void playSound(String fileName) {
        if (soundMuted || fileName == null) return;
        Thread audioThread = new Thread(() -> playWithFallback(fileName), "passwort-catcher-audio");
        audioThread.setDaemon(true);
        audioThread.start();
    }

    public synchronized void startMusic(String fileName) {
        stopMusic();
        if (soundMuted || fileName == null) return;
        long generation = ++musicGeneration;
        Thread musicThread = new Thread(() -> playMusic(fileName, generation), "passwort-catcher-music");
        musicThread.setDaemon(true);
        musicThread.start();
    }

    public synchronized void stopMusic() {
        musicGeneration++;
        if (musicClip != null) {
            musicClip.stop();
            musicClip.close();
            musicClip = null;
        }
        if (musicProcess != null) {
            musicProcess.destroy();
            musicProcess = null;
        }
    }

    private void playMusic(String fileName, long generation) {
        if (System.getProperty("os.name", "").toLowerCase().startsWith("mac")) {
            try {
                playMacMusic(fileName, generation);
                return;
            } catch (Exception | LinkageError e) {
                if (!isMusicCurrent(generation)) return;
            }
        }
        playJavaMusic(fileName, generation);
    }

    private void playMacMusic(String fileName, long generation) throws Exception {
        byte[] data = cachedData(fileName);
        if (data == null) return;
        File temp = new File(System.getProperty("java.io.tmpdir"), "passwort-catcher-" + fileName);
        if (!temp.exists() || temp.length() != data.length) {
            try (FileOutputStream out = new FileOutputStream(temp)) {
                out.write(data);
            }
        }
        temp.deleteOnExit();

        while (isMusicCurrent(generation)) {
            Process process = new ProcessBuilder("afplay", temp.getAbsolutePath()).inheritIO().start();
            synchronized (this) {
                if (musicGeneration != generation) {
                    process.destroy();
                    return;
                }
                musicProcess = process;
            }
            int exitCode = process.waitFor();
            synchronized (this) {
                if (musicProcess == process) musicProcess = null;
            }
            if (exitCode != 0 && isMusicCurrent(generation)) {
                throw new IllegalStateException("afplay wurde mit Status " + exitCode + " beendet");
            }
        }
    }

    private void playJavaMusic(String fileName, long generation) {
        try {
            byte[] data = cachedData(fileName);
            if (data == null) return;
            try (AudioInputStream in = AudioSystem.getAudioInputStream(new ByteArrayInputStream(data))) {
                Clip clip = AudioSystem.getClip();
                clip.open(in);
                synchronized (this) {
                    if (musicGeneration != generation) {
                        clip.close();
                        return;
                    }
                    musicClip = clip;
                }
                clip.loop(Clip.LOOP_CONTINUOUSLY);
                while (isMusicCurrent(generation)) Thread.sleep(100);
            }
        } catch (Exception | LinkageError e) {
            if (isMusicCurrent(generation)) {
                System.err.println("Hintergrundmusik konnte nicht abgespielt werden: " + e.getMessage());
            }
        } finally {
            synchronized (this) {
                if (musicGeneration == generation && musicClip != null) {
                    musicClip.close();
                    musicClip = null;
                }
            }
        }
    }

    private synchronized boolean isMusicCurrent(long generation) {
        return musicGeneration == generation && !soundMuted;
    }

    private synchronized byte[] cachedData(String fileName) throws java.io.IOException {
        if (cache.containsKey(fileName)) return cache.get(fileName);
        byte[] data = null;
        try (InputStream raw = SoundPlayer.class.getResourceAsStream("/sounds/" + fileName)) {
            if (raw != null) data = raw.readAllBytes();
        }
        cache.put(fileName, data);
        return data;
    }

    private void playWithFallback(String fileName) {
        if (System.getProperty("os.name", "").toLowerCase().startsWith("mac")) {
            try {
                playWithMacOS(fileName);
                return;
            } catch (Exception | LinkageError ignored) {
            }
        }
        try {
            byte[] data = cachedData(fileName);
            if (data == null) return;
            try (AudioInputStream in = AudioSystem.getAudioInputStream(new ByteArrayInputStream(data))) {
                Clip clip = AudioSystem.getClip();
                clip.open(in);
                clip.setFramePosition(0);
                clip.start();
                Thread.sleep(Math.max(1, clip.getMicrosecondLength() / 1000));
                clip.close();
            }
        } catch (Exception | LinkageError clipError) {
            try {
                playWithSourceDataLine(fileName);
            } catch (Exception | LinkageError lineError) {
                System.err.println("Audio konnte nicht abgespielt werden: " + lineError.getMessage());
            }
        }
    }

    private void playWithMacOS(String fileName) throws Exception {
        byte[] data = cachedData(fileName);
        if (data == null) return;
        File temp = new File(System.getProperty("java.io.tmpdir"), "passwort-catcher-" + fileName);
        if (!temp.exists() || temp.length() != data.length) {
            try (FileOutputStream out = new FileOutputStream(temp)) {
                out.write(data);
            }
        }
        temp.deleteOnExit();
        Process process = new ProcessBuilder("afplay", temp.getAbsolutePath()).inheritIO().start();
        process.waitFor();
    }

    private void playWithSourceDataLine(String fileName) throws Exception {
        byte[] data = cachedData(fileName);
        if (data == null) return;
        try (AudioInputStream in = AudioSystem.getAudioInputStream(new ByteArrayInputStream(data))) {
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, in.getFormat());
            SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info);
            line.open(in.getFormat());
            if (line.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                ((FloatControl) line.getControl(FloatControl.Type.MASTER_GAIN)).setValue(
                        ((FloatControl) line.getControl(FloatControl.Type.MASTER_GAIN)).getMaximum());
            }
            line.start();
            byte[] buffer = new byte[4096];
            int count;
            while ((count = in.read(buffer, 0, buffer.length)) != -1) line.write(buffer, 0, count);
            line.drain();
            line.close();
        }
    }

    public synchronized void setMuted(boolean muted) {
        this.soundMuted = muted;
        if (muted) stopMusic();
    }
    public boolean isMuted() { return soundMuted; }
}
