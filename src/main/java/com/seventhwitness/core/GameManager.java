package com.seventhwitness.core;

import com.jme3.app.SimpleApplication;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import com.seventhwitness.audio.AudioManager;
import com.seventhwitness.dialogue.DialogueManager;
import com.seventhwitness.evidence.EvidenceManager;
import com.seventhwitness.evidence.InvestigationJournal;
import com.seventhwitness.interaction.InteractionManager;
import com.seventhwitness.levels.BaseLevel;
import com.seventhwitness.levels.LevelManager;
import com.seventhwitness.levels.LevelMetadata;
import com.seventhwitness.player.PlayerController;
import com.seventhwitness.puzzles.PuzzleDefinition;
import com.seventhwitness.puzzles.PuzzleManager;
import com.seventhwitness.puzzles.PuzzleResult;
import com.seventhwitness.save.SaveData;
import com.seventhwitness.save.SaveManager;
import com.seventhwitness.ui.UIManager;
import com.seventhwitness.world.WorldManager;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Central game orchestrator connecting world, levels, player, puzzles,
 * evidence, dialogue, audio, save/load, and UI screens.
 */
public class GameManager {
    private final SimpleApplication app;
    private final SaveManager saveManager = new SaveManager();
    private final AudioManager audioManager = new AudioManager();
    private final EvidenceManager evidenceManager = new EvidenceManager();
    private final InvestigationJournal journal = new InvestigationJournal();
    private final PuzzleManager puzzleManager = new PuzzleManager();
    private final DialogueManager dialogueManager = new DialogueManager();
    private final InteractionManager interactionManager = new InteractionManager();
    private final LevelManager levelManager = new LevelManager();

    private WorldManager worldManager;
    private PlayerController playerController;
    private UIManager uiManager;

    private GameSettings settings;
    private GameState state = GameState.MAIN_MENU;
    private int currentLevelNumber = 1;
    private int highestUnlockedLevel = 1;
    private boolean gameCompleted = false;
    private boolean introSeen = false;
    private final Set<String> unlockedAreas = new LinkedHashSet<>();

    public GameManager(SimpleApplication app) {
        this.app = app;
    }

    public void initialize() {
        this.settings = saveManager.loadSettings();
        this.worldManager = new WorldManager(app.getAssetManager(), app.getViewPort(), app.getRootNode());
        this.playerController = new PlayerController(app.getCamera(), worldManager.getCollisionWorld());
        this.audioManager.initialize(app.getRootNode(), settings);
        this.uiManager = new UIManager(
                this,
                app.getAssetManager(),
                app.getGuiNode(),
                app.getInputManager(),
                app.getCamera().getWidth(),
                app.getCamera().getHeight()
        );

        applySettings();
        loadLevelScene(1, true);
        setState(GameState.MAIN_MENU);
        audioManager.startAmbienceAndMusic();
    }

    public void update(float tpf) {
        if (state == GameState.PLAYING) {
            playerController.update(tpf, app.getCamera(), settings, audioManager);
            interactionManager.update(tpf, app.getCamera());
        } else if (state == GameState.DIALOGUE) {
            interactionManager.update(tpf, app.getCamera());
        }
        uiManager.update(tpf);
    }

    public void setState(GameState newState) {
        this.state = newState;
        if (newState != GameState.PLAYING && playerController != null) {
            playerController.clearMovementFlags();
        }
        if (uiManager != null) {
            uiManager.showState(newState);
        }
    }

    public GameState getState() {
        return state;
    }

    public void refreshCurrentUIScreen() {
        if (uiManager != null) {
            uiManager.showState(state);
        }
    }

    public void startNewInvestigation() {
        saveManager.deleteSave();
        evidenceManager.loadCollectedIds(Set.of());
        puzzleManager.loadSolvedIds(Set.of());
        dialogueManager.loadCompletedIds(Set.of());
        journal.loadNotes(List.of());
        unlockedAreas.clear();
        currentLevelNumber = 1;
        highestUnlockedLevel = 1;
        gameCompleted = false;
        introSeen = false;

        // Player begins with the Anonymous Envelope items in record once entering Level 1
        loadLevelScene(1, true);
        setState(GameState.INTRO_CINEMATIC);
    }

    public void beginLevelAfterIntro() {
        introSeen = true;
        evidenceManager.collect("EV_ANONYMOUS_ENVELOPE");
        evidenceManager.collect("EV_ASHWOOD_OLD_PHOTO");
        saveProgress();
        worldManager.getLightingRig().fadeIn();
        setState(GameState.PLAYING);
        showToast("Objective: Speak with Evelyn D'Souza and locate Case File A-111.");
    }

    public void continueInvestigation() {
        SaveData data = saveManager.loadGame();
        this.settings = data.getSettings() != null ? data.getSettings() : saveManager.loadSettings();
        applySettings();

        this.currentLevelNumber = data.getCurrentLevel();
        this.highestUnlockedLevel = data.getHighestUnlockedLevel();
        this.gameCompleted = data.isGameCompleted();
        this.introSeen = data.isIntroSeen();
        this.evidenceManager.loadCollectedIds(data.getCollectedEvidenceIds());
        this.puzzleManager.loadSolvedIds(data.getSolvedPuzzleIds());
        this.dialogueManager.loadCompletedIds(data.getCompletedDialogueIds());
        this.journal.loadNotes(data.getJournalNotes());
        this.unlockedAreas.clear();
        this.unlockedAreas.addAll(data.getUnlockedAreaIds());

        loadLevelScene(currentLevelNumber, false);
        playerController.spawnAt(new Vector3f(data.getPlayerX(), 0f, data.getPlayerZ()), data.getPlayerYaw());
        worldManager.getLightingRig().fadeIn();
        setState(GameState.PLAYING);
        showToast("Resumed: " + getCurrentLevelMetadata().getTitle());
    }

    public void advanceToLevel(int levelNumber) {
        if (levelNumber < 1 || levelNumber > 5) {
            return;
        }
        currentLevelNumber = levelNumber;
        if (levelNumber > highestUnlockedLevel) {
            highestUnlockedLevel = levelNumber;
        }
        loadLevelScene(levelNumber, true);
        saveProgress();
        worldManager.getLightingRig().fadeIn();
        setState(GameState.PLAYING);
        showToast(getCurrentLevelMetadata().getTitle() + " — " + getCurrentLevelMetadata().getLocationName());

        if (levelNumber == 5 && !dialogueManager.hasCompleted("DLG_LEVEL5_BRIEFING")) {
            startDialogue("DLG_LEVEL5_BRIEFING");
        }
    }

    private void loadLevelScene(int levelNumber, boolean resetSpawn) {
        BaseLevel level = levelManager.getLevel(levelNumber);
        Node levelRoot = worldManager.resetForLevel("Level_" + levelNumber);
        interactionManager.reset(levelRoot);
        level.build(
                app.getAssetManager(),
                levelRoot,
                worldManager.getCollisionWorld(),
                worldManager.getLightingRig(),
                interactionManager,
                settings
        );
        playerController.attachFlashlight(app.getRootNode());
        if (resetSpawn) {
            LevelMetadata meta = level.getMetadata();
            playerController.spawnAt(meta.getSpawnPosition(), meta.getSpawnYaw());
        }
    }

    public void saveProgress() {
        SaveData data = new SaveData();
        data.setCurrentLevel(currentLevelNumber);
        data.setHighestUnlockedLevel(highestUnlockedLevel);
        data.setGameCompleted(gameCompleted);
        data.setIntroSeen(introSeen);
        data.setPlayerX(playerController.getPosition().x);
        data.setPlayerY(1.68f);
        data.setPlayerZ(playerController.getPosition().z);
        data.setPlayerYaw(playerController.getCameraController().getYaw());
        data.getCollectedEvidenceIds().addAll(evidenceManager.getCollectedIds());
        data.getSolvedPuzzleIds().addAll(puzzleManager.getSolvedIds());
        data.getUnlockedAreaIds().addAll(unlockedAreas);
        data.getCompletedDialogueIds().addAll(dialogueManager.getCompletedIds());
        data.getJournalNotes().addAll(journal.getNotes());
        data.setSettings(settings);
        saveManager.saveGame(data);
    }

    public void returnToMainMenu() {
        if (introSeen) {
            saveProgress();
        }
        uiManager.getMainMenu().resetToHome();
        uiManager.getPauseMenu().reset();
        setState(GameState.MAIN_MENU);
    }

    public void requestExit() {
        if (state == GameState.PLAYING || state == GameState.PAUSE) {
            saveProgress();
        }
        app.stop();
    }

    public void applySettings() {
        saveManager.saveSettings(settings);
        audioManager.applyVolumes();
        if (playerController != null) {
            playerController.getCameraController().applyFov(settings.getFov());
        }
        if (worldManager != null) {
            worldManager.getLightingRig().updateShadowSettings(settings);
        }
    }

    // --- Interaction & Overlay Flows ---

    public void triggerFocusedInteraction() {
        if (state == GameState.PLAYING) {
            interactionManager.triggerFocused(this);
        }
    }

    public void toggleFlashlight() {
        if (state == GameState.PLAYING) {
            playerController.toggleFlashlight(app.getRootNode(), audioManager);
        }
    }

    public void openJournal() {
        if (state == GameState.PLAYING || state == GameState.EVIDENCE_BOARD) {
            audioManager.playPaper();
            setState(GameState.JOURNAL);
        } else if (state == GameState.JOURNAL) {
            closeOverlayToPlaying();
        }
    }

    public void openInventory() {
        if (state == GameState.PLAYING) {
            audioManager.playPaper();
            setState(GameState.EVIDENCE_INSPECT);
        } else if (state == GameState.EVIDENCE_INSPECT) {
            closeOverlayToPlaying();
        }
    }

    public void openEvidenceBoard() {
        if (state == GameState.PLAYING || state == GameState.JOURNAL) {
            audioManager.playPaper();
            setState(GameState.EVIDENCE_BOARD);
        } else if (state == GameState.EVIDENCE_BOARD) {
            closeOverlayToPlaying();
        }
    }

    public void handleEscapeKey() {
        if (state == GameState.PLAYING) {
            uiManager.getPauseMenu().reset();
            setState(GameState.PAUSE);
        } else if (state == GameState.PAUSE
                || state == GameState.JOURNAL
                || state == GameState.EVIDENCE_INSPECT
                || state == GameState.EVIDENCE_BOARD
                || state == GameState.PUZZLE) {
            closeOverlayToPlaying();
        }
    }

    public void closeOverlayToPlaying() {
        setState(GameState.PLAYING);
    }

    public void collectAndInspectEvidence(String evidenceId) {
        boolean newlyAdded = evidenceManager.collect(evidenceId);
        uiManager.getEvidenceInspectScreen().setSelectedEvidenceId(evidenceId);
        setState(GameState.EVIDENCE_INSPECT);
        if (newlyAdded) {
            saveProgress();
        }
    }

    public void startDialogue(String sequenceId) {
        dialogueManager.start(sequenceId, evidenceManager, journal);
        if (dialogueManager.isActive()) {
            setState(GameState.DIALOGUE);
        }
    }

    public void advanceDialogue() {
        if (!dialogueManager.isActive()) {
            setState(GameState.PLAYING);
            return;
        }
        boolean stillActive = dialogueManager.advance(evidenceManager, journal);
        if (stillActive) {
            refreshCurrentUIScreen();
        } else {
            saveProgress();
            setState(GameState.PLAYING);
        }
    }

    public void selectDialogueChoice(int index) {
        boolean stillActive = dialogueManager.selectChoice(index, evidenceManager, journal);
        if (stillActive) {
            refreshCurrentUIScreen();
        } else {
            saveProgress();
            setState(GameState.PLAYING);
        }
    }

    public void openPuzzle(String puzzleId) {
        uiManager.getPuzzleScreen().openPuzzle(puzzleId);
        setState(GameState.PUZZLE);
    }

    public PuzzleResult submitPuzzleText(String puzzleId, String text) {
        return puzzleManager.submitTextOrChoice(puzzleId, text);
    }

    public PuzzleResult submitPuzzleChoice(String puzzleId, int index) {
        return puzzleManager.submitChoiceIndex(puzzleId, index);
    }

    public PuzzleResult submitPuzzleSequence(String puzzleId, List<Integer> order) {
        return puzzleManager.submitSequence(puzzleId, order);
    }

    public void onPuzzleSolvedFlow(PuzzleDefinition def) {
        if (def == null) {
            return;
        }
        audioManager.playPuzzleSolved();
        if (def.getRewardEvidenceId() != null) {
            evidenceManager.collect(def.getRewardEvidenceId());
        }
        if (def.getRewardJournalNote() != null) {
            journal.addNote(def.getRewardJournalNote());
        }
        if (def.getUnlockAreaId() != null) {
            unlockedAreas.add(def.getUnlockAreaId());
            if ("LEVEL_2_UNLOCKED".equals(def.getUnlockAreaId())) highestUnlockedLevel = Math.max(highestUnlockedLevel, 2);
            if ("LEVEL_3_UNLOCKED".equals(def.getUnlockAreaId())) highestUnlockedLevel = Math.max(highestUnlockedLevel, 3);
            if ("LEVEL_4_UNLOCKED".equals(def.getUnlockAreaId())) highestUnlockedLevel = Math.max(highestUnlockedLevel, 4);
            if ("LEVEL_5_UNLOCKED".equals(def.getUnlockAreaId())) highestUnlockedLevel = Math.max(highestUnlockedLevel, 5);
        }

        if ("L4_AUDIO_RECONSTRUCTION".equals(def.getId())) {
            audioManager.playRecording();
        }

        if ("ENDING_UNLOCKED".equals(def.getUnlockAreaId())) {
            gameCompleted = true;
            saveProgress();
            uiManager.getEndingScreen().reset();
            setState(GameState.ENDING);
            return;
        }

        saveProgress();
        setState(GameState.PLAYING);
        showToast(def.getCompletionMessage());
    }

    public boolean isAreaUnlocked(String areaId) {
        return unlockedAreas.contains(areaId);
    }

    public void showToast(String message) {
        if (uiManager != null && uiManager.getGameHUD() != null) {
            uiManager.getGameHUD().showToast(message);
        }
    }

    public LevelMetadata getCurrentLevelMetadata() {
        return levelManager.getLevel(currentLevelNumber).getMetadata();
    }

    public int getCurrentLevelNumber() {
        return currentLevelNumber;
    }

    public int getHighestUnlockedLevel() {
        return highestUnlockedLevel;
    }

    public GameSettings getSettings() {
        return settings;
    }

    public SaveManager getSaveManager() {
        return saveManager;
    }

    public AudioManager getAudioManager() {
        return audioManager;
    }

    public EvidenceManager getEvidenceManager() {
        return evidenceManager;
    }

    public InvestigationJournal getJournal() {
        return journal;
    }

    public PuzzleManager getPuzzleManager() {
        return puzzleManager;
    }

    public DialogueManager getDialogueManager() {
        return dialogueManager;
    }

    public InteractionManager getInteractionManager() {
        return interactionManager;
    }

    public PlayerController getPlayerController() {
        return playerController;
    }
}
