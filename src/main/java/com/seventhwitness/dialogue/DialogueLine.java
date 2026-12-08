package com.seventhwitness.dialogue;

import java.util.List;

public class DialogueLine {
    private final String speaker;
    private final String text;
    private final List<DialogueChoice> choices;
    private final String grantEvidenceId;
    private final String grantJournalNote;

    public DialogueLine(String speaker, String text) {
        this(speaker, text, List.of(), null, null);
    }

    public DialogueLine(String speaker, String text, List<DialogueChoice> choices,
                        String grantEvidenceId, String grantJournalNote) {
        this.speaker = speaker;
        this.text = text;
        this.choices = choices != null ? choices : List.of();
        this.grantEvidenceId = grantEvidenceId;
        this.grantJournalNote = grantJournalNote;
    }

    public String getSpeaker() {
        return speaker;
    }

    public String getText() {
        return text;
    }

    public List<DialogueChoice> getChoices() {
        return choices;
    }

    public String getGrantEvidenceId() {
        return grantEvidenceId;
    }

    public String getGrantJournalNote() {
        return grantJournalNote;
    }
}
