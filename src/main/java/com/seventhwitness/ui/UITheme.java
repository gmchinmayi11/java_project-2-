package com.seventhwitness.ui;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Quad;
import com.jme3.texture.Texture2D;

/**
 * Shared visual palette and jME guiNode builders for charcoal panels,
 * muted cream documents, deep burgundy accents, and crisp typography.
 */
public final class UITheme {
    public static final ColorRGBA BG_CHARCOAL = new ColorRGBA(0.07f, 0.075f, 0.088f, 0.94f);
    public static final ColorRGBA PANEL_DARK = new ColorRGBA(0.11f, 0.115f, 0.135f, 0.96f);
    public static final ColorRGBA PANEL_BORDER = new ColorRGBA(0.32f, 0.30f, 0.28f, 0.95f);
    public static final ColorRGBA BURGUNDY = new ColorRGBA(0.46f, 0.11f, 0.14f, 1.0f);
    public static final ColorRGBA BURGUNDY_HOVER = new ColorRGBA(0.60f, 0.16f, 0.20f, 1.0f);
    public static final ColorRGBA BTN_NORMAL = new ColorRGBA(0.16f, 0.17f, 0.20f, 0.96f);
    public static final ColorRGBA BTN_HOVER = new ColorRGBA(0.24f, 0.25f, 0.30f, 0.98f);
    public static final ColorRGBA CREAM_DOC = new ColorRGBA(0.91f, 0.87f, 0.78f, 0.98f);
    public static final ColorRGBA TEXT_LIGHT = new ColorRGBA(0.93f, 0.91f, 0.86f, 1.0f);
    public static final ColorRGBA TEXT_MUTED = new ColorRGBA(0.68f, 0.67f, 0.64f, 1.0f);
    public static final ColorRGBA TEXT_GOLD = new ColorRGBA(0.88f, 0.74f, 0.44f, 1.0f);
    public static final ColorRGBA TEXT_INK = new ColorRGBA(0.12f, 0.11f, 0.10f, 1.0f);
    public static final ColorRGBA TEXT_ERROR = new ColorRGBA(0.90f, 0.34f, 0.32f, 1.0f);
    public static final ColorRGBA TEXT_SUCCESS = new ColorRGBA(0.45f, 0.80f, 0.56f, 1.0f);

    private UITheme() {}

    public static BitmapFont loadDefaultFont(AssetManager am) {
        return am.loadFont("Interface/Fonts/Default.fnt");
    }

    public static Geometry createQuad(AssetManager am, String name, float x, float y, float w, float h, float z, ColorRGBA color) {
        Geometry g = new Geometry(name, new Quad(w, h));
        Material mat = new Material(am, "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setColor("Color", color);
        mat.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Alpha);
        g.setMaterial(mat);
        g.setLocalTranslation(x, y, z);
        return g;
    }

    public static Geometry createTexturedQuad(AssetManager am, String name, float x, float y, float w, float h, float z, Texture2D tex) {
        Geometry g = new Geometry(name, new Quad(w, h));
        Material mat = new Material(am, "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setTexture("ColorMap", tex);
        g.setMaterial(mat);
        g.setLocalTranslation(x, y, z);
        return g;
    }

    public static void addBorderedPanel(AssetManager am, Node parent, String name,
                                        float x, float y, float w, float h, float z,
                                        ColorRGBA fill, ColorRGBA border) {
        parent.attachChild(createQuad(am, name + "_Border", x - 2f, y - 2f, w + 4f, h + 4f, z, border));
        parent.attachChild(createQuad(am, name + "_Fill", x, y, w, h, z + 0.05f, fill));
    }

    public static BitmapText createText(BitmapFont font, String text, float size, ColorRGBA color, float x, float y, float z) {
        BitmapText bt = new BitmapText(font);
        bt.setSize(size);
        bt.setColor(color);
        bt.setText(text != null ? text : "");
        bt.setLocalTranslation(x, y, z);
        return bt;
    }
}
