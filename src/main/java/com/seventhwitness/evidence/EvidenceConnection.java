package com.seventhwitness.evidence;

public class EvidenceConnection {
    private final String id;
    private final String title;
    private final String summary;
    private final String requiredPuzzleOrEvidenceId;

    public EvidenceConnection(String id, String title, String summary, String requiredPuzzleOrEvidenceId) {
        this.id = id;
        this.title = title;
        this.summary = summary;
        this.requiredPuzzleOrEvidenceId = requiredPuzzleOrEvidenceId;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getSummary() {
        return summary;
    }

    public String getRequiredPuzzleOrEvidenceId() {
        return requiredPuzzleOrEvidenceId;
    }
}
