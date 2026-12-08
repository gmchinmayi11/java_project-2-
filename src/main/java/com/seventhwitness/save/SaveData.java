package com.seventhwitness.save;

import com.seventhwitness.core.GameSettings;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Serializable save-game state persisted locally in JSON format.
 */
public class SaveData {
    private int currentLevel = 1;
    private int highestUnlockedLevel = 1;
    private boolean gameCompleted = false;
    private boolean introSeen = false;

    private float playerX = 0.0f;
    private float playerY = 1.68f;
    private float playerZ = 4.0f;
    private float playerYaw = 0.0f;

    private Set<String> collectedEvidenceIds = new LinkedHashSet<>();
    private Set<String> solvedPuzzleIds = new LinkedHashSet<>();
    private Set<String> unlockedAreaIds = new LinkedHashSet<>();
    private Set<String> completedDialogueIds = new LinkedHashSet<>();
    private List<String> journalNotes = new ArrayList<>();
    private List<String> discoveredConnectionIds = new ArrayList<>();
    private GameSettings settings = new GameSettings();

    public int getCurrentLevel() {
        return currentLevel;
    }

    public void setCurrentLevel(int currentLevel) {
        this.currentLevel = Math.max(1, Math.min(5, currentLevel));
    }

    public int getHighestUnlockedLevel() {
        return highestUnlockedLevel;
    }

    public void setHighestUnlockedLevel(int highestUnlockedLevel) {
        this.highestUnlockedLevel = Math.max(1, Math.min(5, highestUnlockedLevel));
    }

    public boolean isGameCompleted() {
        return gameCompleted;
    }

    public void setGameCompleted(boolean gameCompleted) {
        this.gameCompleted = gameCompleted;
    }

    public boolean isIntroSeen() {
        return introSeen;
    }

    public void setIntroSeen(boolean introSeen) {
        this.introSeen = introSeen;
    }

    public float getPlayerX() {
        return playerX;
    }

    public void setPlayerX(float playerX) {
        this.playerX = playerX;
    }

    public float getPlayerY() {
        return playerY;
    }

    public void setPlayerY(float playerY) {
        this.playerY = playerY;
    }

    public float getPlayerZ() {
        return playerZ;
    }

    public void setPlayerZ(float playerZ) {
        this.playerZ = playerZ;
    }

    public float getPlayerYaw() {
        return playerYaw;
    }

    public void setPlayerYaw(float playerYaw) {
        this.playerYaw = playerYaw;
    }

    public Set<String> getCollectedEvidenceIds() {
        return collectedEvidenceIds;
    }

    public void setCollectedEvidenceIds(Set<String> collectedEvidenceIds) {
        this.collectedEvidenceIds = collectedEvidenceIds != null ? collectedEvidenceIds : new LinkedHashSet<>();
    }

    public Set<String> getSolvedPuzzleIds() {
        return solvedPuzzleIds;
    }

    public void setSolvedPuzzleIds(Set<String> solvedPuzzleIds) {
        this.solvedPuzzleIds = solvedPuzzleIds != null ? solvedPuzzleIds : new LinkedHashSet<>();
    }

    public Set<String> getUnlockedAreaIds() {
        return unlockedAreaIds;
    }

    public void setUnlockedAreaIds(Set<String> unlockedAreaIds) {
        this.unlockedAreaIds = unlockedAreaIds != null ? unlockedAreaIds : new LinkedHashSet<>();
    }

    public Set<String> getCompletedDialogueIds() {
        return completedDialogueIds;
    }

    public void setCompletedDialogueIds(Set<String> completedDialogueIds) {
        this.completedDialogueIds = completedDialogueIds != null ? completedDialogueIds : new LinkedHashSet<>();
    }

    public List<String> getJournalNotes() {
        return journalNotes;
    }

    public void setJournalNotes(List<String> journalNotes) {
        this.journalNotes = journalNotes != null ? journalNotes : new ArrayList<>();
    }

    public List<String> getDiscoveredConnectionIds() {
        return discoveredConnectionIds;
    }

    public void setDiscoveredConnectionIds(List<String> discoveredConnectionIds) {
        this.discoveredConnectionIds = discoveredConnectionIds != null ? discoveredConnectionIds : new ArrayList<>();
    }

    public GameSettings getSettings() {
        return settings;
    }

    public void setSettings(GameSettings settings) {
        this.settings = settings != null ? settings : new GameSettings();
    }
}
