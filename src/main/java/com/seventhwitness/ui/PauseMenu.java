package com.seventhwitness.ui;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.scene.Node;
import com.seventhwitness.core.GameManager;
import com.seventhwitness.core.GameSettings;

import java.util.List;

/**
 * Pause menu allowing save, resume, settings adjustment, main menu return, and exit.
 */
public class PauseMenu {
    private final GameManager gm;
    private final AssetManager am;
    private final BitmapFont font;
    private final int screenW;
    private final int screenH;
    private final Node root = new Node("PauseMenu");
    private boolean showSettings = false;

    public PauseMenu(GameManager gm, AssetManager am, BitmapFont font, int screenW, int screenH) {
        this.gm = gm;
        this.am = am;
        this.font = font;
        this.screenW = screenW;
        this.screenH = screenH;
    }

    public void reset() {
        showSettings = false;
    }

    public Node getRoot() {
        return root;
    }

    public void rebuild(List<UIWidget> widgets) {
        root.detachAllChildren();
        root.attachChild(UITheme.createQuad(am, "PauseDim", 0, 0, screenW, screenH, 2f,
                new com.jme3.math.ColorRGBA(0.03f, 0.03f, 0.04f, 0.78f)));

        float pw = showSettings ? 480f : 380f;
        float ph = showSettings ? 420f : 390f;
        float px = (screenW - pw) / 2f;
        float py = (screenH - ph) / 2f;

        UITheme.addBorderedPanel(am, root, "PausePanel", px, py, pw, ph, 2.2f, UITheme.BG_CHARCOAL, UITheme.BURGUNDY);
        root.attachChild(UITheme.createText(font, showSettings ? "SETTINGS" : "INVESTIGATION PAUSED",
                22f, UITheme.TEXT_GOLD, px + 26f, py + ph - 28f, 2.5f));

        if (!showSettings) {
            float bx = px + 34f;
            float bw = pw - 68f;
            float y = py + ph - 102f;
            UIButton resumeBtn = new UIButton(am, font, "Resume Investigation", bx, y, bw, 44f, 2.5f, true, gm::closeOverlayToPlaying);
            UIButton saveBtn = new UIButton(am, font, "Save Progress", bx, y - 56f, bw, 44f, 2.5f, false, () -> {
                gm.saveProgress();
                gm.closeOverlayToPlaying();
                gm.showToast("Investigation saved to " + gm.getSaveManager().getSaveFilePath());
            });
            UIButton settingsBtn = new UIButton(am, font, "Settings", bx, y - 112f, bw, 44f, 2.5f, false, () -> {
                showSettings = true;
                gm.refreshCurrentUIScreen();
            });
            UIButton menuBtn = new UIButton(am, font, "Return to Main Menu", bx, y - 168f, bw, 44f, 2.5f, false, gm::returnToMainMenu);
            UIButton exitBtn = new UIButton(am, font, "Exit Game", bx, y - 224f, bw, 44f, 2.5f, false, gm::requestExit);

            for (UIButton b : new UIButton[]{resumeBtn, saveBtn, settingsBtn, menuBtn, exitBtn}) {
                root.attachChild(b.getNode());
                widgets.add(b);
            }
        } else {
            GameSettings s = gm.getSettings();
            addRow(widgets, px + 28f, py + ph - 100f,
                    String.format("Mouse Sensitivity: %.2f", s.getMouseSensitivity()),
                    () -> { s.setMouseSensitivity(s.getMouseSensitivity() - 0.15f); gm.applySettings(); },
                    () -> { s.setMouseSensitivity(s.getMouseSensitivity() + 0.15f); gm.applySettings(); });
            addRow(widgets, px + 28f, py + ph - 160f,
                    String.format("Master Volume: %d%%", Math.round(s.getMasterVolume() * 100)),
                    () -> { s.setMasterVolume(s.getMasterVolume() - 0.1f); gm.applySettings(); },
                    () -> { s.setMasterVolume(s.getMasterVolume() + 0.1f); gm.applySettings(); });
            addRow(widgets, px + 28f, py + ph - 220f,
                    String.format("Music Volume: %d%%", Math.round(s.getMusicVolume() * 100)),
                    () -> { s.setMusicVolume(s.getMusicVolume() - 0.1f); gm.applySettings(); },
                    () -> { s.setMusicVolume(s.getMusicVolume() + 0.1f); gm.applySettings(); });

            UIButton shadowBtn = new UIButton(am, font, "Shadows: " + (s.isShadowsEnabled() ? "ON" : "OFF"),
                    px + 28f, py + ph - 285f, 200f, 38f, 2.6f, false, () -> {
                s.setShadowsEnabled(!s.isShadowsEnabled());
                gm.applySettings();
                gm.refreshCurrentUIScreen();
            });
            UIButton backBtn = new UIButton(am, font, "Back", px + 28f, py + 24f, 160f, 38f, 2.6f, true, () -> {
                showSettings = false;
                gm.refreshCurrentUIScreen();
            });
            root.attachChild(shadowBtn.getNode());
            root.attachChild(backBtn.getNode());
            widgets.add(shadowBtn);
            widgets.add(backBtn);
        }
    }

    private void addRow(List<UIWidget> widgets, float x, float y, String label, Runnable dec, Runnable inc) {
        root.attachChild(UITheme.createText(font, label, 16f, UITheme.TEXT_LIGHT, x, y + 26f, 2.6f));
        UIButton m = new UIButton(am, font, "-", x + 285f, y, 48f, 36f, 2.6f, false, () -> {
            dec.run();
            gm.refreshCurrentUIScreen();
        });
        UIButton p = new UIButton(am, font, "+", x + 345f, y, 48f, 36f, 2.6f, false, () -> {
            inc.run();
            gm.refreshCurrentUIScreen();
        });
        root.attachChild(m.getNode());
        root.attachChild(p.getNode());
        widgets.add(m);
        widgets.add(p);
    }
}
