package com.seventhwitness.interaction;

import com.jme3.scene.Spatial;
import com.seventhwitness.core.GameManager;

/**
 * Interactive CCTV or interrogation monitor that triggers a puzzle or plays a message.
 */
public class MonitorProp implements Interactable {
    private final String id;
    private final String label;
    private final Spatial spatial;
    private final String puzzleId;
    private final String alreadySolvedEvidenceId;

    public MonitorProp(String id, String label, Spatial spatial, String puzzleId, String alreadySolvedEvidenceId) {
        this.id = id;
        this.label = label;
        this.spatial = spatial;
        this.puzzleId = puzzleId;
        this.alreadySolvedEvidenceId = alreadySolvedEvidenceId;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getPromptText() {
        return "[E] Activate " + label;
    }

    @Override
    public Spatial getSpatial() {
        return spatial;
    }

    @Override
    public void onInteract(GameManager gm) {
        gm.getAudioManager().playClick();
        if (puzzleId != null && !gm.getPuzzleManager().isSolved(puzzleId)) {
            gm.openPuzzle(puzzleId);
        } else if (alreadySolvedEvidenceId != null) {
            gm.collectAndInspectEvidence(alreadySolvedEvidenceId);
        } else {
            gm.showToast(label + ": Signal verified.");
        }
    }
}
