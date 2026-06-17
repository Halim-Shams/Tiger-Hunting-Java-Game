package com.tigerhunting.util;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Plays embedded WAV sound effects via {@link javax.sound.sampled}.
 */
public final class SoundManager {

    private static final Logger LOGGER = Logger.getLogger(SoundManager.class.getName());

    public static final String MOVE = "/sounds/move.wav";
    public static final String EAT = "/sounds/eat.wav";
    public static final String WIN = "/sounds/win.wav";

    private static final SoundManager INSTANCE = new SoundManager();

    private final Map<String, byte[]> cached = new HashMap<>();
    private boolean enabled = true;

    private SoundManager() {
        preload(MOVE);
        preload(EAT);
        preload(WIN);
    }

    public static SoundManager getInstance() {
        return INSTANCE;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    private void preload(String resource) {
        try (InputStream in = SoundManager.class.getResourceAsStream(resource)) {
            if (in == null) {
                LOGGER.warning("Missing sound resource: " + resource);
                return;
            }
            cached.put(resource, in.readAllBytes());
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Could not preload " + resource, e);
        }
    }

    public void play(String resource) {
        if (!enabled) {
            return;
        }
        byte[] data = cached.get(resource);
        if (data == null) {
            return;
        }
        new Thread(() -> playBytes(data), "sound-" + resource).start();
    }

    private void playBytes(byte[] data) {
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(new java.io.ByteArrayInputStream(data))) {
            Clip clip = AudioSystem.getClip();
            clip.open(stream);
            clip.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            LOGGER.log(Level.FINE, "Sound playback skipped", e);
        }
    }
}
