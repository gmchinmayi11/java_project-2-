package com.seventhwitness.save;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.seventhwitness.core.GameSettings;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Local JSON save/load manager.
 * Save location on Windows: %USERPROFILE%\.seventhwitness\savegame.json
 * Settings file: %USERPROFILE%\.seventhwitness\settings.json
 */
public class SaveManager {
    private static final Logger LOG = Logger.getLogger(SaveManager.class.getName());
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path saveDirectory;
    private final Path saveFile;
    private final Path settingsFile;

    public SaveManager() {
        this(Paths.get(System.getProperty("user.home"), ".seventhwitness"));
    }

    public SaveManager(Path saveDirectory) {
        this.saveDirectory = saveDirectory;
        this.saveFile = saveDirectory.resolve("savegame.json");
        this.settingsFile = saveDirectory.resolve("settings.json");
    }

    public Path getSaveFilePath() {
        return saveFile;
    }

    public boolean hasSaveFile() {
        return Files.exists(saveFile);
    }

    public void saveGame(SaveData data) {
        if (data == null) {
            return;
        }
        try {
            Files.createDirectories(saveDirectory);
            Files.writeString(saveFile, GSON.toJson(data), StandardCharsets.UTF_8);
            saveSettings(data.getSettings());
        } catch (IOException ex) {
            LOG.log(Level.WARNING, "Failed to write save file: " + saveFile, ex);
        }
    }

    public SaveData loadGame() {
        if (!Files.exists(saveFile)) {
            SaveData fresh = new SaveData();
            fresh.setSettings(loadSettings());
            return fresh;
        }
        try {
            String json = Files.readString(saveFile, StandardCharsets.UTF_8);
            SaveData loaded = GSON.fromJson(json, SaveData.class);
            if (loaded == null) {
                loaded = new SaveData();
            }
            if (loaded.getSettings() == null) {
                loaded.setSettings(loadSettings());
            }
            return loaded;
        } catch (Exception ex) {
            LOG.log(Level.WARNING, "Failed to read save file, returning fresh save", ex);
            SaveData fallback = new SaveData();
            fallback.setSettings(loadSettings());
            return fallback;
        }
    }

    public void deleteSave() {
        try {
            Files.deleteIfExists(saveFile);
        } catch (IOException ex) {
            LOG.log(Level.WARNING, "Failed to delete save file", ex);
        }
    }

    public void saveSettings(GameSettings settings) {
        if (settings == null) {
            return;
        }
        try {
            Files.createDirectories(saveDirectory);
            Files.writeString(settingsFile, GSON.toJson(settings), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            LOG.log(Level.WARNING, "Failed to save settings", ex);
        }
    }

    public GameSettings loadSettings() {
        if (!Files.exists(settingsFile)) {
            return new GameSettings();
        }
        try {
            String json = Files.readString(settingsFile, StandardCharsets.UTF_8);
            GameSettings loaded = GSON.fromJson(json, GameSettings.class);
            return loaded != null ? loaded : new GameSettings();
        } catch (Exception ex) {
            LOG.log(Level.WARNING, "Failed to load settings, using defaults", ex);
            return new GameSettings();
        }
    }
}
