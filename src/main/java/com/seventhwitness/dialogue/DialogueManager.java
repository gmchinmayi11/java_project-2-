package com.seventhwitness.dialogue;

import com.seventhwitness.evidence.EvidenceManager;
import com.seventhwitness.evidence.InvestigationJournal;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Steps through DialogueSequences, records completed conversations, and applies
 * dialogue rewards (evidence items or journal notes).
 */
public class DialogueManager {
    private DialogueSequence activeSequence;
    private int currentIndex;
    private final Set<String> completedIds = new LinkedHashSet<>();

    public void start(String sequenceId, EvidenceManager evidenceManager, InvestigationJournal journal) {
        DialogueSequence seq = DialogueRegistry.get(sequenceId);
        if (seq == null || seq.getLines().isEmpty()) {
            return;
        }
        this.activeSequence = seq;
        this.currentIndex = 0;
        applyLineSideEffects(getCurrentLine(), evidenceManager, journal);
    }

    public boolean isActive() {
        return activeSequence != null;
    }

    public DialogueLine getCurrentLine() {
        if (activeSequence == null || currentIndex < 0 || currentIndex >= activeSequence.getLines().size()) {
            return null;
        }
        return activeSequence.getLines().get(currentIndex);
    }

    public boolean advance(EvidenceManager evidenceManager, InvestigationJournal journal) {
        if (activeSequence == null) {
            return false;
        }
        DialogueLine cur = getCurrentLine();
        if (cur != null && !cur.getChoices().isEmpty()) {
            return true; // Wait for explicit choice selection
        }
        if (currentIndex + 1 < activeSequence.getLines().size()) {
            currentIndex++;
            applyLineSideEffects(getCurrentLine(), evidenceManager, journal);
            return true;
        } else {
            finish();
            return false;
        }
    }

    public boolean selectChoice(int choiceIndex, EvidenceManager evidenceManager, InvestigationJournal journal) {
        DialogueLine cur = getCurrentLine();
        if (cur == null || choiceIndex < 0 || choiceIndex >= cur.getChoices().size()) {
            return false;
        }
        int target = cur.getChoices().get(choiceIndex).getNextLineIndex();
        if (target >= 0 && target < activeSequence.getLines().size()) {
            currentIndex = target;
            applyLineSideEffects(getCurrentLine(), evidenceManager, journal);
            return true;
        }
        finish();
        return false;
    }

    public void finish() {
        if (activeSequence != null) {
            completedIds.add(activeSequence.getId());
        }
        activeSequence = null;
        currentIndex = 0;
    }

    public boolean hasCompleted(String sequenceId) {
        return completedIds.contains(sequenceId);
    }

    public Set<String> getCompletedIds() {
        return Collections.unmodifiableSet(completedIds);
    }

    public void loadCompletedIds(Set<String> ids) {
        completedIds.clear();
        if (ids != null) {
            completedIds.addAll(ids);
        }
    }

    private void applyLineSideEffects(DialogueLine line, EvidenceManager evidenceManager, InvestigationJournal journal) {
        if (line == null) {
            return;
        }
        if (line.getGrantEvidenceId() != null && evidenceManager != null) {
            evidenceManager.collect(line.getGrantEvidenceId());
        }
        if (line.getGrantJournalNote() != null && journal != null) {
            journal.addNote(line.getGrantJournalNote());
        }
    }
}
