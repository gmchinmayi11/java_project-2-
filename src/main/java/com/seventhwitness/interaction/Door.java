package com.seventhwitness.interaction;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.shape.Box;
import com.seventhwitness.core.GameManager;
import com.seventhwitness.player.CollisionWorld;
import com.seventhwitness.utilities.ProceduralModelFactory;
import com.seventhwitness.utilities.ProceduralTextureFactory;

/**
 * Interactive 3D hinged door with optional lock requirement and collision box toggle.
 */
public class Door implements Interactable {
    private final String id;
    private final String label;
    private final Node pivotNode = new Node();
    private final Node swingNode = new Node("SwingNode");
    private final String requiredUnlockAreaId;
    private final String lockedMessage;
    private final String colliderId;
    private final CollisionWorld collisionWorld;
    private final int levelTransitionTarget;

    private boolean open = false;
    private float currentAngle = 0f;
    private float targetAngle = 0f;

    public Door(
            AssetManager am,
            CollisionWorld collisionWorld,
            String id,
            String label,
            Vector3f hingePosition,
            float baseYaw,
            float width,
            float height,
            String requiredUnlockAreaId,
            String lockedMessage,
            int levelTransitionTarget) {
        this.id = id;
        this.label = label;
        this.collisionWorld = collisionWorld;
        this.requiredUnlockAreaId = requiredUnlockAreaId;
        this.lockedMessage = lockedMessage;
        this.colliderId = "DOOR_COL_" + id;
        this.levelTransitionTarget = levelTransitionTarget;

        pivotNode.setName("DoorPivot_" + id);
        pivotNode.setLocalTranslation(hingePosition);
        pivotNode.setLocalRotation(new Quaternion().fromAngleAxis(baseYaw, Vector3f.UNIT_Y));
        pivotNode.attachChild(swingNode);

        Material woodMat = ProceduralModelFactory.litTextured(
                am, ProceduralTextureFactory.getWoodTexture("door", 74, 48, 32), ColorRGBA.White, 14f);
        Material brassMat = ProceduralModelFactory.litColor(am, new ColorRGBA(0.76f, 0.62f, 0.28f, 1f), 64f);

        Geometry leaf = new Geometry("DoorLeaf_" + id, new Box(width / 2f, height / 2f, 0.045f));
        leaf.setMaterial(woodMat);
        leaf.setLocalTranslation(width / 2f, height / 2f, 0f);
        leaf.setShadowMode(RenderQueue.ShadowMode.CastAndReceive);
        swingNode.attachChild(leaf);

        Geometry knob = new Geometry("DoorKnob_" + id, new Box(0.03f, 0.03f, 0.09f));
        knob.setMaterial(brassMat);
        knob.setLocalTranslation(width - 0.12f, 1.02f, 0f);
        swingNode.attachChild(knob);

        if (collisionWorld != null) {
            Vector3f center = hingePosition.add(new Quaternion().fromAngleAxis(baseYaw, Vector3f.UNIT_Y)
                    .mult(new Vector3f(width / 2f, height / 2f, 0f)));
            boolean alignedX = Math.abs(FastMath.cos(baseYaw)) > 0.7f;
            float halfX = alignedX ? width / 2f : 0.14f;
            float halfZ = alignedX ? 0.14f : width / 2f;
            collisionWorld.addBox(colliderId, center.x - halfX, center.z - halfZ, center.x + halfX, center.z + halfZ, true);
        }
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getPromptText() {
        if (levelTransitionTarget > 0) {
            return "[E] Proceed: " + label;
        }
        return (open ? "[E] Close " : "[E] Open ") + label;
    }

    @Override
    public Spatial getSpatial() {
        return pivotNode;
    }

    @Override
    public void onInteract(GameManager gm) {
        if (requiredUnlockAreaId != null && !gm.isAreaUnlocked(requiredUnlockAreaId)) {
            gm.getAudioManager().playError();
            gm.showToast(lockedMessage != null ? lockedMessage : "Locked. Investigate further first.");
            return;
        }
        if (levelTransitionTarget > 0) {
            gm.getAudioManager().playDoor();
            gm.advanceToLevel(levelTransitionTarget);
            return;
        }
        open = !open;
        targetAngle = open ? FastMath.HALF_PI * 0.92f : 0f;
        gm.getAudioManager().playDoor();
        if (collisionWorld != null) {
            collisionWorld.setColliderActive(colliderId, !open);
        }
    }

    @Override
    public void update(float tpf) {
        if (Math.abs(currentAngle - targetAngle) > 0.005f) {
            float dir = Math.signum(targetAngle - currentAngle);
            currentAngle += dir * Math.min(Math.abs(targetAngle - currentAngle), tpf * 2.6f);
            swingNode.setLocalRotation(new Quaternion().fromAngleAxis(currentAngle, Vector3f.UNIT_Y));
        }
    }
}
