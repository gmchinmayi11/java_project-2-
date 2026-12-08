package com.seventhwitness.interaction;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.shape.Box;
import com.seventhwitness.core.GameManager;
import com.seventhwitness.utilities.ProceduralModelFactory;

/**
 * Interactive sliding 3D drawer that can contain evidence or trigger a puzzle.
 */
public class Drawer implements Interactable {
    private final String id;
    private final String label;
    private final Node node = new Node();
    private final Vector3f basePos;
    private final Vector3f slideOffset;
    private final String puzzleId;
    private final String evidenceId;
    private final String emptyMessage;

    private boolean open = false;
    private float slideProgress = 0f;

    public Drawer(
            AssetManager am,
            String id,
            String label,
            Vector3f basePos,
            Vector3f slideOffset,
            String puzzleId,
            String evidenceId,
            String emptyMessage) {
        this.id = id;
        this.label = label;
        this.basePos = basePos.clone();
        this.slideOffset = slideOffset.clone();
        this.puzzleId = puzzleId;
        this.evidenceId = evidenceId;
        this.emptyMessage = emptyMessage;

        node.setName("Drawer_" + id);
        node.setLocalTranslation(basePos);

        Material faceMat = ProceduralModelFactory.litColor(am, new ColorRGBA(0.32f, 0.34f, 0.37f, 1f), 26f);
        Material handleMat = ProceduralModelFactory.litColor(am, new ColorRGBA(0.76f, 0.74f, 0.68f, 1f), 64f);

        Geometry box = new Geometry("DrawerTray_" + id, new Box(0.24f, 0.12f, 0.26f));
        box.setMaterial(faceMat);
        node.attachChild(box);

        Geometry handle = new Geometry("DrawerPull_" + id, new Box(0.09f, 0.015f, 0.025f));
        handle.setMaterial(handleMat);
        handle.setLocalTranslation(0f, 0.02f, 0.27f);
        node.attachChild(handle);
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getPromptText() {
        return (open ? "[E] Close " : "[E] Open ") + label;
    }

    @Override
    public Spatial getSpatial() {
        return node;
    }

    @Override
    public void onInteract(GameManager gm) {
        open = !open;
        gm.getAudioManager().playDrawer();
        if (open) {
            if (puzzleId != null && !gm.getPuzzleManager().isSolved(puzzleId)) {
                gm.openPuzzle(puzzleId);
            } else if (evidenceId != null && !gm.getEvidenceManager().hasCollected(evidenceId)) {
                gm.collectAndInspectEvidence(evidenceId);
            } else if (emptyMessage != null) {
                gm.showToast(emptyMessage);
            }
        }
    }

    @Override
    public void update(float tpf) {
        float target = open ? 1.0f : 0.0f;
        if (Math.abs(slideProgress - target) > 0.01f) {
            float dir = Math.signum(target - slideProgress);
            slideProgress += dir * Math.min(Math.abs(target - slideProgress), tpf * 3.5f);
            node.setLocalTranslation(basePos.add(slideOffset.mult(slideProgress)));
        }
    }
}
