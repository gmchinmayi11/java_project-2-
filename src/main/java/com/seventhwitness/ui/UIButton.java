package com.seventhwitness.ui;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;

/**
 * Interactive rectangular button rendered directly on jMonkeyEngine's guiNode.
 */
public class UIButton implements UIWidget {
    private final Node node = new Node("UIButton");
    private final Geometry bg;
    private final Geometry accentBar;
    private final BitmapText labelText;
    private final float x, y, w, h;
    private final ColorRGBA normalColor;
    private final ColorRGBA hoverColor;
    private Runnable action;
    private boolean enabled = true;

    public UIButton(AssetManager am, BitmapFont font, String label,
                    float x, float y, float w, float h, float z,
                    boolean primary, Runnable action) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.normalColor = primary ? UITheme.BURGUNDY : UITheme.BTN_NORMAL;
        this.hoverColor = primary ? UITheme.BURGUNDY_HOVER : UITheme.BTN_HOVER;
        this.action = action;

        Geometry border = UITheme.createQuad(am, "BtnBorder", x - 1.5f, y - 1.5f, w + 3f, h + 3f, z, UITheme.PANEL_BORDER);
        bg = UITheme.createQuad(am, "BtnBg", x, y, w, h, z + 0.05f, normalColor);
        accentBar = UITheme.createQuad(am, "BtnAccent", x, y, 4f, h, z + 0.10f,
                primary ? UITheme.TEXT_GOLD : UITheme.BURGUNDY);

        float fontSize = Math.max(15f, Math.min(20f, h * 0.44f));
        labelText = UITheme.createText(font, label, fontSize, UITheme.TEXT_LIGHT, 0, 0, z + 0.15f);
        centerLabel();

        node.attachChild(border);
        node.attachChild(bg);
        node.attachChild(accentBar);
        node.attachChild(labelText);
    }

    private void centerLabel() {
        float tw = labelText.getLineWidth();
        float th = labelText.getLineHeight();
        labelText.setLocalTranslation(
                x + (w - tw) / 2f,
                y + (h + th) / 2f - 2f,
                labelText.getLocalTranslation().z
        );
    }

    public Node getNode() {
        return node;
    }

    public void setText(String text) {
        labelText.setText(text);
        centerLabel();
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            bg.getMaterial().setColor("Color", new ColorRGBA(0.11f, 0.11f, 0.12f, 0.65f));
            labelText.setColor(UITheme.TEXT_MUTED);
        } else {
            bg.getMaterial().setColor("Color", normalColor);
            labelText.setColor(UITheme.TEXT_LIGHT);
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public boolean contains(float mx, float my) {
        return enabled && mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public void setHovered(boolean hovered) {
        if (!enabled) {
            return;
        }
        bg.getMaterial().setColor("Color", hovered ? hoverColor : normalColor);
        accentBar.getMaterial().setColor("Color", hovered ? UITheme.TEXT_GOLD : UITheme.BURGUNDY);
    }

    @Override
    public void onClick() {
        if (enabled && action != null) {
            action.run();
        }
    }
}
