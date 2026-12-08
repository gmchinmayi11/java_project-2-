package com.seventhwitness.puzzles;

public class PuzzleResult {
    private final boolean solved;
    private final String message;
    private final PuzzleDefinition definition;

    public PuzzleResult(boolean solved, String message, PuzzleDefinition definition) {
        this.solved = solved;
        this.message = message;
        this.definition = definition;
    }

    public boolean isSolved() {
        return solved;
    }

    public String getMessage() {
        return message;
    }

    public PuzzleDefinition getDefinition() {
        return definition;
    }
}
