package com.seventhwitness.evidence;

public enum EvidenceCategory {
    DOCUMENT("Document"),
    PHOTOGRAPH("Photograph"),
    LOGBOOK("Logbook"),
    AUDIO("Audio Record"),
    PERSONAL_ITEM("Personal Item"),
    RESTRICTED_FILE("Restricted File");

    private final String displayName;

    EvidenceCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
