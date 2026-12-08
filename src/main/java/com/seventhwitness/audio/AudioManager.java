package com.seventhwitness.audio;

import com.jme3.audio.AudioBuffer;
import com.jme3.audio.AudioKey;
import com.jme3.audio.AudioNode;
import com.jme3.scene.Node;
import com.seventhwitness.core.GameSettings;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Manages procedural sound effects, ambient room audio, suspense music, and audio recordings.
 * Gracefully degrades if an audio device is unavailable.
 */
public class AudioManager {
    private static final Logger LOG = Logger.getLogger(AudioManager.class.getName());

    private final Node audioRoot = new Node("AudioRoot");
    private final Map<String, AudioNode> sfxNodes = new HashMap<>();
    private AudioNode ambientNode;
    private AudioNode musicNode;
    private GameSettings settings;
    private boolean initialized = false;

    public void initialize(Node rootNode, GameSettings settings) {
        this.settings = settings;
        if (!initialized) {
            rootNode.attachChild(audioRoot);
            registerSfx("footstep", ProceduralSoundGenerator.createFootstep());
            registerSfx("door", ProceduralSoundGenerator.createDoorSound());
            registerSfx("drawer", ProceduralSoundGenerator.createDrawerSound());
            registerSfx("paper", ProceduralSoundGenerator.createPaperSound());
            registerSfx("click", ProceduralSoundGenerator.createClickSound());
            registerSfx("solved", ProceduralSoundGenerator.createPuzzleSolvedSound());
            registerSfx("error", ProceduralSoundGenerator.createErrorSound());
            registerSfx("recording", ProceduralSoundGenerator.createRecordingChime());

            ambientNode = createLoopingNode("ambient_loop", ProceduralSoundGenerator.createAmbientDrone(65.4));
            musicNode = createLoopingNode("music_loop", ProceduralSoundGenerator.createSuspenseMusicLoop());
            initialized = true;
        }
        applyVolumes();
    }

    private void registerSfx(String id, AudioBuffer buffer) {
        AudioNode node = new AudioNode();
        node.setAudioData(buffer, new AudioKey("procedural/sfx/" + id, false));
        node.setPositional(false);
        node.setLooping(false);
        audioRoot.attachChild(node);
        sfxNodes.put(id, node);
    }

    private AudioNode createLoopingNode(String id, AudioBuffer buffer) {
        AudioNode node = new AudioNode();
        node.setAudioData(buffer, new AudioKey("procedural/music/" + id, false));
        node.setPositional(false);
        node.setLooping(true);
        audioRoot.attachChild(node);
        return node;
    }

    public void startAmbienceAndMusic() {
        applyVolumes();
        safePlayLoop(ambientNode);
        safePlayLoop(musicNode);
    }

    public void stopAmbienceAndMusic() {
        safeStop(ambientNode);
        safeStop(musicNode);
    }

    public void applyVolumes() {
        if (settings == null) {
            return;
        }
        float master = settings.getMasterVolume();
        float sfx = master * settings.getSfxVolume();
        float music = master * settings.getMusicVolume();

        for (AudioNode n : sfxNodes.values()) {
            n.setVolume(sfx);
        }
        if (ambientNode != null) {
            ambientNode.setVolume(music * 0.55f);
        }
        if (musicNode != null) {
            musicNode.setVolume(music * 0.70f);
        }
    }

    public void playFootstep() {
        playSfx("footstep");
    }

    public void playDoor() {
        playSfx("door");
    }

    public void playDrawer() {
        playSfx("drawer");
    }

    public void playPaper() {
        playSfx("paper");
    }

    public void playClick() {
        playSfx("click");
    }

    public void playPuzzleSolved() {
        playSfx("solved");
    }

    public void playError() {
        playSfx("error");
    }

    public void playRecording() {
        playSfx("recording");
    }

    public void playSfx(String id) {
        AudioNode node = sfxNodes.get(id);
        if (node == null) {
            return;
        }
        try {
            applyVolumes();
            node.playInstance();
        } catch (Exception ex) {
            LOG.log(Level.FINE, "Audio playback skipped: " + id, ex);
        }
    }

    private void safePlayLoop(AudioNode node) {
        if (node == null) {
            return;
        }
        try {
            node.play();
        } catch (Exception ex) {
            LOG.log(Level.FINE, "Looping audio skipped", ex);
        }
    }

    private void safeStop(AudioNode node) {
        if (node == null) {
            return;
        }
        try {
            node.stop();
        } catch (Exception ex) {
            LOG.log(Level.FINE, "Stop audio skipped", ex);
        }
    }
}
