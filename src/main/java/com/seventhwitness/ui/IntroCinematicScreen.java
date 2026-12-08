package com.seventhwitness.ui;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.scene.Node;
import com.seventhwitness.core.GameManager;
import com.seventhwitness.utilities.ProceduralTextureFactory;
import com.seventhwitness.utilities.TextWrapUtils;

import java.util.List;

/**
 * Intro cinematic screen showing the anonymous envelope, Ashwood photograph,
 * closure photocopy, and handwritten note before entering Level 1.
 */
public class IntroCinematicScreen {
    private final GameManager gm;
    private final AssetManager am;
    private final BitmapFont font;
    private final int screenW;
    private final int screenH;
    private final Node root = new Node("IntroCinematic");

    public IntroCinematicScreen(GameManager gm, AssetManager am, BitmapFont font, int screenW, int screenH) {
        this.gm = gm;
        this.am = am;
        this.font = font;
        this.screenW = screenW;
        this.screenH = screenH;
    }

    public Node getRoot() {
        return root;
    }

    public void rebuild(List<UIWidget> widgets) {
        root.detachAllChildren();
        root.attachChild(UITheme.createQuad(am, "IntroBg", 0, 0, screenW, screenH, 0f, UITheme.BG_CHARCOAL));

        float pw = Math.min(860f, screenW - 120f);
        float ph = Math.min(540f, screenH - 100f);
        float px = (screenW - pw) / 2f;
        float py = (screenH - ph) / 2f;

        UITheme.addBorderedPanel(am, root, "IntroCard", px, py, pw, ph, 0.2f, UITheme.PANEL_DARK, UITheme.PANEL_BORDER);
        root.attachChild(UITheme.createText(font, "SEVEN YEARS LATER — ANONYMOUS DELIVERY", 22f, UITheme.TEXT_GOLD, px + 32f, py + ph - 34f, 0.5f));

        // Ashwood Photo preview
        root.attachChild(UITheme.createTexturedQuad(
                am, "IntroPhoto", px + 32f, py + ph - 258f, 260f, 180f, 0.5f,
                ProceduralTextureFactory.getAshwoodPhotoTexture(false)));

        String introText = TextWrapUtils.wrap(
                "Seven years ago, Elena Vale, a 24-year-old research analyst, vanished from Ashwood Residency. "
                        + "Six witnesses gave accounts riddled with gaps, and the police closed the case as a voluntary departure.\n\n"
                        + "Tonight, an untraced envelope arrives at your door containing this old photograph of Ashwood Residency, "
                        + "a photocopy of the closure report, and a handwritten note:\n\n"
                        + "\"Six people told the police what they saw. One person told them what they needed to hear. Find the seventh witness.\"",
                52);
        root.attachChild(UITheme.createText(font, introText, 17f, UITheme.TEXT_LIGHT, px + 318f, py + ph - 82f, 0.5f));

        UIButton beginBtn = new UIButton(am, font, "Enter Municipal Records Archive",
                px + pw - 332f, py + 28f, 300f, 44f, 0.8f, true, gm::beginLevelAfterIntro);
        root.attachChild(beginBtn.getNode());
        widgets.add(beginBtn);
    }
}
