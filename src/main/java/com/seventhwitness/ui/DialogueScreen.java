package com.seventhwitness.ui;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.scene.Node;
import com.seventhwitness.core.GameManager;
import com.seventhwitness.dialogue.DialogueChoice;
import com.seventhwitness.dialogue.DialogueLine;
import com.seventhwitness.utilities.TextWrapUtils;

import java.util.List;

/**
 * Cinematic lower-third dialogue overlay supporting branching questions and advancing lines.
 */
public class DialogueScreen {
    private final GameManager gm;
    private final AssetManager am;
    private final BitmapFont font;
    private final int screenW;
    private final int screenH;
    private final Node root = new Node("DialogueScreen");

    public DialogueScreen(GameManager gm, AssetManager am, BitmapFont font, int screenW, int screenH) {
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
        DialogueLine line = gm.getDialogueManager().getCurrentLine();
        if (line == null) {
            return;
        }

        float pw = Math.min(900f, screenW - 120f);
        float ph = line.getChoices().isEmpty() ? 200f : 265f;
        float px = (screenW - pw) / 2f;
        float py = 46f;

        UITheme.addBorderedPanel(am, root, "DlgBox", px, py, pw, ph, 2f, UITheme.BG_CHARCOAL, UITheme.BURGUNDY);
        root.attachChild(UITheme.createQuad(am, "DlgSpeakerTag", px + 24f, py + ph - 40f, 340f, 32f, 2.2f, UITheme.BURGUNDY));
        root.attachChild(UITheme.createText(font, line.getSpeaker().toUpperCase(), 16f, UITheme.TEXT_LIGHT, px + 36f, py + ph - 14f, 2.4f));

        String wrapped = TextWrapUtils.wrap(line.getText(), 84);
        root.attachChild(UITheme.createText(font, wrapped, 18f, UITheme.TEXT_LIGHT, px + 26f, py + ph - 62f, 2.4f));

        List<DialogueChoice> choices = line.getChoices();
        if (!choices.isEmpty()) {
            for (int i = 0; i < choices.size(); i++) {
                final int idx = i;
                UIButton choiceBtn = new UIButton(
                        am, font, (i + 1) + ". " + choices.get(i).getLabel(),
                        px + 26f, py + 62f - i * 44f, pw - 52f, 36f, 2.5f, i == 0,
                        () -> gm.selectDialogueChoice(idx));
                root.attachChild(choiceBtn.getNode());
                widgets.add(choiceBtn);
            }
        } else {
            UIButton nextBtn = new UIButton(am, font, "Continue  [Space]",
                    px + pw - 220f, py + 18f, 196f, 36f, 2.5f, true, gm::advanceDialogue);
            root.attachChild(nextBtn.getNode());
            widgets.add(nextBtn);
        }
    }
}
