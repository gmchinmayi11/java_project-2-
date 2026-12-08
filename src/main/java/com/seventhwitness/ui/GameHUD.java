package com.seventhwitness.ui;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.seventhwitness.core.GameManager;
import com.seventhwitness.levels.LevelMetadata;

/**
 * Clean first-person HUD showing crosshair, interaction prompt, current objective,
 * flashlight state, and toast feedback.
 */
public class GameHUD {
    private final GameManager gm;
    private final AssetManager am;
    private final BitmapFont font;
    private final int screenW;
    private final int screenH;
    private final Node root = new Node("GameHUD");

    private BitmapText levelHeaderText;
    private BitmapText objectiveText;
    private BitmapText promptText;
    private Geometry promptBg;
    private BitmapText statusRightText;
    private BitmapText toastText;
    private Geometry toastBg;
    private float toastTimer = 0f;

    public GameHUD(GameManager gm, AssetManager am, BitmapFont font, int screenW, int screenH) {
        this.gm = gm;
        this.am = am;
        this.font = font;
        this.screenW = screenW;
        this.screenH = screenH;
    }

    public Node getRoot() {
        return root;
    }

    public void showToast(String msg) {
        if (msg == null || msg.isBlank()) {
            return;
        }
        toastTimer = 4.2f;
        if (toastText != null) {
            toastText.setText(msg);
            float tw = toastText.getLineWidth();
            toastText.setLocalTranslation((screenW - tw) / 2f, screenH - 114f, 1.2f);
            toastBg.setLocalTranslation((screenW - (tw + 36f)) / 2f, screenH - 140f, 1.1f);
            toastBg.setLocalScale((tw + 36f) / 100f, 1f, 1f);
            toastBg.setCullHint(Geometry.CullHint.Never);
            toastText.setCullHint(Geometry.CullHint.Never);
        }
    }

    public void rebuild() {
        root.detachAllChildren();

        // Crosshair dot
        root.attachChild(UITheme.createQuad(am, "Crosshair",
                screenW / 2f - 2.5f, screenH / 2f - 2.5f, 5f, 5f, 1f,
                new ColorRGBA(0.95f, 0.92f, 0.85f, 0.85f)));

        // Top-left level & objective header
        LevelMetadata meta = gm.getCurrentLevelMetadata();
        root.attachChild(UITheme.createQuad(am, "TopBarBg", 20f, screenH - 78f, 560f, 58f, 0.5f,
                new ColorRGBA(0.06f, 0.065f, 0.08f, 0.78f)));
        root.attachChild(UITheme.createQuad(am, "TopBarAccent", 20f, screenH - 78f, 4f, 58f, 0.6f, UITheme.BURGUNDY));

        levelHeaderText = UITheme.createText(font, meta.getTitle().toUpperCase(), 16f, UITheme.TEXT_GOLD, 34f, screenH - 28f, 0.8f);
        objectiveText = UITheme.createText(font, meta.getLocationName(), 14f, UITheme.TEXT_LIGHT, 34f, screenH - 50f, 0.8f);
        root.attachChild(levelHeaderText);
        root.attachChild(objectiveText);

        // Top-right quick controls & status
        root.attachChild(UITheme.createQuad(am, "RightBarBg", screenW - 350f, screenH - 58f, 330f, 38f, 0.5f,
                new ColorRGBA(0.06f, 0.065f, 0.08f, 0.78f)));
        statusRightText = UITheme.createText(font, "", 14f, UITheme.TEXT_MUTED, screenW - 336f, screenH - 32f, 0.8f);
        root.attachChild(statusRightText);

        // Bottom controls reminder
        root.attachChild(UITheme.createText(font,
                "[WASD] Move  |  [Shift] Sprint  |  [E] Interact  |  [F] Flashlight  |  [J] Journal  |  [I] Inventory  |  [B] Board  |  [ESC] Pause",
                13f, new ColorRGBA(0.82f, 0.80f, 0.76f, 0.75f), 24f, 26f, 0.8f));

        // Center-bottom interaction prompt
        promptBg = UITheme.createQuad(am, "PromptBg", screenW / 2f - 180f, screenH * 0.34f, 360f, 36f, 0.7f,
                new ColorRGBA(0.06f, 0.065f, 0.08f, 0.86f));
        promptBg.setCullHint(Geometry.CullHint.Always);
        promptText = UITheme.createText(font, "", 17f, UITheme.TEXT_GOLD, screenW / 2f - 160f, screenH * 0.34f + 26f, 0.9f);
        promptText.setCullHint(Geometry.CullHint.Always);
        root.attachChild(promptBg);
        root.attachChild(promptText);

        // Toast notification banner
        toastBg = UITheme.createQuad(am, "ToastBg", screenW / 2f - 50f, screenH - 140f, 100f, 34f, 1.1f, UITheme.BURGUNDY);
        toastText = UITheme.createText(font, "", 15f, UITheme.TEXT_LIGHT, 0f, 0f, 1.2f);
        toastBg.setCullHint(Geometry.CullHint.Always);
        toastText.setCullHint(Geometry.CullHint.Always);
        root.attachChild(toastBg);
        root.attachChild(toastText);
    }

    public void update(float tpf) {
        if (statusRightText != null) {
            int evCount = gm.getEvidenceManager().getCollectedCount();
            int solved = gm.getPuzzleManager().countSolvedForLevel(gm.getCurrentLevelNumber());
            String flash = gm.getPlayerController().isFlashlightOn() ? "ON" : "OFF";
            statusRightText.setText(String.format("Puzzles: %d/3  |  Evidence: %d  |  Light: %s", solved, evCount, flash));
        }

        String prompt = gm.getInteractionManager().getFocusedPrompt();
        if (promptText != null && promptBg != null) {
            if (prompt != null && !prompt.isEmpty()) {
                promptText.setText(prompt);
                float tw = promptText.getLineWidth();
                promptText.setLocalTranslation((screenW - tw) / 2f, screenH * 0.34f + 26f, 0.9f);
                promptBg.setLocalTranslation((screenW - (tw + 36f)) / 2f, screenH * 0.34f, 0.7f);
                promptBg.setLocalScale((tw + 36f) / 360f, 1f, 1f);
                promptBg.setCullHint(Geometry.CullHint.Never);
                promptText.setCullHint(Geometry.CullHint.Never);
            } else {
                promptBg.setCullHint(Geometry.CullHint.Always);
                promptText.setCullHint(Geometry.CullHint.Always);
            }
        }

        if (toastTimer > 0f) {
            toastTimer -= tpf;
            if (toastTimer <= 0f && toastBg != null && toastText != null) {
                toastBg.setCullHint(Geometry.CullHint.Always);
                toastText.setCullHint(Geometry.CullHint.Always);
            }
        }
    }
}
