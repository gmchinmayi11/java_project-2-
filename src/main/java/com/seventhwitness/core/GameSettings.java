package com.seventhwitness.core;

/**
 * Persistent player-adjustable game settings.
 */
public class GameSettings {
    private float mouseSensitivity = 1.0f;
    private float masterVolume = 0.85f;
    private float musicVolume = 0.55f;
    private float sfxVolume = 0.85f;
    private float fov = 68.0f;
    private boolean shadowsEnabled = true;
    private boolean invertY = false;

    public float getMouseSensitivity() {
        return mouseSensitivity;
    }

    public void setMouseSensitivity(float mouseSensitivity) {
        this.mouseSensitivity = Math.max(0.25f, Math.min(3.0f, mouseSensitivity));
    }

    public float getMasterVolume() {
        return masterVolume;
    }

    public void setMasterVolume(float masterVolume) {
        this.masterVolume = Math.max(0.0f, Math.min(1.0f, masterVolume));
    }

    public float getMusicVolume() {
        return musicVolume;
    }

    public void setMusicVolume(float musicVolume) {
        this.musicVolume = Math.max(0.0f, Math.min(1.0f, musicVolume));
    }

    public float getSfxVolume() {
        return sfxVolume;
    }

    public void setSfxVolume(float sfxVolume) {
        this.sfxVolume = Math.max(0.0f, Math.min(1.0f, sfxVolume));
    }

    public float getFov() {
        return fov;
    }

    public void setFov(float fov) {
        this.fov = Math.max(55.0f, Math.min(90.0f, fov));
    }

    public boolean isShadowsEnabled() {
        return shadowsEnabled;
    }

    public void setShadowsEnabled(boolean shadowsEnabled) {
        this.shadowsEnabled = shadowsEnabled;
    }

    public boolean isInvertY() {
        return invertY;
    }

    public void setInvertY(boolean invertY) {
        this.invertY = invertY;
    }
}
