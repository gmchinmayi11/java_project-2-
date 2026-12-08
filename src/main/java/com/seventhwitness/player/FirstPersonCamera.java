package com.seventhwitness.player;

import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.seventhwitness.core.GameSettings;
import com.seventhwitness.utilities.MathUtils;

/**
 * First-person camera with smooth mouse look, sensitivity scaling, pitch clamping,
 * head-bob, and cinematic interpolation support.
 */
public class FirstPersonCamera {
    private static final float BASE_EYE_HEIGHT = 1.68f;
    private static final float MAX_PITCH = 80f * FastMath.DEG_TO_RAD;

    private final Camera camera;
    private float yaw = 0f;
    private float pitch = 0f;
    private float targetYaw = 0f;
    private float targetPitch = 0f;
    private float bobTimer = 0f;

    // Cinematic override state
    private boolean cinematicActive = false;
    private Vector3f cinematicStartPos;
    private Vector3f cinematicEndPos;
    private Quaternion cinematicStartRot;
    private Quaternion cinematicEndRot;
    private float cinematicDuration = 1.5f;
    private float cinematicElapsed = 0f;

    public FirstPersonCamera(Camera camera) {
        this.camera = camera;
    }

    public void setLookAngles(float yawRadians, float pitchRadians) {
        this.yaw = yawRadians;
        this.targetYaw = yawRadians;
        this.pitch = MathUtils.clamp(pitchRadians, -MAX_PITCH, MAX_PITCH);
        this.targetPitch = this.pitch;
        applyCameraTransform(camera.getLocation(), 0f);
    }

    public void addLookDelta(float dx, float dy, GameSettings settings) {
        if (cinematicActive) {
            return;
        }
        float sens = settings != null ? settings.getMouseSensitivity() : 1.0f;
        float invert = (settings != null && settings.isInvertY()) ? -1.0f : 1.0f;
        targetYaw -= dx * 0.0022f * sens;
        targetPitch = MathUtils.clamp(targetPitch - dy * 0.0020f * sens * invert, -MAX_PITCH, MAX_PITCH);
    }

    public void startCinematicGlide(Vector3f endPos, Vector3f lookTarget, float durationSeconds) {
        this.cinematicActive = true;
        this.cinematicStartPos = camera.getLocation().clone();
        this.cinematicEndPos = endPos.clone();
        this.cinematicStartRot = camera.getRotation().clone();
        Quaternion targetRot = new Quaternion();
        targetRot.lookAt(lookTarget.subtract(endPos).normalizeLocal(), Vector3f.UNIT_Y);
        this.cinematicEndRot = targetRot;
        this.cinematicDuration = Math.max(0.25f, durationSeconds);
        this.cinematicElapsed = 0f;
    }

    public void stopCinematic() {
        this.cinematicActive = false;
    }

    public boolean isCinematicActive() {
        return cinematicActive;
    }

    public void update(float tpf, Vector3f playerBasePos, boolean isMoving, boolean sprinting) {
        if (cinematicActive) {
            cinematicElapsed += tpf;
            float u = MathUtils.clamp(cinematicElapsed / cinematicDuration, 0f, 1f);
            float smooth = u * u * (3f - 2f * u);
            Vector3f pos = new Vector3f().interpolateLocal(cinematicStartPos, cinematicEndPos, smooth);
            Quaternion rot = new Quaternion().slerp(cinematicStartRot, cinematicEndRot, smooth);
            camera.setLocation(pos);
            camera.setRotation(rot);
            if (u >= 1f) {
                cinematicActive = false;
            }
            return;
        }

        float smoothRate = Math.min(1f, tpf * 22f);
        yaw = MathUtils.lerp(yaw, targetYaw, smoothRate);
        pitch = MathUtils.lerp(pitch, targetPitch, smoothRate);

        float bobOffset = 0f;
        if (isMoving) {
            bobTimer += tpf * (sprinting ? 11.5f : 7.8f);
            bobOffset = FastMath.sin(bobTimer) * (sprinting ? 0.036f : 0.022f);
        } else {
            bobTimer = 0f;
        }

        Vector3f eyePos = new Vector3f(playerBasePos.x, BASE_EYE_HEIGHT + bobOffset, playerBasePos.z);
        applyCameraTransform(eyePos, tpf);
    }

    private void applyCameraTransform(Vector3f eyePos, float tpf) {
        Quaternion rot = new Quaternion().fromAngles(pitch, yaw, 0f);
        camera.setLocation(eyePos);
        camera.setRotation(rot);
    }

    public Vector3f getForwardXZ() {
        return new Vector3f(-FastMath.sin(yaw), 0f, -FastMath.cos(yaw)).normalizeLocal();
    }

    public Vector3f getRightXZ() {
        return new Vector3f(FastMath.cos(yaw), 0f, -FastMath.sin(yaw)).normalizeLocal();
    }

    public float getYaw() {
        return yaw;
    }

    public void applyFov(float fov) {
        if (camera != null) {
            float aspect = (float) camera.getWidth() / Math.max(1f, (float) camera.getHeight());
            camera.setFrustumPerspective(fov, aspect, 0.08f, 180f);
        }
    }
}
