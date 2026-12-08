package com.seventhwitness.puzzles;

import java.util.List;

/**
 * Immutable definition for one of the 15 canonical investigative puzzles.
 */
public class PuzzleDefinition {
    private final String id;
    private final int levelNumber;
    private final String title;
    private final String prompt;
    private final String hint;
    private final PuzzleType type;
    private final List<String> options;
    private final List<Integer> expectedOrder;
    private final List<String> acceptedAnswers;
    private final String rewardEvidenceId;
    private final String rewardJournalNote;
    private final String unlockAreaId;
    private final String completionMessage;

    public PuzzleDefinition(
            String id,
            int levelNumber,
            String title,
            String prompt,
            String hint,
            PuzzleType type,
            List<String> options,
            List<Integer> expectedOrder,
            List<String> acceptedAnswers,
            String rewardEvidenceId,
            String rewardJournalNote,
            String unlockAreaId,
            String completionMessage) {
        this.id = id;
        this.levelNumber = levelNumber;
        this.title = title;
        this.prompt = prompt;
        this.hint = hint;
        this.type = type;
        this.options = options;
        this.expectedOrder = expectedOrder;
        this.acceptedAnswers = acceptedAnswers;
        this.rewardEvidenceId = rewardEvidenceId;
        this.rewardJournalNote = rewardJournalNote;
        this.unlockAreaId = unlockAreaId;
        this.completionMessage = completionMessage;
    }

    public String getId() {
        return id;
    }

    public int getLevelNumber() {
        return levelNumber;
    }

    public String getTitle() {
        return title;
    }

    public String getPrompt() {
        return prompt;
    }

    public String getHint() {
        return hint;
    }

    public PuzzleType getType() {
        return type;
    }

    public List<String> getOptions() {
        return options;
    }

    public List<Integer> getExpectedOrder() {
        return expectedOrder;
    }

    public List<String> getAcceptedAnswers() {
        return acceptedAnswers;
    }

    public String getRewardEvidenceId() {
        return rewardEvidenceId;
    }

    public String getRewardJournalNote() {
        return rewardJournalNote;
    }

    public String getUnlockAreaId() {
        return unlockAreaId;
    }

    public String getCompletionMessage() {
        return completionMessage;
    }
}
