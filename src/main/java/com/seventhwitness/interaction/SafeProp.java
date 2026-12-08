package com.seventhwitness.interaction;

import com.jme3.scene.Spatial;
import com.seventhwitness.core.GameManager;

/**
 * Interactive Courthouse Basement safe unlocked via combination 713.
 */
public class SafeProp implements Interactable {
    private final String id;
    private final Spatial spatial;
    private final String puzzleId;

    public SafeProp(String id, Spatial spatial, String puzzleId) {
        this.id = id;
        this.spatial = spatial;
        this.puzzleId = puzzleId;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getPromptText() {
        return "[E] Inspect Restricted Vault Safe";
    }

    @Override
    public Spatial getSpatial() {
        return spatial;
    }

    @Override
    public void onInteract(GameManager gm) {
        gm.getAudioManager().playClick();
        if (!gm.getPuzzleManager().isSolved(puzzleId)) {
            gm.openPuzzle(puzzleId);
        } else {
            gm.collectAndInspectEvidence("EV_SAFE_CASE_FILE");
        }
    }
}
