package com.seventhwitness.world;

import com.jme3.asset.AssetManager;
import com.jme3.renderer.ViewPort;
import com.jme3.scene.Node;
import com.seventhwitness.player.CollisionWorld;

/**
 * Owns the active 3D level node, collision world, and lighting rig.
 */
public class WorldManager {
    private final Node worldRoot = new Node("WorldRoot");
    private final CollisionWorld collisionWorld = new CollisionWorld();
    private final LightingRig lightingRig;
    private Node activeLevelNode;

    public WorldManager(AssetManager am, ViewPort viewPort, Node rootNode) {
        rootNode.attachChild(worldRoot);
        this.lightingRig = new LightingRig(am, viewPort, rootNode);
    }

    public Node resetForLevel(String levelName) {
        if (activeLevelNode != null) {
            worldRoot.detachChild(activeLevelNode);
        }
        collisionWorld.clear();
        lightingRig.clearSceneLights();
        activeLevelNode = new Node(levelName);
        worldRoot.attachChild(activeLevelNode);
        return activeLevelNode;
    }

    public CollisionWorld getCollisionWorld() {
        return collisionWorld;
    }

    public LightingRig getLightingRig() {
        return lightingRig;
    }

    public Node getActiveLevelNode() {
        return activeLevelNode;
    }
}
