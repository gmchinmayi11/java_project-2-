package com.seventhwitness.levels;

import com.jme3.asset.AssetManager;
import com.jme3.scene.Node;
import com.seventhwitness.core.GameSettings;
import com.seventhwitness.interaction.InteractionManager;
import com.seventhwitness.player.CollisionWorld;
import com.seventhwitness.world.LightingRig;

/**
 * Contract for each playable 3D level scene.
 */
public interface BaseLevel {
    LevelMetadata getMetadata();

    void build(
            AssetManager am,
            Node levelRoot,
            CollisionWorld collisionWorld,
            LightingRig lightingRig,
            InteractionManager interactionManager,
            GameSettings settings);
}
