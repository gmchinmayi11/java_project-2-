package com.seventhwitness.puzzles;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PuzzleRegistryTest {

    @Test
    void allFifteenPuzzlesExistAndCanBeSolved() {
        assertEquals(15, PuzzleRegistry.all().size());

        PuzzleManager pm = new PuzzleManager();

        // Level 1
        assertTrue(pm.submitTextOrChoice("L1_MISSING_FILE", "a-111").isSolved());
        assertTrue(pm.submitSequence("L1_TIMELINE", List.of(1, 3, 0, 2)).isSolved());
        assertTrue(pm.submitTextOrChoice("L1_HIDDEN_MESSAGE", "Fourth Drawer").isSolved());
        assertTrue(pm.isLevelComplete(1));

        // Level 2
        assertTrue(pm.submitChoiceIndex("L2_VISITOR_REGISTER", 2).isSolved());
        assertTrue(pm.submitChoiceIndex("L2_CCTV_RECONSTRUCTION", 2).isSolved());
        assertTrue(pm.submitChoiceIndex("L2_BLUE_UMBRELLA", 1).isSolved());
        assertTrue(pm.isLevelComplete(2));

        // Level 3
        assertTrue(pm.submitChoiceIndex("L3_CONTRADICTIONS", 2).isSolved());
        assertTrue(pm.submitTextOrChoice("L3_CALENDAR", "trust the letter").isSolved());
        assertTrue(pm.submitTextOrChoice("L3_PERSONAL_LETTER", "old staircase").isSolved());
        assertTrue(pm.isLevelComplete(3));

        // Level 4
        assertTrue(pm.submitTextOrChoice("L4_SAFE_COMBINATION", "713").isSolved());
        assertTrue(pm.submitChoiceIndex("L4_ARCHIVE_INDEX", 1).isSolved());
        assertTrue(pm.submitSequence("L4_AUDIO_RECONSTRUCTION", List.of(1, 2, 0)).isSolved());
        assertTrue(pm.isLevelComplete(4));

        // Level 5
        assertTrue(pm.submitSequence("L5_RECONSTRUCT_NIGHT", List.of(2, 6, 4, 0, 5, 1, 3)).isSolved());
        assertTrue(pm.submitTextOrChoice("L5_SEVENTH_WITNESS", "Alex Rowan").isSolved());
        assertTrue(pm.submitTextOrChoice("L5_FINAL_PROMISE", "I remember").isSolved());
        assertTrue(pm.isLevelComplete(5));
    }

    @Test
    void wrongAnswersReturnFailureWithoutMarkingSolved() {
        PuzzleManager pm = new PuzzleManager();
        assertFalse(pm.submitTextOrChoice("L1_MISSING_FILE", "A-109").isSolved());
        assertFalse(pm.isSolved("L1_MISSING_FILE"));

        assertFalse(pm.submitTextOrChoice("L4_SAFE_COMBINATION", "613").isSolved());
        assertFalse(pm.isSolved("L4_SAFE_COMBINATION"));
    }
}
