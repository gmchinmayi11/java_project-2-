package com.seventhwitness.puzzles;

import com.seventhwitness.utilities.MathUtils;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Validates player answers for text, multiple-choice, and sequence puzzles,
 * and tracks completion state across levels.
 */
public class PuzzleManager {
    private final Set<String> solvedPuzzleIds = new LinkedHashSet<>();

    public boolean isSolved(String puzzleId) {
        return solvedPuzzleIds.contains(puzzleId);
    }

    public void loadSolvedIds(Set<String> ids) {
        solvedPuzzleIds.clear();
        if (ids != null) {
            for (String id : ids) {
                if (PuzzleRegistry.get(id) != null) {
                    solvedPuzzleIds.add(id);
                }
            }
        }
    }

    public Set<String> getSolvedIds() {
        return Collections.unmodifiableSet(solvedPuzzleIds);
    }

    public PuzzleResult submitTextOrChoice(String puzzleId, String rawAnswer) {
        PuzzleDefinition def = PuzzleRegistry.get(puzzleId);
        if (def == null) {
            return new PuzzleResult(false, "Unknown puzzle.", null);
        }
        String normalized = MathUtils.normalizeAnswer(rawAnswer);
        if (normalized.isEmpty()) {
            return new PuzzleResult(false, "Enter or select an answer first.", def);
        }
        for (String accepted : def.getAcceptedAnswers()) {
            if (MathUtils.normalizeAnswer(accepted).equals(normalized)) {
                solvedPuzzleIds.add(puzzleId);
                return new PuzzleResult(true, def.getCompletionMessage(), def);
            }
        }
        return new PuzzleResult(false, "That does not match the evidence. Review your notes or request a hint.", def);
    }

    public PuzzleResult submitChoiceIndex(String puzzleId, int selectedIndex) {
        PuzzleDefinition def = PuzzleRegistry.get(puzzleId);
        if (def == null) {
            return new PuzzleResult(false, "Unknown puzzle.", null);
        }
        String idxStr = String.valueOf(selectedIndex);
        if (def.getAcceptedAnswers().contains(idxStr)) {
            solvedPuzzleIds.add(puzzleId);
            return new PuzzleResult(true, def.getCompletionMessage(), def);
        }
        return new PuzzleResult(false, "Incorrect selection. Cross-check the evidence in the room.", def);
    }

    public PuzzleResult submitSequence(String puzzleId, List<Integer> chosenOrder) {
        PuzzleDefinition def = PuzzleRegistry.get(puzzleId);
        if (def == null) {
            return new PuzzleResult(false, "Unknown puzzle.", null);
        }
        if (chosenOrder == null || chosenOrder.size() != def.getExpectedOrder().size()) {
            return new PuzzleResult(false, "Select all items in sequence before submitting.", def);
        }
        if (chosenOrder.equals(def.getExpectedOrder())) {
            solvedPuzzleIds.add(puzzleId);
            return new PuzzleResult(true, def.getCompletionMessage(), def);
        }
        return new PuzzleResult(false, "The chronological order does not align. Reset and review the times.", def);
    }

    public int countSolvedForLevel(int level) {
        int count = 0;
        for (PuzzleDefinition def : PuzzleRegistry.all()) {
            if (def.getLevelNumber() == level && solvedPuzzleIds.contains(def.getId())) {
                count++;
            }
        }
        return count;
    }

    public boolean isLevelComplete(int level) {
        for (PuzzleDefinition def : PuzzleRegistry.all()) {
            if (def.getLevelNumber() == level && !solvedPuzzleIds.contains(def.getId())) {
                return false;
            }
        }
        return true;
    }
}
