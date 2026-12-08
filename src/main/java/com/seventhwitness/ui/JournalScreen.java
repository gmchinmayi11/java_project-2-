package com.seventhwitness.ui;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.scene.Node;
import com.seventhwitness.core.GameManager;
import com.seventhwitness.evidence.EvidenceItem;
import com.seventhwitness.evidence.InvestigationJournal;
import com.seventhwitness.evidence.TimelineEntry;
import com.seventhwitness.evidence.WitnessProfile;
import com.seventhwitness.utilities.TextWrapUtils;

import java.util.List;

/**
 * Tabbed Investigation Journal displaying Evidence, Witness Profiles, Locations,
 * Timeline, Unresolved Questions, and Discovered Connections/Notes.
 */
public class JournalScreen {
    private enum Tab { WITNESSES, TIMELINE, LOCATIONS, QUESTIONS, EVIDENCE, NOTES }

    private final GameManager gm;
    private final AssetManager am;
    private final BitmapFont font;
    private final int screenW;
    private final int screenH;
    private final Node root = new Node("JournalScreen");
    private Tab activeTab = Tab.WITNESSES;

    public JournalScreen(GameManager gm, AssetManager am, BitmapFont font, int screenW, int screenH) {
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
        root.attachChild(UITheme.createQuad(am, "JrnDim", 0, 0, screenW, screenH, 2f,
                new com.jme3.math.ColorRGBA(0.03f, 0.03f, 0.04f, 0.85f)));

        float pw = Math.min(1020f, screenW - 64f);
        float ph = Math.min(640f, screenH - 56f);
        float px = (screenW - pw) / 2f;
        float py = (screenH - ph) / 2f;

        UITheme.addBorderedPanel(am, root, "JrnPanel", px, py, pw, ph, 2.2f, UITheme.BG_CHARCOAL, UITheme.PANEL_BORDER);
        root.attachChild(UITheme.createText(font, "INVESTIGATION JOURNAL — CASE A-111", 22f, UITheme.TEXT_GOLD, px + 26f, py + ph - 26f, 2.5f));

        Tab[] tabs = Tab.values();
        float tabW = (pw - 52f) / tabs.length;
        for (int i = 0; i < tabs.length; i++) {
            Tab t = tabs[i];
            UIButton tb = new UIButton(am, font, t.name(),
                    px + 26f + i * tabW, py + ph - 98f, tabW - 6f, 36f, 2.6f, activeTab == t, () -> {
                activeTab = t;
                gm.refreshCurrentUIScreen();
            });
            root.attachChild(tb.getNode());
            widgets.add(tb);
        }

        // Content sheet in warm cream or dark slate
        float cx = px + 26f;
        float cy = py + 76f;
        float cw = pw - 52f;
        float ch = ph - 190f;
        UITheme.addBorderedPanel(am, root, "JrnSheet", cx, cy, cw, ch, 2.4f, UITheme.CREAM_DOC, UITheme.BURGUNDY);

        String body = buildTabBody();
        root.attachChild(UITheme.createText(font, TextWrapUtils.wrap(body, 90), 15f, UITheme.TEXT_INK, cx + 22f, cy + ch - 24f, 2.6f));

        UIButton boardBtn = new UIButton(am, font, "Open Evidence Board [B]", px + 26f, py + 20f, 240f, 38f, 2.7f, false,
                gm::openEvidenceBoard);
        UIButton closeBtn = new UIButton(am, font, "Close Journal [J / ESC]", px + pw - 250f, py + 20f, 224f, 38f, 2.7f, true,
                gm::closeOverlayToPlaying);
        root.attachChild(boardBtn.getNode());
        root.attachChild(closeBtn.getNode());
        widgets.add(boardBtn);
        widgets.add(closeBtn);
    }

    private String buildTabBody() {
        InvestigationJournal journal = gm.getJournal();
        StringBuilder sb = new StringBuilder();
        switch (activeTab) {
            case WITNESSES -> {
                sb.append("WITNESS & CASE PROFILES:\n\n");
                for (WitnessProfile p : journal.getProfiles()) {
                    sb.append(p.getName()).append(" (").append(p.getRole()).append(")\n");
                    sb.append("  Public Statement: ").append(p.getPublicStatement()).append("\n");
                    if (gm.getCurrentLevelNumber() >= 4 || gm.getSaveManager().loadGame().isGameCompleted()) {
                        sb.append("  Hidden Role: ").append(p.getConcealedTruth()).append("\n");
                    }
                    sb.append("\n");
                }
            }
            case TIMELINE -> {
                sb.append("RECONSTRUCTED NIGHT TIMELINE:\n\n");
                for (TimelineEntry e : journal.getVisibleTimeline(gm.getHighestUnlockedLevel())) {
                    sb.append("[").append(e.getTime()).append("]  ").append(e.getEvent()).append("\n\n");
                }
            }
            case LOCATIONS -> {
                sb.append("UNLOCKED INVESTIGATION SITES:\n\n");
                for (String loc : journal.getVisitedLocations(gm.getHighestUnlockedLevel())) {
                    sb.append("  * ").append(loc).append("\n\n");
                }
            }
            case QUESTIONS -> {
                sb.append("UNRESOLVED QUESTIONS:\n\n");
                for (String q : journal.getUnresolvedQuestions(gm.getCurrentLevelNumber(), gm.getPuzzleManager().getSolvedIds())) {
                    sb.append("  ? ").append(q).append("\n\n");
                }
            }
            case EVIDENCE -> {
                sb.append("COLLECTED EVIDENCE ITEMS (").append(gm.getEvidenceManager().getCollectedCount())
                        .append(" / ").append(gm.getEvidenceManager().getTotalCount()).append("):\n\n");
                for (EvidenceItem item : gm.getEvidenceManager().getCollectedItems()) {
                    sb.append("- ").append(item.getName()).append(" [").append(item.getCategory().getDisplayName()).append("]\n");
                    sb.append("  ").append(item.getStoryConnection()).append("\n\n");
                }
            }
            case NOTES -> {
                sb.append("DISCOVERED CONNECTIONS & CASE NOTES:\n\n");
                if (journal.getNotes().isEmpty()) {
                    sb.append("No notes recorded yet. Speak with witnesses and solve leads.");
                } else {
                    for (String n : journal.getNotes()) {
                        sb.append("  - ").append(n).append("\n\n");
                    }
                }
            }
        }
        return sb.toString();
    }
}
