package com.seventhwitness.world;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;
import com.jme3.texture.Texture2D;
import com.seventhwitness.player.CollisionWorld;
import com.seventhwitness.utilities.ProceduralModelFactory;
import com.seventhwitness.utilities.ProceduralTextureFactory;

/**
 * Builds architectural rooms, walls, doorways, night windows, and registers static colliders.
 */
public class RoomBuilder {
    private final AssetManager am;
    private final Node parent;
    private final CollisionWorld collisionWorld;

    public RoomBuilder(AssetManager am, Node parent, CollisionWorld collisionWorld) {
        this.am = am;
        this.parent = parent;
        this.collisionWorld = collisionWorld;
    }

    public void addFloor(String name, float cx, float cz, float width, float depth, Texture2D texture, ColorRGBA tint) {
        Box box = new Box(width / 2f, 0.08f, depth / 2f);
        box.scaleTextureCoordinates(new Vector2f(Math.max(1f, width / 2f), Math.max(1f, depth / 2f)));
        Geometry g = new Geometry(name, box);
        g.setMaterial(ProceduralModelFactory.litTextured(am, texture, tint, 8f));
        g.setLocalTranslation(cx, -0.08f, cz);
        g.setShadowMode(RenderQueue.ShadowMode.Receive);
        parent.attachChild(g);
    }

    public void addCeiling(String name, float cx, float y, float cz, float width, float depth, ColorRGBA color) {
        Geometry g = new Geometry(name, new Box(width / 2f, 0.08f, depth / 2f));
        g.setMaterial(ProceduralModelFactory.litColor(am, color, 2f));
        g.setLocalTranslation(cx, y + 0.08f, cz);
        parent.attachChild(g);
    }

    public void addWall(String name, float cx, float cz, float widthX, float height, float depthZ,
                        Texture2D tex, ColorRGBA tint, boolean addCollider) {
        Box box = new Box(widthX / 2f, height / 2f, depthZ / 2f);
        box.scaleTextureCoordinates(new Vector2f(Math.max(1f, Math.max(widthX, depthZ) / 2.5f), 1.5f));
        Geometry g = new Geometry(name, box);
        g.setMaterial(ProceduralModelFactory.litTextured(am, tex, tint, 4f));
        g.setLocalTranslation(cx, height / 2f, cz);
        g.setShadowMode(RenderQueue.ShadowMode.CastAndReceive);
        parent.attachChild(g);

        if (addCollider && collisionWorld != null) {
            collisionWorld.addBox(name, cx - widthX / 2f, cz - depthZ / 2f, cx + widthX / 2f, cz + depthZ / 2f, true);
        }
    }

    /**
     * Creates a wall running along the X axis with a centered doorway gap of doorWidth.
     */
    public void addWallWithDoorwayX(String name, float cx, float cz, float totalWidth, float height,
                                    float thickness, float doorWidth, Texture2D tex, ColorRGBA tint) {
        float sideWidth = (totalWidth - doorWidth) / 2f;
        float doorHeight = 2.30f;
        if (sideWidth > 0.05f) {
            addWall(name + "_Left", cx - doorWidth / 2f - sideWidth / 2f, cz, sideWidth, height, thickness, tex, tint, true);
            addWall(name + "_Right", cx + doorWidth / 2f + sideWidth / 2f, cz, sideWidth, height, thickness, tex, tint, true);
        }
        float lintelH = height - doorHeight;
        if (lintelH > 0.05f) {
            Geometry lintel = new Geometry(name + "_Lintel", new Box(doorWidth / 2f, lintelH / 2f, thickness / 2f));
            lintel.setMaterial(ProceduralModelFactory.litTextured(am, tex, tint, 4f));
            lintel.setLocalTranslation(cx, doorHeight + lintelH / 2f, cz);
            lintel.setShadowMode(RenderQueue.ShadowMode.CastAndReceive);
            parent.attachChild(lintel);
        }
    }

    /**
     * Creates a wall running along the Z axis with a centered doorway gap of doorWidth.
     */
    public void addWallWithDoorwayZ(String name, float cx, float cz, float totalDepth, float height,
                                    float thickness, float doorWidth, Texture2D tex, ColorRGBA tint) {
        float sideDepth = (totalDepth - doorWidth) / 2f;
        float doorHeight = 2.30f;
        if (sideDepth > 0.05f) {
            addWall(name + "_Back", cx, cz - doorWidth / 2f - sideDepth / 2f, thickness, height, sideDepth, tex, tint, true);
            addWall(name + "_Front", cx, cz + doorWidth / 2f + sideDepth / 2f, thickness, height, sideDepth, tex, tint, true);
        }
        float lintelH = height - doorHeight;
        if (lintelH > 0.05f) {
            Geometry lintel = new Geometry(name + "_Lintel", new Box(thickness / 2f, lintelH / 2f, doorWidth / 2f));
            lintel.setMaterial(ProceduralModelFactory.litTextured(am, tex, tint, 4f));
            lintel.setLocalTranslation(cx, doorHeight + lintelH / 2f, cz);
            lintel.setShadowMode(RenderQueue.ShadowMode.CastAndReceive);
            parent.attachChild(lintel);
        }
    }

    public void addNightWindow(String name, Vector3f pos, float width, float height, boolean alongZ) {
        Material frameMat = ProceduralModelFactory.litColor(am, new ColorRGBA(0.16f, 0.14f, 0.13f, 1f), 12f);
        Material glassMat = ProceduralModelFactory.emissiveUnshaded(am, new ColorRGBA(0.14f, 0.22f, 0.34f, 1f));
        float sx = alongZ ? 0.05f : width / 2f;
        float sz = alongZ ? width / 2f : 0.05f;
        Geometry frame = new Geometry(name + "_Frame", new Box(sx + 0.03f, height / 2f + 0.04f, sz + 0.03f));
        frame.setMaterial(frameMat);
        frame.setLocalTranslation(pos);
        parent.attachChild(frame);

        Geometry glass = new Geometry(name + "_Glass", new Box(sx, height / 2f, sz));
        glass.setMaterial(glassMat);
        glass.setLocalTranslation(pos.add(alongZ ? 0.02f : 0f, 0f, alongZ ? 0f : 0.02f));
        parent.attachChild(glass);
    }

    public void addCeilingFixture(String name, Vector3f pos, ColorRGBA glowColor) {
        Geometry fixture = new Geometry(name, new Box(0.35f, 0.04f, 0.16f));
        fixture.setMaterial(ProceduralModelFactory.emissiveUnshaded(am, glowColor));
        fixture.setLocalTranslation(pos);
        parent.attachChild(fixture);
    }

    public void registerFurnitureCollider(String id, float cx, float cz, float halfW, float halfD) {
        if (collisionWorld != null) {
            collisionWorld.addBox(id, cx - halfW, cz - halfD, cx + halfW, cz + halfD, true);
        }
    }
}
