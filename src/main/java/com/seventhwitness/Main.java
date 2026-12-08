package com.seventhwitness;

import com.jme3.app.SimpleApplication;
import com.jme3.input.KeyInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.system.AppSettings;
import com.seventhwitness.core.GameManager;
import com.seventhwitness.core.GameState;

/**
 * Desktop entry point for THE SEVENTH WITNESS (Java 21 + jMonkeyEngine 3.8.1).
 */
public class Main extends SimpleApplication implements ActionListener {
    private static final String ACT_FWD = "MoveForward";
    private static final String ACT_BACK = "MoveBackward";
    private static final String ACT_LEFT = "MoveLeft";
    private static final String ACT_RIGHT = "MoveRight";
    private static final String ACT_SPRINT = "Sprint";
    private static final String ACT_INTERACT = "Interact";
    private static final String ACT_FLASHLIGHT = "Flashlight";
    private static final String ACT_JOURNAL = "Journal";
    private static final String ACT_INVENTORY = "Inventory";
    private static final String ACT_BOARD = "EvidenceBoard";
    private static final String ACT_PAUSE = "PauseEscape";

    private GameManager gameManager;

    public static void main(String[] args) {
        Main app = new Main();
        AppSettings settings = new AppSettings(true);
        settings.setTitle("The Seventh Witness");
        settings.setResolution(1280, 720);
        settings.setFullscreen(false);
        settings.setVSync(true);
        settings.setSamples(4);
        settings.setResizable(true);
        app.setSettings(settings);
        app.setShowSettings(false);
        app.start();
    }

    @Override
    public void simpleInitApp() {
        setDisplayStatView(false);
        setDisplayFps(false);
        flyCam.setEnabled(false);

        if (inputManager.hasMapping(INPUT_MAPPING_EXIT)) {
            inputManager.deleteMapping(INPUT_MAPPING_EXIT);
        }

        gameManager = new GameManager(this);
        gameManager.initialize();
        registerInputMappings();
    }

    private void registerInputMappings() {
        inputManager.addMapping(ACT_FWD, new KeyTrigger(KeyInput.KEY_W), new KeyTrigger(KeyInput.KEY_UP));
        inputManager.addMapping(ACT_BACK, new KeyTrigger(KeyInput.KEY_S), new KeyTrigger(KeyInput.KEY_DOWN));
        inputManager.addMapping(ACT_LEFT, new KeyTrigger(KeyInput.KEY_A), new KeyTrigger(KeyInput.KEY_LEFT));
        inputManager.addMapping(ACT_RIGHT, new KeyTrigger(KeyInput.KEY_D), new KeyTrigger(KeyInput.KEY_RIGHT));
        inputManager.addMapping(ACT_SPRINT, new KeyTrigger(KeyInput.KEY_LSHIFT), new KeyTrigger(KeyInput.KEY_RSHIFT));
        inputManager.addMapping(ACT_INTERACT, new KeyTrigger(KeyInput.KEY_E));
        inputManager.addMapping(ACT_FLASHLIGHT, new KeyTrigger(KeyInput.KEY_F));
        inputManager.addMapping(ACT_JOURNAL, new KeyTrigger(KeyInput.KEY_J));
        inputManager.addMapping(ACT_INVENTORY, new KeyTrigger(KeyInput.KEY_I));
        inputManager.addMapping(ACT_BOARD, new KeyTrigger(KeyInput.KEY_B));
        inputManager.addMapping(ACT_PAUSE, new KeyTrigger(KeyInput.KEY_ESCAPE));

        inputManager.addListener(this,
                ACT_FWD, ACT_BACK, ACT_LEFT, ACT_RIGHT, ACT_SPRINT,
                ACT_INTERACT, ACT_FLASHLIGHT, ACT_JOURNAL, ACT_INVENTORY, ACT_BOARD, ACT_PAUSE);
    }

    @Override
    public void onAction(String name, boolean isPressed, float tpf) {
        if (gameManager == null) {
            return;
        }
        if (gameManager.getState() == GameState.PUZZLE) {
            return;
        }
        switch (name) {
            case ACT_FWD -> gameManager.getPlayerController().setMoveForward(isPressed && gameManager.getState() == GameState.PLAYING);
            case ACT_BACK -> gameManager.getPlayerController().setMoveBackward(isPressed && gameManager.getState() == GameState.PLAYING);
            case ACT_LEFT -> gameManager.getPlayerController().setMoveLeft(isPressed && gameManager.getState() == GameState.PLAYING);
            case ACT_RIGHT -> gameManager.getPlayerController().setMoveRight(isPressed && gameManager.getState() == GameState.PLAYING);
            case ACT_SPRINT -> gameManager.getPlayerController().setSprinting(isPressed && gameManager.getState() == GameState.PLAYING);
            case ACT_INTERACT -> {
                if (isPressed) gameManager.triggerFocusedInteraction();
            }
            case ACT_FLASHLIGHT -> {
                if (isPressed) gameManager.toggleFlashlight();
            }
            case ACT_JOURNAL -> {
                if (isPressed) gameManager.openJournal();
            }
            case ACT_INVENTORY -> {
                if (isPressed) gameManager.openInventory();
            }
            case ACT_BOARD -> {
                if (isPressed) gameManager.openEvidenceBoard();
            }
            case ACT_PAUSE -> {
                if (isPressed) gameManager.handleEscapeKey();
            }
            default -> {}
        }
    }

    @Override
    public void simpleUpdate(float tpf) {
        if (gameManager != null) {
            gameManager.update(Math.min(tpf, 0.1f));
        }
    }
}
