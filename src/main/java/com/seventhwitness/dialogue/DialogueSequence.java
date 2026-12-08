package com.seventhwitness.dialogue;

import java.util.List;

public class DialogueSequence {
    private final String id;
    private final List<DialogueLine> lines;

    public DialogueSequence(String id, List<DialogueLine> lines) {
        this.id = id;
        this.lines = lines;
    }

    public String getId() {
        return id;
    }

    public List<DialogueLine> getLines() {
        return lines;
    }
}
