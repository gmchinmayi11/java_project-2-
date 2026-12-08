package com.seventhwitness.interaction;

import com.jme3.scene.Spatial;
import com.seventhwitness.core.GameManager;

/**
 * Contract for any 3D object or character the player can aim at and activate with [E].
 */
public interface Interactable {
    String getId();

    String getPromptText();

    Spatial getSpatial();

    void onInteract(GameManager gameManager);

    default void update(float tpf) {}
}
