package com.seventhwitness.interaction;

import com.jme3.scene.Spatial;
import com.seventhwitness.characters.NpcCharacter;
import com.seventhwitness.core.GameManager;

import java.util.function.Function;

/**
 * Wraps an NpcCharacter so aiming at them in 3D allows starting contextual dialogue.
 */
public class CharacterInteractable implements Interactable {
    private final NpcCharacter character;
    private final Function<GameManager, String> dialogueSelector;

    public CharacterInteractable(NpcCharacter character, Function<GameManager, String> dialogueSelector) {
        this.character = character;
        this.dialogueSelector = dialogueSelector;
    }

    @Override
    public String getId() {
        return "NPC_" + character.getId().name();
    }

    @Override
    public String getPromptText() {
        return "[E] Talk to " + character.getId().getDisplayName();
    }

    @Override
    public Spatial getSpatial() {
        return character.getNode();
    }

    @Override
    public void onInteract(GameManager gm) {
        String seqId = dialogueSelector.apply(gm);
        if (seqId != null) {
            gm.startDialogue(seqId);
        }
    }

    @Override
    public void update(float tpf) {
        character.update(tpf);
    }
}
