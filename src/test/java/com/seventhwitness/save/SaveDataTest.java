package com.seventhwitness.save;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SaveDataTest {

    @Test
    void savesAndLoadsGameStateAndSettings(@TempDir Path tempDir) {
        SaveManager sm = new SaveManager(tempDir);
        assertFalse(sm.hasSaveFile());

        SaveData data = new SaveData();
        data.setCurrentLevel(3);
        data.setHighestUnlockedLevel(3);
        data.getCollectedEvidenceIds().add("EV_CASE_FILE_A111");
        data.getSolvedPuzzleIds().add("L1_MISSING_FILE");
        data.getSettings().setMouseSensitivity(1.75f);

        sm.saveGame(data);
        assertTrue(sm.hasSaveFile());

        SaveData loaded = sm.loadGame();
        assertEquals(3, loaded.getCurrentLevel());
        assertTrue(loaded.getCollectedEvidenceIds().contains("EV_CASE_FILE_A111"));
        assertTrue(loaded.getSolvedPuzzleIds().contains("L1_MISSING_FILE"));
        assertEquals(1.75f, loaded.getSettings().getMouseSensitivity(), 0.001f);
    }
}
