package com.seventhwitness.levels;

import java.util.HashMap;
import java.util.Map;

/**
 * Provides lookup for all five connected 3D levels.
 */
public class LevelManager {
    private final Map<Integer, BaseLevel> levels = new HashMap<>();

    public LevelManager() {
        levels.put(1, new Level1Archive());
        levels.put(2, new Level2Ashwood());
        levels.put(3, new Level3Apartment());
        levels.put(4, new Level4Courthouse());
        levels.put(5, new Level5Interrogation());
    }

    public BaseLevel getLevel(int levelNumber) {
        return levels.getOrDefault(levelNumber, levels.get(1));
    }
}
