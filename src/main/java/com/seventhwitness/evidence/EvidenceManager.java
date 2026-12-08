package com.seventhwitness.evidence;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Manages collected evidence without duplicates and tracks filtering by category/level.
 */
public class EvidenceManager {
    private final Set<String> collectedIds = new LinkedHashSet<>();

    public boolean collect(String evidenceId) {
        if (evidenceId == null || EvidenceRegistry.get(evidenceId) == null) {
            return false;
        }
        return collectedIds.add(evidenceId);
    }

    public boolean hasCollected(String evidenceId) {
        return collectedIds.contains(evidenceId);
    }

    public void loadCollectedIds(Set<String> ids) {
        collectedIds.clear();
        if (ids != null) {
            for (String id : ids) {
                if (EvidenceRegistry.get(id) != null) {
                    collectedIds.add(id);
                }
            }
        }
    }

    public Set<String> getCollectedIds() {
        return Collections.unmodifiableSet(collectedIds);
    }

    public List<EvidenceItem> getCollectedItems() {
        List<EvidenceItem> items = new ArrayList<>();
        for (String id : collectedIds) {
            EvidenceItem item = EvidenceRegistry.get(id);
            if (item != null) {
                items.add(item);
            }
        }
        return items;
    }

    public List<EvidenceItem> getCollectedByCategory(EvidenceCategory category) {
        List<EvidenceItem> items = new ArrayList<>();
        for (EvidenceItem item : getCollectedItems()) {
            if (item.getCategory() == category) {
                items.add(item);
            }
        }
        return items;
    }

    public int getCollectedCount() {
        return collectedIds.size();
    }

    public int getTotalCount() {
        return EvidenceRegistry.all().size();
    }
}
