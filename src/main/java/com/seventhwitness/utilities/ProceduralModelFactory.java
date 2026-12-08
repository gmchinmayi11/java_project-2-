package com.seventhwitness.utilities;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;
import com.jme3.scene.shape.Cylinder;
import com.jme3.scene.shape.Sphere;
import com.jme3.texture.Texture2D;

/**
 * Builds rich, multi-part 3D props and architectural furniture using jMonkeyEngine primitives
 * and procedural PBR/Phong materials so every room looks grounded and tactile.
 */
public final class ProceduralModelFactory {
    private ProceduralModelFactory() {}

    public static Material litColor(AssetManager am, ColorRGBA color, float shininess) {
        Material mat = new Material(am, "Common/MatDefs/Light/Lighting.j3md");
        mat.setBoolean("UseMaterialColors", true);
        mat.setColor("Ambient", color.mult(0.45f));
        mat.setColor("Diffuse", color);
        mat.setColor("Specular", new ColorRGBA(0.25f, 0.25f, 0.25f, 1.0f));
        mat.setFloat("Shininess", shininess);
        return mat;
    }

    public static Material litTextured(AssetManager am, Texture2D texture, ColorRGBA tint, float shininess) {
        Material mat = new Material(am, "Common/MatDefs/Light/Lighting.j3md");
        mat.setTexture("DiffuseMap", texture);
        mat.setBoolean("UseMaterialColors", true);
        mat.setColor("Ambient", tint.mult(0.45f));
        mat.setColor("Diffuse", tint);
        mat.setColor("Specular", new ColorRGBA(0.22f, 0.22f, 0.22f, 1.0f));
        mat.setFloat("Shininess", shininess);
        return mat;
    }

    public static Material emissiveUnshaded(AssetManager am, ColorRGBA color) {
        Material mat = new Material(am, "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setColor("Color", color);
        return mat;
    }

    public static Material screenTextured(AssetManager am, Texture2D texture) {
        Material mat = new Material(am, "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setTexture("ColorMap", texture);
        return mat;
    }

    public static Node createDesk(AssetManager am, String name, float width, float depth, float height) {
        Node desk = new Node(name);
        Material wood = litTextured(am, ProceduralTextureFactory.getWoodTexture("desk", 92, 62, 42),
                ColorRGBA.White, 16f);
        Material metal = litTextured(am, ProceduralTextureFactory.getBrushedMetalTexture("desk_leg", 62, 65, 70),
                ColorRGBA.White, 32f);

        Geometry top = new Geometry(name + "_Top", new Box(width / 2f, 0.04f, depth / 2f));
        top.setMaterial(wood);
        top.setLocalTranslation(0f, height - 0.04f, 0f);
        top.setShadowMode(RenderQueue.ShadowMode.CastAndReceive);
        desk.attachChild(top);

        float legH = (height - 0.08f) / 2f;
        float lx = width / 2f - 0.08f;
        float lz = depth / 2f - 0.08f;
        Vector3f[] legs = {
                new Vector3f(-lx, legH, -lz),
                new Vector3f(lx, legH, -lz),
                new Vector3f(-lx, legH, lz),
                new Vector3f(lx, legH, lz)
        };
        for (int i = 0; i < legs.length; i++) {
            Geometry leg = new Geometry(name + "_Leg" + i, new Box(0.035f, legH, 0.035f));
            leg.setMaterial(metal);
            leg.setLocalTranslation(legs[i]);
            leg.setShadowMode(RenderQueue.ShadowMode.CastAndReceive);
            desk.attachChild(leg);
        }
        return desk;
    }

    public static Node createChair(AssetManager am, String name, ColorRGBA upholsteryColor) {
        Node chair = new Node(name);
        Material fabric = litColor(am, upholsteryColor, 4f);
        Material metal = litTextured(am, ProceduralTextureFactory.getBrushedMetalTexture("chair_frame", 55, 58, 62),
                ColorRGBA.White, 40f);

        Geometry seat = new Geometry(name + "_Seat", new Box(0.24f, 0.04f, 0.24f));
        seat.setMaterial(fabric);
        seat.setLocalTranslation(0, 0.45f, 0);
        seat.setShadowMode(RenderQueue.ShadowMode.CastAndReceive);
        chair.attachChild(seat);

        Geometry back = new Geometry(name + "_Back", new Box(0.24f, 0.28f, 0.04f));
        back.setMaterial(fabric);
        back.setLocalTranslation(0, 0.74f, -0.21f);
        back.setShadowMode(RenderQueue.ShadowMode.CastAndReceive);
        chair.attachChild(back);

        float[] coords = {-0.20f, 0.20f};
        int idx = 0;
        for (float cx : coords) {
            for (float cz : coords) {
                Geometry leg = new Geometry(name + "_Leg" + (idx++), new Box(0.025f, 0.21f, 0.025f));
                leg.setMaterial(metal);
                leg.setLocalTranslation(cx, 0.21f, cz);
                leg.setShadowMode(RenderQueue.ShadowMode.CastAndReceive);
                chair.attachChild(leg);
            }
        }
        return chair;
    }

    public static Node createFilingCabinet(AssetManager am, String name, int drawerCount) {
        Node cabinet = new Node(name);
        Material bodyMat = litTextured(am, ProceduralTextureFactory.getBrushedMetalTexture("cabinet", 72, 76, 82),
                ColorRGBA.White, 28f);
        Material handleMat = litColor(am, new ColorRGBA(0.75f, 0.73f, 0.68f, 1f), 64f);

        float width = 0.56f;
        float depth = 0.62f;
        float height = 0.36f * drawerCount + 0.14f;

        Geometry body = new Geometry(name + "_Body", new Box(width / 2f, height / 2f, depth / 2f));
        body.setMaterial(bodyMat);
        body.setLocalTranslation(0, height / 2f, 0);
        body.setShadowMode(RenderQueue.ShadowMode.CastAndReceive);
        cabinet.attachChild(body);

        for (int i = 0; i < drawerCount; i++) {
            float dy = 0.22f + i * 0.34f;
            Geometry face = new Geometry(name + "_DrawerFace" + i, new Box(width * 0.44f, 0.14f, 0.02f));
            face.setMaterial(bodyMat);
            face.setLocalTranslation(0, dy, depth / 2f + 0.01f);
            cabinet.attachChild(face);

            Geometry handle = new Geometry(name + "_Handle" + i, new Box(0.09f, 0.015f, 0.02f));
            handle.setMaterial(handleMat);
            handle.setLocalTranslation(0, dy + 0.02f, depth / 2f + 0.03f);
            cabinet.attachChild(handle);
        }
        return cabinet;
    }

    public static Node createBookshelf(AssetManager am, String name, float width, float height, int shelves) {
        Node shelf = new Node(name);
        Material wood = litTextured(am, ProceduralTextureFactory.getWoodTexture("shelf", 82, 54, 34),
                ColorRGBA.White, 12f);

        Geometry left = new Geometry(name + "_L", new Box(0.03f, height / 2f, 0.18f));
        left.setMaterial(wood);
        left.setLocalTranslation(-width / 2f + 0.03f, height / 2f, 0);
        left.setShadowMode(RenderQueue.ShadowMode.CastAndReceive);
        shelf.attachChild(left);

        Geometry right = new Geometry(name + "_R", new Box(0.03f, height / 2f, 0.18f));
        right.setMaterial(wood);
        right.setLocalTranslation(width / 2f - 0.03f, height / 2f, 0);
        right.setShadowMode(RenderQueue.ShadowMode.CastAndReceive);
        shelf.attachChild(right);

        Geometry back = new Geometry(name + "_Back", new Box(width / 2f, height / 2f, 0.02f));
        back.setMaterial(wood);
        back.setLocalTranslation(0, height / 2f, -0.17f);
        shelf.attachChild(back);

        ColorRGBA[] spinePalette = {
                new ColorRGBA(0.45f, 0.14f, 0.15f, 1f),
                new ColorRGBA(0.18f, 0.28f, 0.38f, 1f),
                new ColorRGBA(0.22f, 0.32f, 0.24f, 1f),
                new ColorRGBA(0.42f, 0.34f, 0.22f, 1f)
        };

        for (int s = 0; s <= shelves; s++) {
            float y = 0.08f + s * ((height - 0.16f) / shelves);
            Geometry plank = new Geometry(name + "_Plank" + s, new Box(width / 2f - 0.03f, 0.02f, 0.18f));
            plank.setMaterial(wood);
            plank.setLocalTranslation(0, y, 0);
            shelf.attachChild(plank);

            if (s < shelves) {
                int books = (int) (width / 0.14f);
                for (int b = 0; b < books; b++) {
                    if ((s + b) % 5 == 0) {
                        continue;
                    }
                    float bx = -width / 2f + 0.12f + b * 0.12f;
                    Geometry book = new Geometry(name + "_Book_" + s + "_" + b, new Box(0.035f, 0.12f, 0.11f));
                    book.setMaterial(litColor(am, spinePalette[(s + b) % spinePalette.length], 6f));
                    book.setLocalTranslation(bx, y + 0.14f, 0.02f);
                    shelf.attachChild(book);
                }
            }
        }
        return shelf;
    }

    public static Node createDeskLamp(AssetManager am, String name) {
        Node lamp = new Node(name);
        Material brass = litColor(am, new ColorRGBA(0.62f, 0.48f, 0.24f, 1f), 48f);
        Material shadeMat = litColor(am, new ColorRGBA(0.15f, 0.34f, 0.22f, 1f), 14f);
        Material bulbMat = emissiveUnshaded(am, new ColorRGBA(1.0f, 0.88f, 0.62f, 1f));

        Geometry base = new Geometry(name + "_Base", new Cylinder(12, 16, 0.10f, 0.03f, true));
        base.rotate((float) Math.PI / 2f, 0, 0);
        base.setMaterial(brass);
        base.setLocalTranslation(0, 0.015f, 0);
        lamp.attachChild(base);

        Geometry stem = new Geometry(name + "_Stem", new Cylinder(8, 12, 0.015f, 0.28f, true));
        stem.rotate((float) Math.PI / 2f, 0, 0);
        stem.setMaterial(brass);
        stem.setLocalTranslation(0, 0.16f, 0);
        lamp.attachChild(stem);

        Geometry shade = new Geometry(name + "_Shade", new Box(0.14f, 0.055f, 0.09f));
        shade.setMaterial(shadeMat);
        shade.setLocalTranslation(0, 0.32f, 0.04f);
        lamp.attachChild(shade);

        Geometry bulb = new Geometry(name + "_Bulb", new Sphere(8, 8, 0.035f));
        bulb.setMaterial(bulbMat);
        bulb.setLocalTranslation(0, 0.28f, 0.04f);
        lamp.attachChild(bulb);
        return lamp;
    }

    public static Node createCctvMonitor(AssetManager am, String name, int camIndex, boolean offline) {
        Node monitor = new Node(name);
        Material casing = litColor(am, new ColorRGBA(0.14f, 0.15f, 0.17f, 1f), 18f);
        Material screen = screenTextured(am, ProceduralTextureFactory.getCctvMonitorTexture(camIndex, offline));

        Geometry housing = new Geometry(name + "_Housing", new Box(0.28f, 0.20f, 0.05f));
        housing.setMaterial(casing);
        monitor.attachChild(housing);

        Geometry face = new Geometry(name + "_Screen", new Box(0.24f, 0.16f, 0.01f));
        face.setMaterial(screen);
        face.setLocalTranslation(0, 0, 0.052f);
        monitor.attachChild(face);
        return monitor;
    }

    public static Node createDocumentProp(AssetManager am, String name, String texKey) {
        Node doc = new Node(name);
        Material mat = litTextured(am, ProceduralTextureFactory.getDocumentTexture(texKey), ColorRGBA.White, 4f);
        Geometry sheet = new Geometry(name + "_Sheet", new Box(0.14f, 0.008f, 0.19f));
        sheet.setMaterial(mat);
        doc.attachChild(sheet);
        return doc;
    }

    public static Node createFolderProp(AssetManager am, String name, ColorRGBA color) {
        Node folder = new Node(name);
        Material mat = litColor(am, color, 4f);
        Geometry cover = new Geometry(name + "_Cover", new Box(0.15f, 0.015f, 0.20f));
        cover.setMaterial(mat);
        folder.attachChild(cover);

        Geometry page = new Geometry(name + "_Page", new Box(0.135f, 0.017f, 0.185f));
        page.setMaterial(litColor(am, new ColorRGBA(0.92f, 0.88f, 0.78f, 1f), 2f));
        page.setLocalTranslation(0.01f, 0.002f, 0);
        folder.attachChild(page);
        return folder;
    }

    public static Node createTapeRecorder(AssetManager am, String name) {
        Node rec = new Node(name);
        Material chassis = litColor(am, new ColorRGBA(0.18f, 0.19f, 0.21f, 1f), 26f);
        Material reelMat = litColor(am, new ColorRGBA(0.68f, 0.68f, 0.72f, 1f), 50f);
        Material ledMat = emissiveUnshaded(am, new ColorRGBA(0.85f, 0.22f, 0.18f, 1f));

        Geometry body = new Geometry(name + "_Body", new Box(0.24f, 0.08f, 0.18f));
        body.setMaterial(chassis);
        rec.attachChild(body);

        for (int i = -1; i <= 1; i += 2) {
            Geometry reel = new Geometry(name + "_Reel" + i, new Cylinder(8, 16, 0.075f, 0.02f, true));
            reel.rotate((float) Math.PI / 2f, 0, 0);
            reel.setMaterial(reelMat);
            reel.setLocalTranslation(i * 0.10f, 0.09f, -0.02f);
            rec.attachChild(reel);
        }

        Geometry led = new Geometry(name + "_Led", new Sphere(6, 6, 0.012f));
        led.setMaterial(ledMat);
        led.setLocalTranslation(0.18f, 0.085f, 0.12f);
        rec.attachChild(led);
        return rec;
    }

    public static Node createSafe(AssetManager am, String name) {
        Node safe = new Node(name);
        Material steel = litTextured(am, ProceduralTextureFactory.getBrushedMetalTexture("safe", 48, 52, 56),
                ColorRGBA.White, 36f);
        Material dialMat = litColor(am, new ColorRGBA(0.72f, 0.72f, 0.75f, 1f), 80f);

        Geometry body = new Geometry(name + "_Body", new Box(0.42f, 0.52f, 0.40f));
        body.setMaterial(steel);
        body.setLocalTranslation(0, 0.52f, 0);
        body.setShadowMode(RenderQueue.ShadowMode.CastAndReceive);
        safe.attachChild(body);

        Geometry dial = new Geometry(name + "_Dial", new Cylinder(8, 16, 0.08f, 0.03f, true));
        dial.setMaterial(dialMat);
        dial.setLocalTranslation(0, 0.56f, 0.415f);
        safe.attachChild(dial);
        return safe;
    }

    public static Node createWallClock(AssetManager am, String name) {
        Node clock = new Node(name);
        Material rim = litColor(am, new ColorRGBA(0.15f, 0.14f, 0.13f, 1f), 20f);
        Material face = litColor(am, new ColorRGBA(0.91f, 0.89f, 0.83f, 1f), 4f);
        Geometry frame = new Geometry(name + "_Rim", new Cylinder(8, 20, 0.22f, 0.04f, true));
        frame.setMaterial(rim);
        clock.attachChild(frame);

        Geometry dial = new Geometry(name + "_Face", new Cylinder(8, 20, 0.19f, 0.045f, true));
        dial.setMaterial(face);
        clock.attachChild(dial);
        return clock;
    }
}
