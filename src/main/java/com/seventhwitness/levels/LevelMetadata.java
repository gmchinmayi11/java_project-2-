package com.seventhwitness.levels;

import com.jme3.math.Vector3f;

public class LevelMetadata {
    private final int levelNumber;
    private final String title;
    private final String locationName;
    private final Vector3f spawnPosition;
    private final float spawnYaw;
    private final String openingObjective;

    public LevelMetadata(
            int levelNumber,
            String title,
            String locationName,
            Vector3f spawnPosition,
            float spawnYaw,
            String openingObjective) {
        this.levelNumber = levelNumber;
        this.title = title;
        this.locationName = locationName;
        this.spawnPosition = spawnPosition;
        this.spawnYaw = spawnYaw;
        this.openingObjective = openingObjective;
    }

    public int getLevelNumber() {
        return levelNumber;
    }

    public String getTitle() {
        return title;
    }

    public String getLocationName() {
        return locationName;
    }

    public Vector3f getSpawnPosition() {
        return spawnPosition;
    }

    public float getSpawnYaw() {
        return spawnYaw;
    }

    public String getOpeningObjective() {
        return openingObjective;
    }
}
