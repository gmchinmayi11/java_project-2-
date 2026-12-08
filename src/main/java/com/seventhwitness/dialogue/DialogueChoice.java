package com.seventhwitness.dialogue;

public class DialogueChoice {
    private final String label;
    private final int nextLineIndex;

    public DialogueChoice(String label, int nextLineIndex) {
        this.label = label;
        this.nextLineIndex = nextLineIndex;
    }

    public String getLabel() {
        return label;
    }

    public int getNextLineIndex() {
        return nextLineIndex;
    }
}
