package com.seventhwitness.interaction;

import com.jme3.collision.CollisionResult;
import com.jme3.collision.CollisionResults;
import com.jme3.math.Ray;
import com.jme3.renderer.Camera;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.seventhwitness.core.GameManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Performs center-screen raycasting against registered Interactables and dispatches [E] interactions.
 */
public class InteractionManager {
    private static final float MAX_INTERACT_DISTANCE = 3.8f;

    private final Map<String, Interactable> byId = new HashMap<>();
    private final List<Interactable> all = new ArrayList<>();
    private Node levelRoot;
    private Interactable focused;

    public void reset(Node levelRoot) {
        this.levelRoot = levelRoot;
        byId.clear();
        all.clear();
        focused = null;
    }

    public void register(Interactable interactable) {
        if (interactable == null || interactable.getSpatial() == null) {
            return;
        }
        interactable.getSpatial().setUserData("interactableId", interactable.getId());
        byId.put(interactable.getId(), interactable);
        all.add(interactable);
    }

    public void update(float tpf, Camera cam) {
        for (Interactable item : all) {
            item.update(tpf);
        }
        focused = findFocused(cam);
    }

    private Interactable findFocused(Camera cam) {
        if (levelRoot == null || cam == null) {
            return null;
        }
        Ray ray = new Ray(cam.getLocation(), cam.getDirection());
        CollisionResults results = new CollisionResults();
        levelRoot.collideWith(ray, results);
        for (int i = 0; i < results.size(); i++) {
            CollisionResult cr = results.getCollision(i);
            if (cr.getDistance() > MAX_INTERACT_DISTANCE) {
                break;
            }
            Spatial cur = cr.getGeometry();
            while (cur != null) {
                String id = cur.getUserData("interactableId");
                if (id != null && byId.containsKey(id)) {
                    return byId.get(id);
                }
                cur = cur.getParent();
            }
        }
        return null;
    }

    public Interactable getFocused() {
        return focused;
    }

    public String getFocusedPrompt() {
        return focused != null ? focused.getPromptText() : "";
    }

    public void triggerFocused(GameManager gm) {
        if (focused != null) {
            focused.onInteract(gm);
        }
    }
}
