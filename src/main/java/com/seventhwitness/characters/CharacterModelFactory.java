package com.seventhwitness.characters;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;
import com.jme3.scene.shape.Cylinder;
import com.jme3.scene.shape.Sphere;
import com.seventhwitness.utilities.ProceduralModelFactory;

/**
 * Generates stylised realistic 3D human figures for witnesses and Inspector Dev
 * with distinct clothing palettes, head/neck/arms/legs, and expressive silhouettes.
 */
public final class CharacterModelFactory {
    private CharacterModelFactory() {}

    public static Node createCharacterMesh(AssetManager am, CharacterId id) {
        Node root = new Node("Char_" + id.name());

        ColorRGBA coatColor;
        ColorRGBA shirtColor;
        ColorRGBA skinColor;
        ColorRGBA hairColor;
        boolean hasBadge = false;
        boolean hasGlasses = false;

        switch (id) {
            case EVELYN_DSOUZA -> {
                coatColor = new ColorRGBA(0.32f, 0.22f, 0.24f, 1f);
                shirtColor = new ColorRGBA(0.84f, 0.80f, 0.72f, 1f);
                skinColor = new ColorRGBA(0.68f, 0.54f, 0.44f, 1f);
                hairColor = new ColorRGBA(0.68f, 0.68f, 0.70f, 1f);
                hasGlasses = true;
            }
            case RAGHAV_MENON -> {
                coatColor = new ColorRGBA(0.16f, 0.22f, 0.34f, 1f);
                shirtColor = new ColorRGBA(0.70f, 0.76f, 0.84f, 1f);
                skinColor = new ColorRGBA(0.56f, 0.42f, 0.32f, 1f);
                hairColor = new ColorRGBA(0.16f, 0.16f, 0.18f, 1f);
                hasBadge = true;
            }
            case MAYA_SEN -> {
                coatColor = new ColorRGBA(0.42f, 0.14f, 0.16f, 1f);
                shirtColor = new ColorRGBA(0.88f, 0.84f, 0.76f, 1f);
                skinColor = new ColorRGBA(0.64f, 0.48f, 0.38f, 1f);
                hairColor = new ColorRGBA(0.10f, 0.08f, 0.08f, 1f);
            }
            case DEV_MALHOTRA -> {
                coatColor = new ColorRGBA(0.14f, 0.15f, 0.17f, 1f);
                shirtColor = new ColorRGBA(0.76f, 0.78f, 0.80f, 1f);
                skinColor = new ColorRGBA(0.60f, 0.45f, 0.35f, 1f);
                hairColor = new ColorRGBA(0.20f, 0.20f, 0.22f, 1f);
                hasBadge = true;
            }
            case THOMAS_REED -> {
                coatColor = new ColorRGBA(0.28f, 0.25f, 0.22f, 1f);
                shirtColor = new ColorRGBA(0.78f, 0.76f, 0.72f, 1f);
                skinColor = new ColorRGBA(0.74f, 0.60f, 0.50f, 1f);
                hairColor = new ColorRGBA(0.50f, 0.48f, 0.46f, 1f);
            }
            case DANIEL_PRICE -> {
                coatColor = new ColorRGBA(0.20f, 0.28f, 0.24f, 1f);
                shirtColor = new ColorRGBA(0.62f, 0.64f, 0.60f, 1f);
                skinColor = new ColorRGBA(0.72f, 0.58f, 0.48f, 1f);
                hairColor = new ColorRGBA(0.25f, 0.18f, 0.12f, 1f);
            }
            default -> {
                coatColor = new ColorRGBA(0.26f, 0.30f, 0.38f, 1f);
                shirtColor = new ColorRGBA(0.85f, 0.80f, 0.74f, 1f);
                skinColor = new ColorRGBA(0.62f, 0.46f, 0.36f, 1f);
                hairColor = new ColorRGBA(0.12f, 0.10f, 0.10f, 1f);
            }
        }

        Material coatMat = ProceduralModelFactory.litColor(am, coatColor, 6f);
        Material shirtMat = ProceduralModelFactory.litColor(am, shirtColor, 4f);
        Material trouserMat = ProceduralModelFactory.litColor(am, new ColorRGBA(0.14f, 0.14f, 0.16f, 1f), 4f);
        Material skinMat = ProceduralModelFactory.litColor(am, skinColor, 8f);
        Material hairMat = ProceduralModelFactory.litColor(am, hairColor, 10f);

        // Legs
        Geometry leftLeg = new Geometry("LeftLeg", new Cylinder(8, 12, 0.085f, 0.80f, true));
        leftLeg.rotate((float) Math.PI / 2f, 0, 0);
        leftLeg.setMaterial(trouserMat);
        leftLeg.setLocalTranslation(-0.11f, 0.40f, 0f);
        leftLeg.setShadowMode(RenderQueue.ShadowMode.CastAndReceive);
        root.attachChild(leftLeg);

        Geometry rightLeg = new Geometry("RightLeg", new Cylinder(8, 12, 0.085f, 0.80f, true));
        rightLeg.rotate((float) Math.PI / 2f, 0, 0);
        rightLeg.setMaterial(trouserMat);
        rightLeg.setLocalTranslation(0.11f, 0.40f, 0f);
        rightLeg.setShadowMode(RenderQueue.ShadowMode.CastAndReceive);
        root.attachChild(rightLeg);

        // Upper body pivot for idle breathing
        Node torsoNode = new Node("TorsoPivot");
        torsoNode.setLocalTranslation(0f, 0.82f, 0f);
        root.attachChild(torsoNode);

        Geometry jacket = new Geometry("Jacket", new Box(0.22f, 0.30f, 0.13f));
        jacket.setMaterial(coatMat);
        jacket.setLocalTranslation(0f, 0.30f, 0f);
        jacket.setShadowMode(RenderQueue.ShadowMode.CastAndReceive);
        torsoNode.attachChild(jacket);

        Geometry collar = new Geometry("ShirtCollar", new Box(0.08f, 0.12f, 0.135f));
        collar.setMaterial(shirtMat);
        collar.setLocalTranslation(0f, 0.48f, 0.01f);
        torsoNode.attachChild(collar);

        if (hasBadge) {
            Geometry badge = new Geometry("Badge", new Box(0.035f, 0.04f, 0.01f));
            badge.setMaterial(ProceduralModelFactory.litColor(am, new ColorRGBA(0.85f, 0.72f, 0.32f, 1f), 64f));
            badge.setLocalTranslation(0.10f, 0.42f, 0.138f);
            torsoNode.attachChild(badge);
        }

        // Arms
        Geometry leftArm = new Geometry("LeftArm", new Cylinder(8, 10, 0.06f, 0.56f, true));
        leftArm.rotate((float) Math.PI / 2f, 0, 0);
        leftArm.setMaterial(coatMat);
        leftArm.setLocalTranslation(-0.28f, 0.30f, 0f);
        torsoNode.attachChild(leftArm);

        Geometry rightArm = new Geometry("RightArm", new Cylinder(8, 10, 0.06f, 0.56f, true));
        rightArm.rotate((float) Math.PI / 2f, 0, 0);
        rightArm.setMaterial(coatMat);
        rightArm.setLocalTranslation(0.28f, 0.30f, 0f);
        torsoNode.attachChild(rightArm);

        // Head pivot for subtle idle looking
        Node headNode = new Node("HeadPivot");
        headNode.setLocalTranslation(0f, 0.72f, 0f);
        torsoNode.attachChild(headNode);

        Geometry head = new Geometry("Head", new Sphere(12, 16, 0.145f));
        head.setMaterial(skinMat);
        head.setShadowMode(RenderQueue.ShadowMode.CastAndReceive);
        headNode.attachChild(head);

        Geometry hair = new Geometry("Hair", new Sphere(10, 14, 0.152f));
        hair.setMaterial(hairMat);
        hair.setLocalTranslation(0f, 0.045f, -0.035f);
        headNode.attachChild(hair);

        // Eyes
        Material eyeMat = ProceduralModelFactory.litColor(am, new ColorRGBA(0.08f, 0.08f, 0.10f, 1f), 20f);
        Geometry eyeL = new Geometry("EyeL", new Sphere(6, 8, 0.016f));
        eyeL.setMaterial(eyeMat);
        eyeL.setLocalTranslation(-0.048f, 0.02f, 0.132f);
        headNode.attachChild(eyeL);

        Geometry eyeR = new Geometry("EyeR", new Sphere(6, 8, 0.016f));
        eyeR.setMaterial(eyeMat);
        eyeR.setLocalTranslation(0.048f, 0.02f, 0.132f);
        headNode.attachChild(eyeR);

        if (hasGlasses) {
            Material frameMat = ProceduralModelFactory.litColor(am, new ColorRGBA(0.22f, 0.20f, 0.18f, 1f), 40f);
            Geometry bridge = new Geometry("GlassesBridge", new Box(0.075f, 0.008f, 0.01f));
            bridge.setMaterial(frameMat);
            bridge.setLocalTranslation(0f, 0.022f, 0.145f);
            headNode.attachChild(bridge);
        }

        return root;
    }
}
