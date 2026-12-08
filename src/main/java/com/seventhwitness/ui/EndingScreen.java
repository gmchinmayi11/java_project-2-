package com.seventhwitness.ui;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.scene.Node;
import com.seventhwitness.core.GameManager;
import com.seventhwitness.utilities.ProceduralTextureFactory;
import com.seventhwitness.utilities.TextWrapUtils;

import java.util.List;

/**
 * Canonical 4-stage Ending Sequence:
 * 1) Alex Rowan's Original Sealed Statement
 * 2) Elena Vale's Final Recording + Chime
 * 3) Photograph of Alex and Elena outside Ashwood + Back Inscription
 * 4) Final Case Closure & Credits
 */
public class EndingScreen {
    private final GameManager gm;
    private final AssetManager am;
    private final BitmapFont font;
    private final int screenW;
    private final int screenH;
    private final Node root = new Node("EndingScreen");
    private int stage = 0;

    public EndingScreen(GameManager gm, AssetManager am, BitmapFont font, int screenW, int screenH) {
        this.gm = gm;
        this.am = am;
        this.font = font;
        this.screenW = screenW;
        this.screenH = screenH;
    }

    public void reset() {
        stage = 0;
    }

    public Node getRoot() {
        return root;
    }

    public void rebuild(List<UIWidget> widgets) {
        root.detachAllChildren();
        root.attachChild(UITheme.createQuad(am, "EndBg", 0, 0, screenW, screenH, 2f, UITheme.BG_CHARCOAL));

        float pw = Math.min(880f, screenW - 96f);
        float ph = Math.min(560f, screenH - 80f);
        float px = (screenW - pw) / 2f;
        float py = (screenH - ph) / 2f;

        if (stage == 0) {
            UITheme.addBorderedPanel(am, root, "EndDoc", px, py, pw, ph, 2.2f, UITheme.CREAM_DOC, UITheme.BURGUNDY);
            root.attachChild(UITheme.createText(font, "ALEX ROWAN — ORIGINAL PROTECTED STATEMENT", 21f, UITheme.BURGUNDY, px + 34f, py + ph - 34f, 2.5f));
            String stmt = TextWrapUtils.wrap(
                    "\"I confirm that Elena Vale was not taken from Ashwood Residency. "
                            + "I confirm that she left voluntarily. I helped her leave. "
                            + "I agreed to protect her identity. "
                            + "I understand that my statement must remain confidential until she is safe.\"\n\n"
                            + "SIGNED: ALEX ROWAN (WITNESS #7)\n"
                            + "SEALED BY: INSPECTOR DEV MALHOTRA",
                    64);
            root.attachChild(UITheme.createText(font, stmt, 19f, UITheme.TEXT_INK, px + 34f, py + ph - 110f, 2.5f));

            UIButton nextBtn = new UIButton(am, font, "Play Elena's Final Recording", px + pw - 310f, py + 28f, 276f, 44f, 2.6f, true, () -> {
                stage = 1;
                gm.getAudioManager().playRecording();
                gm.refreshCurrentUIScreen();
            });
            root.attachChild(nextBtn.getNode());
            widgets.add(nextBtn);
        } else if (stage == 1) {
            UITheme.addBorderedPanel(am, root, "EndRec", px, py, pw, ph, 2.2f, UITheme.PANEL_DARK, UITheme.BURGUNDY);
            root.attachChild(UITheme.createText(font, "ELENA VALE — FINAL RECORDING", 22f, UITheme.TEXT_GOLD, px + 34f, py + ph - 34f, 2.5f));
            String recording = TextWrapUtils.wrap(
                    "\"Hello, Alex. If you're watching this, then you found the file. I always wondered whether you would remember.\n\n"
                            + "Seven years ago, I asked you to help me leave. You didn't ask too many questions. "
                            + "You didn't demand explanations. You simply helped.\n\n"
                            + "The others did the same. We all carried a different part of the truth. "
                            + "I know you probably spent years wondering what happened that night. "
                            + "I didn't disappear because I wanted to leave everyone behind. "
                            + "I disappeared because staying had become dangerous.\n\n"
                            + "I am safe now. The threat that made me leave is gone. "
                            + "I didn't send you this file to make you feel guilty. "
                            + "I sent it because I wanted you to know something.\n\n"
                            + "You kept your promise.\"",
                    70);
            root.attachChild(UITheme.createText(font, recording, 16f, UITheme.TEXT_LIGHT, px + 34f, py + ph - 82f, 2.5f));

            UIButton nextBtn = new UIButton(am, font, "Turn Over Final Photograph", px + pw - 290f, py + 28f, 256f, 44f, 2.6f, true, () -> {
                stage = 2;
                gm.getAudioManager().playPaper();
                gm.refreshCurrentUIScreen();
            });
            root.attachChild(nextBtn.getNode());
            widgets.add(nextBtn);
        } else if (stage == 2) {
            UITheme.addBorderedPanel(am, root, "EndPhotoCard", px, py, pw, ph, 2.2f, UITheme.CREAM_DOC, UITheme.BURGUNDY);
            root.attachChild(UITheme.createText(font, "ASHWOOD RESIDENCY — SEVEN YEARS EARLIER", 21f, UITheme.BURGUNDY, px + 34f, py + ph - 34f, 2.5f));
            root.attachChild(UITheme.createTexturedQuad(am, "FinalMemoryPhoto",
                    px + (pw - 420f) / 2f, py + 150f, 420f, 290f, 2.6f,
                    ProceduralTextureFactory.getAshwoodPhotoTexture(true)));
            root.attachChild(UITheme.createText(font,
                    "Alex Rowan and Elena Vale outside Ashwood Residency.\nOn the back: \"Some promises are worth remembering.\"",
                    18f, UITheme.TEXT_INK, px + 95f, py + 122f, 2.6f));

            UIButton nextBtn = new UIButton(am, font, "Complete Investigation", px + pw - 266f, py + 28f, 232f, 44f, 2.6f, true, () -> {
                stage = 3;
                gm.refreshCurrentUIScreen();
            });
            root.attachChild(nextBtn.getNode());
            widgets.add(nextBtn);
        } else {
            UITheme.addBorderedPanel(am, root, "EndFinal", px, py, pw, ph, 2.2f, UITheme.BG_CHARCOAL, UITheme.BURGUNDY);
            root.attachChild(UITheme.createText(font, "CASE RECONSTRUCTED.", 24f, UITheme.TEXT_GOLD, px + 60f, py + ph - 70f, 2.5f));
            root.attachChild(UITheme.createText(font, "THE SEVENTH WITNESS WAS YOU.", 34f, UITheme.TEXT_LIGHT, px + 60f, py + ph - 125f, 2.5f));
            root.attachChild(UITheme.createText(font,
                    "Six people protected the truth. One person carried it.",
                    20f, UITheme.TEXT_MUTED, px + 60f, py + ph - 190f, 2.5f));
            root.attachChild(UITheme.createText(font,
                    "INVESTIGATION STATUS: COMPLETE.\nCASE CLOSED.",
                    22f, UITheme.TEXT_GOLD, px + 60f, py + ph - 256f, 2.5f));
            root.attachChild(UITheme.createText(font,
                    "THE SEVENTH WITNESS — Thank you for playing.\nCredits: Java 21 + jMonkeyEngine 3.8.1 Desktop Edition",
                    15f, UITheme.TEXT_MUTED, px + 60f, py + ph - 355f, 2.5f));

            UIButton menuBtn = new UIButton(am, font, "Return to Main Menu", px + 60f, py + 38f, 240f, 44f, 2.6f, true,
                    gm::returnToMainMenu);
            UIButton exitBtn = new UIButton(am, font, "Exit Game", px + 320f, py + 38f, 180f, 44f, 2.6f, false,
                    gm::requestExit);
            root.attachChild(menuBtn.getNode());
            root.attachChild(exitBtn.getNode());
            widgets.add(menuBtn);
            widgets.add(exitBtn);
        }
    }
}
