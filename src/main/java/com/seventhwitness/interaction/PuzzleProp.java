package com.seventhwitness.interaction;

import com.jme3.scene.Spatial;
import com.seventhwitness.core.GameManager;

/**
 * Generic 3D interactive station for calendars, timeline ledgers, tape recorders, and displays.
 */
public class PuzzleProp implements Interactable {
    private final String id;
    private final String prompt;
    private final Spatial spatial;
    private final String puzzleId;
    private final String prerequisitePuzzleId;
    private final String lockedHint;
    private final String postSolveEvidenceId;
    private final String postSolveToast;

    public PuzzleProp(
            String id,
            String prompt,
            Spatial spatial,
            String puzzleId,
            String prerequisitePuzzleId,
            String lockedHint,
            String postSolveEvidenceId,
            String postSolveToast) {
        this.id = id;
        this.prompt = prompt;
        this.spatial = spatial;
        this.puzzleId = puzzleId;
        this.prerequisitePuzzleId = prerequisitePuzzleId;
        this.lockedHint = lockedHint;
        this.postSolveEvidenceId = postSolveEvidenceId;
        this.postSolveToast = postSolveToast;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getPromptText() {
        return "[E] " + prompt;
    }

    @Override
    public Spatial getSpatial() {
        return spatial;
    }

    @Override
    public void onInteract(GameManager gm) {
        if (prerequisitePuzzleId != null && !gm.getPuzzleManager().isSolved(prerequisitePuzzleId)) {
            gm.getAudioManager().playError();
            gm.showToast(lockedHint != null ? lockedHint : "Complete the earlier lead first.");
            return;
        }
        gm.getAudioManager().playClick();
        if (puzzleId != null && !gm.getPuzzleManager().isSolved(puzzleId)) {
            gm.openPuzzle(puzzleId);
        } else if (postSolveEvidenceId != null) {
            gm.collectAndInspectEvidence(postSolveEvidenceId);
        } else if (postSolveToast != null) {
            gm.showToast(postSolveToast);
        }
    }
}
