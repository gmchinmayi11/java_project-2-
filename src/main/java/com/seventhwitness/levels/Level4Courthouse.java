package com.seventhwitness.levels;

import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import com.jme3.texture.Texture2D;
import com.seventhwitness.characters.CharacterId;
import com.seventhwitness.characters.NpcCharacter;
import com.seventhwitness.core.GameSettings;
import com.seventhwitness.core.SceneTheme;
import com.seventhwitness.interaction.CharacterInteractable;
import com.seventhwitness.interaction.Door;
import com.seventhwitness.interaction.InteractionManager;
import com.seventhwitness.interaction.PuzzleProp;
import com.seventhwitness.interaction.SafeProp;
import com.seventhwitness.player.CollisionWorld;
import com.seventhwitness.utilities.ProceduralModelFactory;
import com.seventhwitness.utilities.ProceduralTextureFactory;
import com.seventhwitness.world.LightingRig;
import com.seventhwitness.world.RoomBuilder;

/**
 * LEVEL 4: THE SEVENTH FILE — Courthouse Records Basement.
 * Features restricted archive, filing cabinets, locked safe (713),
 * recording equipment, confidential storage, and Dev's investigation room.
 */
public class Level4Courthouse implements BaseLevel {
    private static final LevelMetadata META = new LevelMetadata(
            4,
            "Level 4: The Seventh File",
            "Courthouse Records Basement",
            new Vector3f(0f, 0f, 5.4f),
            0f,
            "Speak with Inspector Dev Malhotra, unlock the 713 vault safe, connect the archive index, and reconstruct the basement tape."
    );

    @Override
    public LevelMetadata getMetadata() {
        return META;
    }

    @Override
    public void build(
            AssetManager am,
            Node levelRoot,
            CollisionWorld collisionWorld,
            LightingRig lightingRig,
            InteractionManager im,
            GameSettings settings) {

        lightingRig.applyAtmosphere(
                new ColorRGBA(0.14f, 0.15f, 0.17f, 1f),
                SceneTheme.COLD_CORRIDOR.mult(0.75f),
                new Vector3f(-0.3f, -0.85f, -0.3f),
                settings);
        lightingRig.addPointLight(new Vector3f(-2.5f, 2.4f, 2.0f), SceneTheme.COLD_CORRIDOR.mult(1.1f), 9.0f);
        lightingRig.addPointLight(new Vector3f(3.0f, 2.4f, 1.0f), SceneTheme.WARM_LAMP.mult(1.1f), 8.0f);
        lightingRig.addPointLight(new Vector3f(0f, 2.3f, -4.5f), SceneTheme.WARM_LAMP.mult(1.35f), 8.5f);

        RoomBuilder rb = new RoomBuilder(am, levelRoot, collisionWorld);
        Texture2D concFloor = ProceduralTextureFactory.getConcreteTexture("ch_floor", 54, 56, 60, true);
        Texture2D concWall = ProceduralTextureFactory.getConcreteTexture("ch_wall", 84, 88, 94, false);

        // Restricted Basement Hall (x: -6.5..6.5, z: -1.5..6.5) + Dev's Investigation Room (x: -4.5..4.5, z: -7.5..-1.5)
        rb.addFloor("L4_MainFloor", 0f, 2.5f, 13f, 8f, concFloor, ColorRGBA.White);
        rb.addCeiling("L4_MainCeiling", 0f, 3.3f, 2.5f, 13f, 8f, new ColorRGBA(0.16f, 0.17f, 0.19f, 1f));
        rb.addWall("L4_SouthWall", 0f, 6.5f, 13f, 3.3f, 0.24f, concWall, ColorRGBA.White, true);
        rb.addWall("L4_WestWall", -6.5f, 2.5f, 0.24f, 3.3f, 8f, concWall, ColorRGBA.White, true);
        rb.addWall("L4_EastWall", 6.5f, 2.5f, 0.24f, 3.3f, 8f, concWall, ColorRGBA.White, true);
        rb.addWallWithDoorwayX("L4_DevPartition", 0f, -1.5f, 13f, 3.3f, 0.24f, 1.4f, concWall, ColorRGBA.White);

        rb.addFloor("L4_DevFloor", 0f, -4.5f, 9f, 6f, concFloor, ColorRGBA.White);
        rb.addCeiling("L4_DevCeiling", 0f, 3.3f, -4.5f, 9f, 6f, new ColorRGBA(0.15f, 0.16f, 0.18f, 1f));
        rb.addWall("L4_DevNorth", 0f, -7.5f, 9f, 3.3f, 0.24f, concWall, ColorRGBA.White, true);
        rb.addWall("L4_DevWest", -4.5f, -4.5f, 0.24f, 3.3f, 6f, concWall, ColorRGBA.White, true);
        rb.addWall("L4_DevEast", 4.5f, -4.5f, 0.24f, 3.3f, 6f, concWall, ColorRGBA.White, true);

        rb.addCeilingFixture("L4_Fix1", new Vector3f(-2.5f, 3.25f, 2.0f), SceneTheme.COLD_CORRIDOR);
        rb.addCeilingFixture("L4_Fix2", new Vector3f(2.5f, 3.25f, 2.0f), SceneTheme.COLD_CORRIDOR);
        rb.addCeilingFixture("L4_Fix3", new Vector3f(0f, 3.25f, -4.5f), SceneTheme.WARM_LAMP);

        // Inspector Dev Malhotra in main basement
        NpcCharacter dev = new NpcCharacter(am, CharacterId.DEV_MALHOTRA, new Vector3f(-2.2f, 0f, 1.6f), 0.35f);
        levelRoot.attachChild(dev.getNode());
        im.register(new CharacterInteractable(dev, gm ->
                gm.getPuzzleManager().isSolved("L4_AUDIO_RECONSTRUCTION") ? "DLG_DEV_AFTER_TAPE" : "DLG_DEV_INTRO"));

        // Confidential Filing Cabinets
        for (int i = 0; i < 2; i++) {
            Node cab = ProceduralModelFactory.createFilingCabinet(am, "VaultCab_" + i, 4);
            cab.setLocalTranslation(-5.4f, 0f, 1.0f + i * 1.4f);
            cab.rotate(0f, FastMath.HALF_PI, 0f);
            levelRoot.attachChild(cab);
            rb.registerFurnitureCollider("COL_VaultCab_" + i, -5.4f, 1.0f + i * 1.4f, 0.35f, 0.35f);
        }

        // Puzzle 10: Locked Vault Safe (Combination 713)
        Node safeNode = ProceduralModelFactory.createSafe(am, "BasementVaultSafe");
        safeNode.setLocalTranslation(4.4f, 0f, 2.0f);
        safeNode.rotate(0f, -FastMath.HALF_PI, 0f);
        levelRoot.attachChild(safeNode);
        rb.registerFurnitureCollider("COL_Safe", 4.4f, 2.0f, 0.45f, 0.45f);
        im.register(new SafeProp("L4_SAFE_PROP", safeNode, "L4_SAFE_COMBINATION"));

        // Puzzle 11: Confidential Document Storage Index Desk
        Node indexDesk = ProceduralModelFactory.createDesk(am, "ArchiveIndexDesk", 1.8f, 0.85f, 0.78f);
        indexDesk.setLocalTranslation(2.4f, 0f, 4.0f);
        levelRoot.attachChild(indexDesk);
        rb.registerFurnitureCollider("COL_IndexDesk", 2.4f, 4.0f, 0.9f, 0.45f);

        Node indexFolder = ProceduralModelFactory.createFolderProp(am, "ArchiveIndexFolder", SceneTheme.BURGUNDY_ACCENT);
        indexFolder.setLocalTranslation(2.4f, 0.80f, 4.0f);
        levelRoot.attachChild(indexFolder);
        im.register(new PuzzleProp(
                "L4_INDEX_PROP",
                "Inspect Confidential Archive Index",
                indexFolder,
                "L4_ARCHIVE_INDEX",
                "L4_SAFE_COMBINATION",
                "Unlock the 3-digit vault safe first to recover the protected dossier.",
                "EV_SAFE_CASE_FILE",
                "Archive index connection verified."
        ));

        // Dev's Investigation Room Door (unlocked when Safe 713 opens)
        Door devDoor = new Door(
                am, collisionWorld,
                "L4_DEV_DOOR",
                "Dev's Investigation Room",
                new Vector3f(-0.7f, 0f, -1.5f),
                0f, 1.4f, 2.26f,
                "L4_DEV_INNER_ROOM",
                "Open the vault safe first to obtain Dev's investigation dossier.",
                -1
        );
        levelRoot.attachChild(devDoor.getSpatial());
        im.register(devDoor);

        // Dev's Desk & Reel-to-Reel Recording Equipment (Puzzle 12)
        Node devDesk = ProceduralModelFactory.createDesk(am, "DevDesk", 2.2f, 0.95f, 0.78f);
        devDesk.setLocalTranslation(0f, 0f, -4.8f);
        levelRoot.attachChild(devDesk);
        rb.registerFurnitureCollider("COL_DevDesk", 0f, -4.8f, 1.1f, 0.5f);

        Node devLamp = ProceduralModelFactory.createDeskLamp(am, "DevLamp");
        devLamp.setLocalTranslation(-0.7f, 0.78f, -5.0f);
        levelRoot.attachChild(devLamp);

        Node tapeRecorder = ProceduralModelFactory.createTapeRecorder(am, "BasementTapeRecorder");
        tapeRecorder.setLocalTranslation(0.25f, 0.86f, -4.7f);
        levelRoot.attachChild(tapeRecorder);
        im.register(new PuzzleProp(
                "L4_TAPE_PROP",
                "Operate Reel-to-Reel Recording Equipment",
                tapeRecorder,
                "L4_AUDIO_RECONSTRUCTION",
                "L4_ARCHIVE_INDEX",
                "Connect the Restricted Archive Index documents before reconstructing the tape.",
                "EV_COURTHOUSE_TAPE",
                "Tape playback: 'Alex, if you are listening to this, it means you finally came back.'"
        ));

        // Exit Door to Original Interrogation Room (Level 5)
        Door exitToLevel5 = new Door(
                am, collisionWorld,
                "L4_EXIT_TO_L5",
                "Original Interrogation Room (Level 5)",
                new Vector3f(2.6f, 0f, 6.36f),
                0f, 1.4f, 2.26f,
                "LEVEL_5_UNLOCKED",
                "Unlock the safe, verify the index, and reconstruct the basement recording first.",
                5
        );
        levelRoot.attachChild(exitToLevel5.getSpatial());
        im.register(exitToLevel5);
    }
}
