package com.seventhwitness.evidence;

/**
 * Immutable evidence item definition collected during the investigation.
 */
public class EvidenceItem {
    private final String id;
    private final String name;
    private final String description;
    private final EvidenceCategory category;
    private final int levelFound;
    private final String documentText;
    private final String storyConnection;
    private final String visualTag;

    public EvidenceItem(
            String id,
            String name,
            String description,
            EvidenceCategory category,
            int levelFound,
            String documentText,
            String storyConnection,
            String visualTag) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.levelFound = levelFound;
        this.documentText = documentText;
        this.storyConnection = storyConnection;
        this.visualTag = visualTag;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public EvidenceCategory getCategory() {
        return category;
    }

    public int getLevelFound() {
        return levelFound;
    }

    public String getDocumentText() {
        return documentText;
    }

    public String getStoryConnection() {
        return storyConnection;
    }

    public String getVisualTag() {
        return visualTag;
    }
}
