package com.seventhwitness.player;

import com.jme3.light.SpotLight;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Node;
import com.seventhwitness.audio.AudioManager;
import com.seventhwitness.core.GameSettings;

/**
 * Handles WASD movement, Shift sprint, flashlight (F) toggle, footsteps,
 * and AABB collision resolution in 3D space.
 */
public class PlayerController {
    private static final float WALK_SPEED = 3.55f;
    private static final float SPRINT_SPEED = 5.45f;
    private static final float PLAYER_RADIUS = 0.36f;

    private final Vector3f position = new Vector3f(0f, 0f, 4f);
    private final FirstPersonCamera fpCamera;
    private final CollisionWorld collisionWorld;
    private final SpotLight flashlight;
    private boolean flashlightOn = false;

    private boolean moveForward;
    private boolean moveBackward;
    private boolean moveLeft;
    private boolean moveRight;
    private boolean sprinting;

    private float footstepCooldown = 0f;

    public PlayerController(Camera camera, CollisionWorld collisionWorld) {
        this.fpCamera = new FirstPersonCamera(camera);
        this.collisionWorld = collisionWorld;

        this.flashlight = new SpotLight();
        this.flashlight.setColor(new ColorRGBA(0.95f, 0.93f, 0.85f, 1f).mult(1.65f));
        this.flashlight.setSpotRange(19f);
        this.flashlight.setSpotInnerAngle(10f * FastMath.DEG_TO_RAD);
        this.flashlight.setSpotOuterAngle(24f * FastMath.DEG_TO_RAD);
    }

    public void attachFlashlight(Node rootNode) {
        if (flashlightOn) {
            rootNode.removeLight(flashlight);
            rootNode.addLight(flashlight);
        }
    }

    public void spawnAt(Vector3f spawnPos, float yawRadians) {
        this.position.set(spawnPos.x, 0f, spawnPos.z);
        this.fpCamera.stopCinematic();
        this.fpCamera.setLookAngles(yawRadians, 0f);
        clearMovementFlags();
    }

    public void clearMovementFlags() {
        moveForward = false;
        moveBackward = false;
        moveLeft = false;
        moveRight = false;
        sprinting = false;
    }

    public void setMoveForward(boolean moveForward) {
        this.moveForward = moveForward;
    }

    public void setMoveBackward(boolean moveBackward) {
        this.moveBackward = moveBackward;
    }

    public void setMoveLeft(boolean moveLeft) {
        this.moveLeft = moveLeft;
    }

    public void setMoveRight(boolean moveRight) {
        this.moveRight = moveRight;
    }

    public void setSprinting(boolean sprinting) {
        this.sprinting = sprinting;
    }

    public boolean isFlashlightOn() {
        return flashlightOn;
    }

    public void toggleFlashlight(Node rootNode, AudioManager audio) {
        flashlightOn = !flashlightOn;
        if (flashlightOn) {
            rootNode.addLight(flashlight);
        } else {
            rootNode.removeLight(flashlight);
        }
        if (audio != null) {
            audio.playClick();
        }
    }

    public void update(float tpf, Camera cam, GameSettings settings, AudioManager audio) {
        Vector3f dir = new Vector3f();
        Vector3f forward = fpCamera.getForwardXZ();
        Vector3f right = fpCamera.getRightXZ();

        if (moveForward) dir.addLocal(forward);
        if (moveBackward) dir.subtractLocal(forward);
        if (moveRight) dir.addLocal(right);
        if (moveLeft) dir.subtractLocal(right);

        boolean moving = dir.lengthSquared() > 0.001f && !fpCamera.isCinematicActive();
        if (moving) {
            dir.normalizeLocal();
            float speed = sprinting ? SPRINT_SPEED : WALK_SPEED;
            float targetX = position.x + dir.x * speed * tpf;
            float targetZ = position.z + dir.z * speed * tpf;
            float[] resolved = collisionWorld.resolveMove(position.x, position.z, targetX, targetZ, PLAYER_RADIUS);
            position.x = resolved[0];
            position.z = resolved[1];

            footstepCooldown -= tpf;
            if (footstepCooldown <= 0f) {
                if (audio != null) {
                    audio.playFootstep();
                }
                footstepCooldown = sprinting ? 0.34f : 0.48f;
            }
        } else {
            footstepCooldown = 0.08f;
        }

        fpCamera.update(tpf, position, moving, sprinting);

        if (flashlightOn && cam != null) {
            flashlight.setPosition(cam.getLocation().add(cam.getDirection().mult(0.18f)));
            flashlight.setDirection(cam.getDirection());
        }
    }

    public FirstPersonCamera getCameraController() {
        return fpCamera;
    }

    public Vector3f getPosition() {
        return position;
    }
}
