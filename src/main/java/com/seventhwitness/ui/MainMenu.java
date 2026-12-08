package com.seventhwitness.ui;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.scene.Node;
import com.seventhwitness.core.GameManager;
import com.seventhwitness.core.GameSettings;
import com.seventhwitness.utilities.ProceduralTextureFactory;
import com.seventhwitness.utilities.TextWrapUtils;

import java.util.List;

/**
 * Title screen featuring New Investigation, Continue, Settings, Credits, and Exit.
 */
public class MainMenu {
    private enum SubPage { HOME, SETTINGS, CREDITS }

    private final GameManager gm;
    private final AssetManager am;
    private final BitmapFont font;
    private final int screenW;
    private final int screenH;
    private final Node root = new Node("MainMenu");
    private SubPage subPage = SubPage.HOME;

    public MainMenu(GameManager gm, AssetManager am, BitmapFont font, int screenW, int screenH) {
        this.gm = gm;
        this.am = am;
        this.font = font;
        this.screenW = screenW;
        this.screenH = screenH;
    }

    public Node getRoot() {
        return root;
    }

    public void resetToHome() {
        subPage = SubPage.HOME;
    }

    public void rebuild(List<UIWidget> widgets) {
        root.detachAllChildren();

        // Atmospheric full-screen charcoal backdrop + faint Ashwood photograph on the right
        root.attachChild(UITheme.createQuad(am, "MM_Bg", 0, 0, screenW, screenH, 0f, UITheme.BG_CHARCOAL));
        float photoW = Math.min(480f, screenW * 0.36f);
        float photoH = photoW * 0.68f;
        root.attachChild(UITheme.createTexturedQuad(
                am, "MM_Photo",
                screenW - photoW - 72f, screenH * 0.5f - photoH * 0.45f,
                photoW, photoH, 0.2f,
                ProceduralTextureFactory.getAshwoodPhotoTexture(false)));
        root.attachChild(UITheme.createQuad(am, "MM_Vignette",
                screenW - photoW - 72f, screenH * 0.5f - photoH * 0.45f,
                photoW, photoH, 0.3f,
                new com.jme3.math.ColorRGBA(0.05f, 0.05f, 0.07f, 0.42f)));

        // Left dossier strip accent
        root.attachChild(UITheme.createQuad(am, "MM_BurgundyStrip", 64f, 64f, 6f, screenH - 128f, 0.4f, UITheme.BURGUNDY));

        // Title block
        root.attachChild(UITheme.createText(font, "CASE FILE A-111  |  ASHWOOD RESIDENCY", 15f, UITheme.TEXT_GOLD, 92f, screenH - 84f, 0.5f));
        root.attachChild(UITheme.createText(font, "THE SEVENTH WITNESS", 42f, UITheme.TEXT_LIGHT, 92f, screenH - 114f, 0.5f));
        root.attachChild(UITheme.createText(font,
                "\"Six people told the police what they saw. One person told them what they needed to hear.\"",
                16f, UITheme.TEXT_MUTED, 92f, screenH - 170f, 0.5f));

        if (subPage == SubPage.HOME) {
            buildHomeButtons(widgets);
        } else if (subPage == SubPage.SETTINGS) {
            buildSettingsPanel(widgets);
        } else {
            buildCreditsPanel(widgets);
        }
    }

    private void buildHomeButtons(List<UIWidget> widgets) {
        float bx = 92f;
        float bw = 310f;
        float bh = 46f;
        float startY = screenH - 275f;
        float gap = 58f;

        UIButton newBtn = new UIButton(am, font, "New Investigation", bx, startY, bw, bh, 1f, true, gm::startNewInvestigation);
        UIButton contBtn = new UIButton(am, font, "Continue", bx, startY - gap, bw, bh, 1f, false, gm::continueInvestigation);
        contBtn.setEnabled(gm.getSaveManager().hasSaveFile());
        UIButton settingsBtn = new UIButton(am, font, "Settings", bx, startY - gap * 2f, bw, bh, 1f, false, () -> {
            subPage = SubPage.SETTINGS;
            gm.refreshCurrentUIScreen();
        });
        UIButton creditsBtn = new UIButton(am, font, "Credits", bx, startY - gap * 3f, bw, bh, 1f, false, () -> {
            subPage = SubPage.CREDITS;
            gm.refreshCurrentUIScreen();
        });
        UIButton exitBtn = new UIButton(am, font, "Exit", bx, startY - gap * 4f, bw, bh, 1f, false, gm::requestExit);

        for (UIButton b : new UIButton[]{newBtn, contBtn, settingsBtn, creditsBtn, exitBtn}) {
            root.attachChild(b.getNode());
            widgets.add(b);
        }

        String saveHint = gm.getSaveManager().hasSaveFile()
                ? "Saved Investigation Found: " + gm.getSaveManager().getSaveFilePath()
                : "No saved case file yet. Start a New Investigation.";
        root.attachChild(UITheme.createText(font, saveHint, 14f, UITheme.TEXT_MUTED, 92f, 84f, 0.5f));
    }

    private void buildSettingsPanel(List<UIWidget> widgets) {
        float px = 92f;
        float py = 110f;
        float pw = 520f;
        float ph = screenH - 320f;
        UITheme.addBorderedPanel(am, root, "SettingsPanel", px, py, pw, ph, 0.8f, UITheme.PANEL_DARK, UITheme.PANEL_BORDER);

        GameSettings s = gm.getSettings();
        root.attachChild(UITheme.createText(font, "INVESTIGATION SETTINGS", 22f, UITheme.TEXT_GOLD, px + 24f, py + ph - 26f, 1f));

        float rowY = py + ph - 82f;
        addSettingAdjuster(widgets, px + 24f, rowY,
                String.format("Mouse Sensitivity: %.2f", s.getMouseSensitivity()),
                () -> { s.setMouseSensitivity(s.getMouseSensitivity() - 0.15f); gm.applySettings(); },
                () -> { s.setMouseSensitivity(s.getMouseSensitivity() + 0.15f); gm.applySettings(); });

        rowY -= 54f;
        addSettingAdjuster(widgets, px + 24f, rowY,
                String.format("Master Volume: %d%%", Math.round(s.getMasterVolume() * 100)),
                () -> { s.setMasterVolume(s.getMasterVolume() - 0.1f); gm.applySettings(); },
                () -> { s.setMasterVolume(s.getMasterVolume() + 0.1f); gm.applySettings(); });

        rowY -= 54f;
        addSettingAdjuster(widgets, px + 24f, rowY,
                String.format("Music Volume: %d%%", Math.round(s.getMusicVolume() * 100)),
                () -> { s.setMusicVolume(s.getMusicVolume() - 0.1f); gm.applySettings(); },
                () -> { s.setMusicVolume(s.getMusicVolume() + 0.1f); gm.applySettings(); });

        rowY -= 54f;
        addSettingAdjuster(widgets, px + 24f, rowY,
                String.format("FOV: %.0f deg", s.getFov()),
                () -> { s.setFov(s.getFov() - 4f); gm.applySettings(); },
                () -> { s.setFov(s.getFov() + 4f); gm.applySettings(); });

        rowY -= 54f;
        UIButton shadowBtn = new UIButton(am, font,
                "Dynamic Shadows: " + (s.isShadowsEnabled() ? "ON" : "OFF"),
                px + 24f, rowY, 240f, 38f, 1f, false, () -> {
            s.setShadowsEnabled(!s.isShadowsEnabled());
            gm.applySettings();
            gm.refreshCurrentUIScreen();
        });
        UIButton invertBtn = new UIButton(am, font,
                "Invert Y-Axis: " + (s.isInvertY() ? "ON" : "OFF"),
                px + 276f, rowY, 210f, 38f, 1f, false, () -> {
            s.setInvertY(!s.isInvertY());
            gm.applySettings();
            gm.refreshCurrentUIScreen();
        });
        root.attachChild(shadowBtn.getNode());
        root.attachChild(invertBtn.getNode());
        widgets.add(shadowBtn);
        widgets.add(invertBtn);

        UIButton back = new UIButton(am, font, "Back to Main Menu", px + 24f, py + 20f, 220f, 40f, 1f, true, () -> {
            subPage = SubPage.HOME;
            gm.refreshCurrentUIScreen();
        });
        root.attachChild(back.getNode());
        widgets.add(back);
    }

    private void addSettingAdjuster(List<UIWidget> widgets, float x, float y, String label, Runnable dec, Runnable inc) {
        root.attachChild(UITheme.createText(font, label, 17f, UITheme.TEXT_LIGHT, x, y + 26f, 1f));
        UIButton minus = new UIButton(am, font, "-", x + 310f, y, 48f, 36f, 1f, false, () -> {
            dec.run();
            gm.refreshCurrentUIScreen();
        });
        UIButton plus = new UIButton(am, font, "+", x + 370f, y, 48f, 36f, 1f, false, () -> {
            inc.run();
            gm.refreshCurrentUIScreen();
        });
        root.attachChild(minus.getNode());
        root.attachChild(plus.getNode());
        widgets.add(minus);
        widgets.add(plus);
    }

    private void buildCreditsPanel(List<UIWidget> widgets) {
        float px = 92f;
        float py = 110f;
        float pw = 540f;
        float ph = screenH - 320f;
        UITheme.addBorderedPanel(am, root, "CreditsPanel", px, py, pw, ph, 0.8f, UITheme.PANEL_DARK, UITheme.PANEL_BORDER);

        root.attachChild(UITheme.createText(font, "CREDITS", 22f, UITheme.TEXT_GOLD, px + 24f, py + ph - 26f, 1f));
        String body = TextWrapUtils.wrap(
                "THE SEVENTH WITNESS\n\n"
                        + "A First-Person 3D Detective Mystery built in Java 21 & jMonkeyEngine 3.\n\n"
                        + "Key Cast:\n"
                        + "- Alex Rowan (Independent Researcher)\n"
                        + "- Elena Vale (Research Analyst)\n"
                        + "- Evelyn D'Souza, Raghav Menon, Maya Sen\n"
                        + "- Thomas Reed, Daniel Price, Noor Patel\n"
                        + "- Inspector Dev Malhotra\n\n"
                        + "Procedural 3D Environments, OpenAL Synthesized Audio, and Local JSON Case Persistence.",
                56);
        BitmapText bt = UITheme.createText(font, body, 16f, UITheme.TEXT_LIGHT, px + 24f, py + ph - 68f, 1f);
        root.attachChild(bt);

        UIButton back = new UIButton(am, font, "Back to Main Menu", px + 24f, py + 20f, 220f, 40f, 1f, true, () -> {
            subPage = SubPage.HOME;
            gm.refreshCurrentUIScreen();
        });
        root.attachChild(back.getNode());
        widgets.add(back);
    }
}
