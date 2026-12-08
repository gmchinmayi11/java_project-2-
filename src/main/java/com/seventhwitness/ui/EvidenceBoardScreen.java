package com.seventhwitness.ui;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.scene.Node;
import com.seventhwitness.core.GameManager;
import com.seventhwitness.evidence.EvidenceConnection;
import com.seventhwitness.utilities.TextWrapUtils;

import java.util.List;

/**
 * Interactive Evidence Board linking the six key investigation threads
 * and allowing fast travel between unlocked levels.
 */
public class EvidenceBoardScreen {
    private final GameManager gm;
    private final AssetManager am;
    private final BitmapFont font;
    private final int screenW;
    private final int screenH;
    private final Node root = new Node("EvidenceBoardScreen");

    public EvidenceBoardScreen(GameManager gm, AssetManager am, BitmapFont font, int screenW, int screenH) {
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
        root.attachChild(UITheme.createQuad(am, "EbDim", 0, 0, screenW, screenH, 2f,
                new com.jme3.math.ColorRGBA(0.03f, 0.03f, 0.04f, 0.88f)));

        float pw = Math.min(1040f, screenW - 60f);
        float ph = Math.min(640f, screenH - 56f);
        float px = (screenW - pw) / 2f;
        float py = (screenH - ph) / 2f;

        UITheme.addBorderedPanel(am, root, "EbPanel", px, py, pw, ph, 2.2f, UITheme.BG_CHARCOAL, UITheme.PANEL_BORDER);
        root.attachChild(UITheme.createText(font, "EVIDENCE BOARD — CASE CONNECTIONS & LOCATIONS", 22f, UITheme.TEXT_GOLD, px + 26f, py + ph - 26f, 2.5f));

        List<EvidenceConnection> conns = gm.getJournal().getBoardConnections();
        float cardW = (pw - 76f) / 3f;
        float cardH = 165f;
        for (int i = 0; i < conns.size(); i++) {
            EvidenceConnection c = conns.get(i);
            int col = i % 3;
            int row = i / 3;
            float cx = px + 26f + col * (cardW + 12f);
            float cy = py + ph - 235f - row * (cardH + 14f);
            boolean unlocked = gm.getJournal().isConnectionDiscovered(c, gm.getEvidenceManager());

            UITheme.addBorderedPanel(am, root, "Card_" + i, cx, cy, cardW, cardH, 2.4f,
                    unlocked ? UITheme.CREAM_DOC : UITheme.PANEL_DARK,
                    unlocked ? UITheme.BURGUNDY : UITheme.PANEL_BORDER);

            root.attachChild(UITheme.createText(font, c.getTitle(), 15f,
                    unlocked ? UITheme.BURGUNDY : UITheme.TEXT_MUTED, cx + 12f, cy + cardH - 16f, 2.6f));
            String body = unlocked
                    ? TextWrapUtils.wrap(c.getSummary(), 34)
                    : "LOCKED LEAD\nCollect the related evidence to pin this connection.";
            root.attachChild(UITheme.createText(font, body, 13f,
                    unlocked ? UITheme.TEXT_INK : UITheme.TEXT_MUTED, cx + 12f, cy + cardH - 44f, 2.6f));
        }

        // Fast Travel between unlocked locations
        root.attachChild(UITheme.createText(font, "TRAVEL TO UNLOCKED SCENE:", 15f, UITheme.TEXT_GOLD, px + 26f, py + 114f, 2.6f));
        String[] lvlNames = {"1. Archive", "2. Ashwood", "3. Apartment", "4. Courthouse", "5. Interrogation"};
        float btnW = (pw - 76f) / 5f;
        for (int lvl = 1; lvl <= 5; lvl++) {
            final int targetLvl = lvl;
            boolean unlocked = lvl <= gm.getHighestUnlockedLevel();
            UIButton lvlBtn = new UIButton(am, font, lvlNames[lvl - 1],
                    px + 26f + (lvl - 1) * (btnW + 6f), py + 62f, btnW, 38f, 2.7f,
                    lvl == gm.getCurrentLevelNumber(), () -> gm.advanceToLevel(targetLvl));
            lvlBtn.setEnabled(unlocked);
            root.attachChild(lvlBtn.getNode());
            widgets.add(lvlBtn);
        }

        UIButton closeBtn = new UIButton(am, font, "Return to Scene [B / ESC]", px + pw - 260f, py + 16f, 234f, 36f, 2.7f, true,
                gm::closeOverlayToPlaying);
        root.attachChild(closeBtn.getNode());
        widgets.add(closeBtn);
    }
}
