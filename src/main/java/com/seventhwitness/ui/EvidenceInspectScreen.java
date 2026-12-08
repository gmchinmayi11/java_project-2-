package com.seventhwitness.ui;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.scene.Node;
import com.seventhwitness.core.GameManager;
import com.seventhwitness.evidence.EvidenceItem;
import com.seventhwitness.evidence.EvidenceRegistry;
import com.seventhwitness.utilities.ProceduralTextureFactory;
import com.seventhwitness.utilities.TextWrapUtils;

import java.util.List;

/**
 * Evidence inspection and inventory screen displaying muted cream documents,
 * recovered photographs, descriptions, and story connections.
 */
public class EvidenceInspectScreen {
    private final GameManager gm;
    private final AssetManager am;
    private final BitmapFont font;
    private final int screenW;
    private final int screenH;
    private final Node root = new Node("EvidenceInspectScreen");
    private String selectedEvidenceId;

    public EvidenceInspectScreen(GameManager gm, AssetManager am, BitmapFont font, int screenW, int screenH) {
        this.gm = gm;
        this.am = am;
        this.font = font;
        this.screenW = screenW;
        this.screenH = screenH;
    }

    public void setSelectedEvidenceId(String id) {
        this.selectedEvidenceId = id;
    }

    public Node getRoot() {
        return root;
    }

    public void rebuild(List<UIWidget> widgets) {
        root.detachAllChildren();
        root.attachChild(UITheme.createQuad(am, "EvDim", 0, 0, screenW, screenH, 2f,
                new com.jme3.math.ColorRGBA(0.03f, 0.03f, 0.04f, 0.80f)));

        float pw = Math.min(980f, screenW - 80f);
        float ph = Math.min(600f, screenH - 70f);
        float px = (screenW - pw) / 2f;
        float py = (screenH - ph) / 2f;

        UITheme.addBorderedPanel(am, root, "EvFrame", px, py, pw, ph, 2.2f, UITheme.BG_CHARCOAL, UITheme.PANEL_BORDER);
        root.attachChild(UITheme.createText(font, "EVIDENCE INVENTORY & INSPECTION", 22f, UITheme.TEXT_GOLD, px + 26f, py + ph - 26f, 2.5f));

        List<EvidenceItem> collected = gm.getEvidenceManager().getCollectedItems();
        if (collected.isEmpty()) {
            root.attachChild(UITheme.createText(font, "No evidence collected yet. Examine objects in the environment with [E].",
                    17f, UITheme.TEXT_LIGHT, px + 26f, py + ph - 90f, 2.5f));
        } else {
            if (selectedEvidenceId == null || !gm.getEvidenceManager().hasCollected(selectedEvidenceId)) {
                selectedEvidenceId = collected.get(collected.size() - 1).getId();
            }

            // Left list of collected items
            float listW = 300f;
            int maxRows = Math.min(10, collected.size());
            int startIdx = Math.max(0, collected.size() - maxRows);
            for (int r = 0; r < maxRows; r++) {
                EvidenceItem item = collected.get(startIdx + r);
                boolean isSel = item.getId().equals(selectedEvidenceId);
                String shortName = item.getName().length() > 26 ? item.getName().substring(0, 24) + ".." : item.getName();
                UIButton itemBtn = new UIButton(am, font, shortName,
                        px + 22f, py + ph - 104f - r * 42f, listW, 36f, 2.6f, isSel, () -> {
                    selectedEvidenceId = item.getId();
                    gm.refreshCurrentUIScreen();
                });
                root.attachChild(itemBtn.getNode());
                widgets.add(itemBtn);
            }

            // Right muted-cream document inspection pane
            EvidenceItem active = EvidenceRegistry.get(selectedEvidenceId);
            if (active != null) {
                float docX = px + 344f;
                float docY = py + 76f;
                float docW = pw - 368f;
                float docH = ph - 140f;
                UITheme.addBorderedPanel(am, root, "CreamDoc", docX, docY, docW, docH, 2.4f, UITheme.CREAM_DOC, UITheme.BURGUNDY);

                root.attachChild(UITheme.createText(font,
                        active.getName() + "  [" + active.getCategory().getDisplayName() + "]",
                        19f, UITheme.BURGUNDY, docX + 20f, docY + docH - 22f, 2.6f));

                float textTopY = docY + docH - 54f;
                if ("PHOTO_ASHWOOD".equals(active.getVisualTag())) {
                    root.attachChild(UITheme.createTexturedQuad(am, "PhotoPreview", docX + 20f, docY + docH - 210f, 220f, 148f, 2.7f,
                            ProceduralTextureFactory.getAshwoodPhotoTexture(false)));
                    textTopY = docY + docH - 224f;
                } else if ("PHOTO_UMBRELLA".equals(active.getVisualTag())) {
                    root.attachChild(UITheme.createTexturedQuad(am, "PhotoPreview", docX + 20f, docY + docH - 210f, 220f, 148f, 2.7f,
                            ProceduralTextureFactory.getUmbrellaPhotoTexture(1)));
                    textTopY = docY + docH - 224f;
                } else if ("PHOTO_FINAL".equals(active.getVisualTag())) {
                    root.attachChild(UITheme.createTexturedQuad(am, "PhotoPreview", docX + 20f, docY + docH - 210f, 220f, 148f, 2.7f,
                            ProceduralTextureFactory.getAshwoodPhotoTexture(true)));
                    textTopY = docY + docH - 224f;
                }

                String docBody = TextWrapUtils.wrap(
                        active.getDocumentText() + "\n\nCase Link: " + active.getStoryConnection(),
                        54);
                root.attachChild(UITheme.createText(font, docBody, 15f, UITheme.TEXT_INK, docX + 20f, textTopY, 2.7f));
            }
        }

        UIButton closeBtn = new UIButton(am, font, "Close  [ESC / I]", px + pw - 210f, py + 20f, 186f, 40f, 2.8f, true,
                gm::closeOverlayToPlaying);
        root.attachChild(closeBtn.getNode());
        widgets.add(closeBtn);
    }
}
