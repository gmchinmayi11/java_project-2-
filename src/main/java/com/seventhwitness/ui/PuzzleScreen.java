package com.seventhwitness.ui;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.scene.Node;
import com.seventhwitness.core.GameManager;
import com.seventhwitness.puzzles.PuzzleDefinition;
import com.seventhwitness.puzzles.PuzzleRegistry;
import com.seventhwitness.puzzles.PuzzleResult;
import com.seventhwitness.puzzles.PuzzleType;
import com.seventhwitness.utilities.ProceduralTextureFactory;
import com.seventhwitness.utilities.TextWrapUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive Puzzle Screen supporting text input, multiple-choice selection,
 * chronological sequence ordering, visual evidence previews, hints, and feedback.
 */
public class PuzzleScreen {
    private final GameManager gm;
    private final AssetManager am;
    private final BitmapFont font;
    private final int screenW;
    private final int screenH;
    private final Node root = new Node("PuzzleScreen");

    private String activePuzzleId;
    private UITextField currentTextField;
    private final List<Integer> chosenOrder = new ArrayList<>();
    private String feedbackMessage = "";
    private boolean feedbackError = false;
    private boolean showHint = false;

    public PuzzleScreen(GameManager gm, AssetManager am, BitmapFont font, int screenW, int screenH) {
        this.gm = gm;
        this.am = am;
        this.font = font;
        this.screenW = screenW;
        this.screenH = screenH;
    }

    public void openPuzzle(String puzzleId) {
        this.activePuzzleId = puzzleId;
        this.chosenOrder.clear();
        this.feedbackMessage = "";
        this.feedbackError = false;
        this.showHint = false;
    }

    public Node getRoot() {
        return root;
    }

    public UITextField rebuild(List<UIWidget> widgets) {
        root.detachAllChildren();
        currentTextField = null;

        PuzzleDefinition def = PuzzleRegistry.get(activePuzzleId);
        if (def == null) {
            return null;
        }

        root.attachChild(UITheme.createQuad(am, "PuzDim", 0, 0, screenW, screenH, 2f,
                new com.jme3.math.ColorRGBA(0.03f, 0.03f, 0.04f, 0.84f)));

        float pw = Math.min(920f, screenW - 90f);
        float ph = Math.min(620f, screenH - 70f);
        float px = (screenW - pw) / 2f;
        float py = (screenH - ph) / 2f;

        UITheme.addBorderedPanel(am, root, "PuzPanel", px, py, pw, ph, 2.2f, UITheme.BG_CHARCOAL, UITheme.BURGUNDY);
        root.attachChild(UITheme.createText(font, def.getTitle().toUpperCase(), 22f, UITheme.TEXT_GOLD, px + 26f, py + ph - 26f, 2.5f));

        String promptWrapped = TextWrapUtils.wrap(def.getPrompt(), 78);
        root.attachChild(UITheme.createText(font, promptWrapped, 16f, UITheme.TEXT_LIGHT, px + 26f, py + ph - 66f, 2.5f));

        // Optional visual preview for Blue Umbrella or CCTV reconstruction
        float contentTop = py + ph - 208f;
        if ("L2_BLUE_UMBRELLA".equals(def.getId())) {
            for (int v = 0; v < 3; v++) {
                float tx = px + 26f + v * 215f;
                root.attachChild(UITheme.createTexturedQuad(am, "Umb_" + v, tx, py + ph - 285f, 180f, 120f, 2.6f,
                        ProceduralTextureFactory.getUmbrellaPhotoTexture(v)));
                root.attachChild(UITheme.createText(font, "Photo " + (v + 1), 14f, UITheme.TEXT_GOLD, tx + 4f, py + ph - 290f, 2.7f));
            }
            contentTop = py + ph - 322f;
        } else if ("L2_CCTV_RECONSTRUCTION".equals(def.getId())) {
            for (int c = 0; c < 4; c++) {
                float tx = px + 26f + c * 210f;
                root.attachChild(UITheme.createTexturedQuad(am, "CamPrev_" + c, tx, py + ph - 260f, 180f, 108f, 2.6f,
                        ProceduralTextureFactory.getCctvMonitorTexture(c + 1, c == 2)));
                root.attachChild(UITheme.createText(font, "CAM-0" + (c + 1), 13f,
                        c == 2 ? UITheme.TEXT_ERROR : UITheme.TEXT_SUCCESS, tx + 4f, py + ph - 264f, 2.7f));
            }
            contentTop = py + ph - 294f;
        }

        if (def.getType() == PuzzleType.TEXT_INPUT) {
            currentTextField = new UITextField(am, font, "Type answer here...", px + 26f, contentTop - 42f, 460f, 44f, 2.6f);
            root.attachChild(currentTextField.getNode());
            widgets.add(currentTextField);

            UIButton submitBtn = new UIButton(am, font, "Submit Answer", px + 506f, contentTop - 42f, 200f, 44f, 2.6f, true,
                    this::submitActiveText);
            root.attachChild(submitBtn.getNode());
            widgets.add(submitBtn);
        } else if (def.getType() == PuzzleType.MULTIPLE_CHOICE) {
            List<String> opts = def.getOptions();
            for (int i = 0; i < opts.size(); i++) {
                final int idx = i;
                UIButton optBtn = new UIButton(am, font, (i + 1) + ". " + opts.get(i),
                        px + 26f, contentTop - 36f - i * 44f, pw - 52f, 38f, 2.6f, false, () -> {
                    PuzzleResult res = gm.submitPuzzleChoice(def.getId(), idx);
                    handleResult(res);
                });
                root.attachChild(optBtn.getNode());
                widgets.add(optBtn);
            }
        } else if (def.getType() == PuzzleType.SEQUENCE_ORDER) {
            List<String> opts = def.getOptions();
            float rowH = opts.size() > 5 ? 34f : 40f;
            float rowStep = opts.size() > 5 ? 38f : 44f;
            float listTop = opts.size() > 5 ? py + ph - 148f : contentTop;

            for (int i = 0; i < opts.size(); i++) {
                final int idx = i;
                int orderPos = chosenOrder.indexOf(idx);
                String prefix = orderPos >= 0 ? "[" + (orderPos + 1) + "] " : "[ ] ";
                UIButton seqBtn = new UIButton(am, font, prefix + opts.get(i),
                        px + 26f, listTop - rowH - i * rowStep, pw - 52f, rowH, 2.6f, orderPos >= 0, () -> {
                    if (chosenOrder.contains(idx)) {
                        chosenOrder.remove((Integer) idx);
                    } else {
                        chosenOrder.add(idx);
                    }
                    gm.refreshCurrentUIScreen();
                });
                root.attachChild(seqBtn.getNode());
                widgets.add(seqBtn);
            }

            UIButton resetSeqBtn = new UIButton(am, font, "Reset Order", px + 26f, py + 76f, 160f, 38f, 2.7f, false, () -> {
                chosenOrder.clear();
                feedbackMessage = "";
                gm.refreshCurrentUIScreen();
            });
            UIButton submitSeqBtn = new UIButton(am, font, "Verify Sequence", px + 202f, py + 76f, 200f, 38f, 2.7f, true, () -> {
                PuzzleResult res = gm.submitPuzzleSequence(def.getId(), new ArrayList<>(chosenOrder));
                handleResult(res);
            });
            root.attachChild(resetSeqBtn.getNode());
            root.attachChild(submitSeqBtn.getNode());
            widgets.add(resetSeqBtn);
            widgets.add(submitSeqBtn);
        }

        // Hint area & feedback
        if (showHint) {
            String hintText = TextWrapUtils.wrap("HINT: " + def.getHint(), 78);
            root.attachChild(UITheme.createText(font, hintText, 14f, UITheme.TEXT_GOLD, px + 26f, py + 150f, 2.7f));
        }

        if (feedbackMessage != null && !feedbackMessage.isEmpty()) {
            BitmapText fb = UITheme.createText(font, TextWrapUtils.wrap(feedbackMessage, 78),
                    15f, feedbackError ? UITheme.TEXT_ERROR : UITheme.TEXT_SUCCESS,
                    px + 26f, py + 124f, 2.7f);
            root.attachChild(fb);
        }

        // Bottom controls
        UIButton hintBtn = new UIButton(am, font, showHint ? "Hide Hint" : "Show Hint",
                px + 26f, py + 22f, 160f, 38f, 2.7f, false, () -> {
            showHint = !showHint;
            gm.refreshCurrentUIScreen();
        });
        UIButton closeBtn = new UIButton(am, font, "Back  [ESC]",
                px + pw - 190f, py + 22f, 164f, 38f, 2.7f, false, gm::closeOverlayToPlaying);
        root.attachChild(hintBtn.getNode());
        root.attachChild(closeBtn.getNode());
        widgets.add(hintBtn);
        widgets.add(closeBtn);

        return currentTextField;
    }

    public void submitActiveText() {
        if (activePuzzleId == null || currentTextField == null) {
            return;
        }
        PuzzleResult res = gm.submitPuzzleText(activePuzzleId, currentTextField.getText());
        handleResult(res);
    }

    private void handleResult(PuzzleResult res) {
        if (res == null) {
            return;
        }
        if (res.isSolved()) {
            feedbackError = false;
            feedbackMessage = res.getMessage();
            gm.onPuzzleSolvedFlow(res.getDefinition());
        } else {
            feedbackError = true;
            feedbackMessage = res.getMessage();
            gm.getAudioManager().playError();
            gm.refreshCurrentUIScreen();
        }
    }
}
