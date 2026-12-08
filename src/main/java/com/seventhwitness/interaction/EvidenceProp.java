package com.seventhwitness.interaction;

import com.jme3.scene.Spatial;
import com.seventhwitness.core.GameManager;
import com.seventhwitness.evidence.EvidenceItem;
import com.seventhwitness.evidence.EvidenceRegistry;

/**
 * Any 3D prop representing a collectible document, photograph, or personal item.
 */
public class EvidenceProp implements Interactable {
    private final String id;
    private final String evidenceId;
    private final Spatial spatial;

    public EvidenceProp(String id, String evidenceId, Spatial spatial) {
        this.id = id;
        this.evidenceId = evidenceId;
        this.spatial = spatial;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getPromptText() {
        EvidenceItem item = EvidenceRegistry.get(evidenceId);
        String name = item != null ? item.getName() : "Evidence";
        return "[E] Inspect " + name;
    }

    @Override
    public Spatial getSpatial() {
        return spatial;
    }

    @Override
    public void onInteract(GameManager gm) {
        gm.getAudioManager().playPaper();
        gm.collectAndInspectEvidence(evidenceId);
    }
}
