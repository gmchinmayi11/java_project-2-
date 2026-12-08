package com.seventhwitness.ui;

/**
 * Base interactive UI widget bounds contract for mouse hit-testing.
 */
public interface UIWidget {
    boolean contains(float mx, float my);

    void setHovered(boolean hovered);

    void onClick();
}
