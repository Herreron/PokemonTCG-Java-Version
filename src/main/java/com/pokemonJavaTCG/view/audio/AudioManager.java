package com.pokemonJavaTCG.view.audio;

import com.pokemonJavaTCG.util.ResourceManager;
import com.pokemonJavaTCG.util.ValidationUtil;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.BooleanControl;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineListener;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

public final class AudioManager {

    private static final AudioManager INSTANCE = new AudioManager(new ClipLoader() {
        @Override
        public Clip load(String path)
                throws IOException, UnsupportedAudioFileException, LineUnavailableException {
            return openClip(path);
        }
    });

    interface ClipLoader {
        Clip load(String path) throws IOException, UnsupportedAudioFileException, LineUnavailableException;
    }

    private final ClipLoader loader;
    private final Set<Clip> effects = new HashSet<>();
    private String currentTrack;
    private Clip music;

    // Niveles de volumen (0 a 100) y estados de silencio
    private int masterVolume = 80;
    private int musicVolume = 80;
    private int effectsVolume = 80;
    private boolean masterMuted = false;
    private boolean musicMuted = false;
    private boolean effectsMuted = false;

    AudioManager(ClipLoader loader) {
        this.loader = loader;
    }

    public static AudioManager getInstance() {
        return INSTANCE;
    }

    // Compatibilidad con llamadas existentes
    public synchronized boolean isMuted() {
        return masterMuted;
    }

    public synchronized void setMuted(boolean muted) {
        setMasterMuted(muted);
    }

    // Controles de volumen y silencio
    public synchronized int getMasterVolume() {
        return masterVolume;
    }

    public synchronized void setMasterVolume(int volume) {
        this.masterVolume = clampVolume(volume);
        updateAllVolumes();
    }

    public synchronized int getMusicVolume() {
        return musicVolume;
    }

    public synchronized void setMusicVolume(int volume) {
        this.musicVolume = clampVolume(volume);
        applyVolumeToClip(music, musicVolume, musicMuted);
    }

    public synchronized int getEffectsVolume() {
        return effectsVolume;
    }

    public synchronized void setEffectsVolume(int volume) {
        this.effectsVolume = clampVolume(volume);
        updateEffectsVolumes();
    }

    public synchronized boolean isMasterMuted() {
        return masterMuted;
    }

    public synchronized void setMasterMuted(boolean muted) {
        this.masterMuted = muted;
        updateAllVolumes();
    }

    public synchronized boolean isMusicMuted() {
        return musicMuted;
    }

    public synchronized void setMusicMuted(boolean muted) {
        this.musicMuted = muted;
        applyVolumeToClip(music, musicVolume, musicMuted);
    }

    public synchronized boolean isEffectsMuted() {
        return effectsMuted;
    }

    public synchronized void setEffectsMuted(boolean muted) {
        this.effectsMuted = muted;
        updateEffectsVolumes();
    }

    // Reproduccion de musica y efectos
    public synchronized void playMusic(String path) {
        if (!ValidationUtil.hasText(path)) {
            System.err.println("Invalid background music path: " + path);
            return;
        }
        if (path.equals(currentTrack) && music != null && music.isRunning()) {
            return;
        }
        closeMusic();
        currentTrack = path;
        startMusic();
    }

    public synchronized void stopMusic() {
        currentTrack = null;
        closeMusic();
    }

    public synchronized void playEffect(String path) {
        if (!ValidationUtil.hasText(path)) {
            return;
        }
        if (masterMuted || effectsMuted || masterVolume == 0 || effectsVolume == 0) {
            return;
        }
        Clip clip = null;
        try {
            clip = loader.load(path);
            final Clip effect = clip;
            applyVolumeToClip(effect, effectsVolume, effectsMuted);
            effects.add(effect);
            effect.addLineListener(new LineListener() {
                @Override
                public void update(LineEvent event) {
                    if (event.getType() == LineEvent.Type.STOP) {
                        synchronized (AudioManager.this) {
                            if (effects.remove(effect)) {
                                effect.close();
                            }
                        }
                    }
                }
            });
            effect.start();
        } catch (IOException | UnsupportedAudioFileException | LineUnavailableException | IllegalArgumentException exception) {
            if (clip != null) {
                effects.remove(clip);
                clip.close();
            }
            System.err.println("Unable to play audio " + path + ": " + exception.getMessage());
        }
    }

    private void startMusic() {
        Clip clip = null;
        try {
            clip = loader.load(currentTrack);
            applyVolumeToClip(clip, musicVolume, musicMuted);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            music = clip;
        } catch (IOException | UnsupportedAudioFileException | LineUnavailableException | IllegalArgumentException exception) {
            if (clip != null) {
                clip.close();
            }
            System.err.println("Unable to play background music " + currentTrack + ": " + exception.getMessage());
        }
    }

    private void closeMusic() {
        if (music != null) {
            music.stop();
            music.close();
            music = null;
        }
    }

    private void updateAllVolumes() {
        applyVolumeToClip(music, musicVolume, musicMuted);
        updateEffectsVolumes();
    }

    private void updateEffectsVolumes() {
        for (Clip effect : new ArrayList<>(effects)) {
            applyVolumeToClip(effect, effectsVolume, effectsMuted);
        }
    }

    private void applyVolumeToClip(Clip clip, int channelVolume, boolean channelMuted) {
        if (clip == null || !clip.isOpen()) {
            return;
        }
        boolean effectivelyMuted = masterMuted || channelMuted || masterVolume == 0 || channelVolume == 0;

        if (clip.isControlSupported(BooleanControl.Type.MUTE)) {
            BooleanControl muteControl = (BooleanControl) clip.getControl(BooleanControl.Type.MUTE);
            muteControl.setValue(effectivelyMuted);
        }

        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            if (effectivelyMuted) {
                gainControl.setValue(gainControl.getMinimum());
            } else {
                float linear = (masterVolume / 100.0f) * (channelVolume / 100.0f);
                float decibels = (float) (20.0 * Math.log10(linear));
                if (decibels < gainControl.getMinimum()) {
                    decibels = gainControl.getMinimum();
                }
                if (decibels > gainControl.getMaximum()) {
                    decibels = gainControl.getMaximum();
                }
                gainControl.setValue(decibels);
            }
        }
    }

    private int clampVolume(int volume) {
        if (volume < 0) {
            return 0;
        }
        if (volume > 100) {
            return 100;
        }
        return volume;
    }

    private static Clip openClip(String path)
            throws IOException, UnsupportedAudioFileException, LineUnavailableException {
        URL resource = ResourceManager.findResource(path);
        if (resource == null) {
            throw new FileNotFoundException("Audio resource not found: " + path);
        }
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(resource)) {
            Clip clip = AudioSystem.getClip();
            try {
                clip.open(stream);
                return clip;
            } catch (IOException | LineUnavailableException | IllegalArgumentException exception) {
                clip.close();
                throw exception;
            }
        }
    }
}