package com.seventhwitness.ui;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;

/**
 * Editable single-line text field rendered in jME guiNode for puzzle codes and phrases.
 */
public class UITextField implements UIWidget {
    private final Node node = new Node("UITextField");
    private final Geometry bg;
    private final Geometry border;
    private final BitmapText displayText;
    private final String placeholder;
    private final float x, y, w, h;
    private final StringBuilder buffer = new StringBuilder();
    private boolean focused = true;

    public UITextField(AssetManager am, BitmapFont font, String placeholder, float x, float y, float w, float h, float z) {
        this.placeholder = placeholder;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;

        border = UITheme.createQuad(am, "TfBorder", x - 2f, y - 2f, w + 4f, h + 4f, z, UITheme.TEXT_GOLD);
        bg = UITheme.createQuad(am, "TfBg", x, y, w, h, z + 0.05f, new ColorRGBA(0.05f, 0.055f, 0.065f, 1f));
        displayText = UITheme.createText(font, "", 19f, UITheme.TEXT_LIGHT, x + 14f, y + h * 0.68f, z + 0.1f);

        node.attachChild(border);
        node.attachChild(bg);
        node.attachChild(displayText);
        refreshText();
    }

    public Node getNode() {
        return node;
    }

    public void setFocused(boolean focused) {
        this.focused = focused;
        border.getMaterial().setColor("Color", focused ? UITheme.TEXT_GOLD : UITheme.PANEL_BORDER);
        refreshText();
    }

    public boolean isFocused() {
        return focused;
    }

    public String getText() {
        return buffer.toString();
    }

    public void clear() {
        buffer.setLength(0);
        refreshText();
    }

    public void appendChar(char ch) {
        if (buffer.length() >= 36) {
            return;
        }
        if (Character.isLetterOrDigit(ch) || ch == ' ' || ch == '-' || ch == ':' || ch == '\'') {
            buffer.append(ch);
            refreshText();
        }
    }

    public void backspace() {
        if (buffer.length() > 0) {
            buffer.deleteCharAt(buffer.length() - 1);
            refreshText();
        }
    }

    private void refreshText() {
        if (buffer.length() == 0) {
            displayText.setColor(UITheme.TEXT_MUTED);
            displayText.setText(focused ? placeholder + " _" : placeholder);
        } else {
            displayText.setColor(UITheme.TEXT_LIGHT);
            displayText.setText(focused ? buffer + "_" : buffer.toString());
        }
    }

    @Override
    public boolean contains(float mx, float my) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public void setHovered(boolean hovered) {
        if (!focused) {
            border.getMaterial().setColor("Color", hovered ? UITheme.TEXT_LIGHT : UITheme.PANEL_BORDER);
        }
    }

    @Override
    public void onClick() {
        setFocused(true);
    }
}
