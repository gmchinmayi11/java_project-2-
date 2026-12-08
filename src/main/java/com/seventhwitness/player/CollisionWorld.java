package com.seventhwitness.player;

import java.util.HashMap;
import java.util.Map;

/**
 * Axis-aligned 2D-XZ collision registry with dynamic collider toggling for doors
 * and smooth axis-separated wall sliding.
 */
public class CollisionWorld {
    public static class Aabb {
        public final String id;
        public final float minX;
        public final float minZ;
        public final float maxX;
        public final float maxZ;
        public boolean active;

        public Aabb(String id, float minX, float minZ, float maxX, float maxZ, boolean active) {
            this.id = id;
            this.minX = Math.min(minX, maxX);
            this.minZ = Math.min(minZ, maxZ);
            this.maxX = Math.max(minX, maxX);
            this.maxZ = Math.max(minZ, maxZ);
            this.active = active;
        }
    }

    private final Map<String, Aabb> colliders = new HashMap<>();

    public void clear() {
        colliders.clear();
    }

    public void addBox(String id, float minX, float minZ, float maxX, float maxZ, boolean active) {
        colliders.put(id, new Aabb(id, minX, minZ, maxX, maxZ, active));
    }

    public void setColliderActive(String id, boolean active) {
        Aabb box = colliders.get(id);
        if (box != null) {
            box.active = active;
        }
    }

    public boolean collides(float x, float z, float radius) {
        for (Aabb box : colliders.values()) {
            if (!box.active) {
                continue;
            }
            if (x + radius > box.minX && x - radius < box.maxX
                    && z + radius > box.minZ && z - radius < box.maxZ) {
                return true;
            }
        }
        return false;
    }

    /**
     * Resolves movement from (curX, curZ) toward (targetX, targetZ) with separate X/Z wall sliding.
     */
    public float[] resolveMove(float curX, float curZ, float targetX, float targetZ, float radius) {
        float finalX = curX;
        float finalZ = curZ;

        if (!collides(targetX, curZ, radius)) {
            finalX = targetX;
        }
        if (!collides(finalX, targetZ, radius)) {
            finalZ = targetZ;
        }
        return new float[]{finalX, finalZ};
    }

    public int getColliderCount() {
        return colliders.size();
    }
}
