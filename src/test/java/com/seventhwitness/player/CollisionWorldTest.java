package com.seventhwitness.player;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CollisionWorldTest {

    @Test
    void resolvesAxisSlidingAndDynamicDoorUnlock() {
        CollisionWorld world = new CollisionWorld();
        world.addBox("WALL", -2f, -2f, 2f, -1.8f, true);
        world.addBox("DOOR", -0.7f, 1.0f, 0.7f, 1.2f, true);

        // Blocked along Z by door
        float[] moved = world.resolveMove(0f, 0.5f, 0.3f, 0.9f, 0.35f);
        assertEquals(0.3f, moved[0], 0.001f);
        assertEquals(0.5f, moved[1], 0.001f);

        // Opening door allows passing through
        world.setColliderActive("DOOR", false);
        float[] passed = world.resolveMove(0f, 0.5f, 0.3f, 1.1f, 0.35f);
        assertEquals(1.1f, passed[1], 0.001f);
    }
}
