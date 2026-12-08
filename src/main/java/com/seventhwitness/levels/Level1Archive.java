package com.seventhwitness.levels;

import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;
import com.jme3.texture.Texture2D;
import com.seventhwitness.characters.CharacterId;
import com.seventhwitness.characters.NpcCharacter;
import com.seventhwitness.core.GameSettings;
import com.seventhwitness.core.SceneTheme;
import com.seventhwitness.interaction.CharacterInteractable;
import com.seventhwitness.interaction.Door;
import com.seventhwitness.interaction.Drawer;
import com.seventhwitness.interaction.EvidenceProp;
import com.seventhwitness.interaction.InteractionManager;
import com.seventhwitness.interaction.PuzzleProp;
import com.seventhwitness.player.CollisionWorld;
import com.seventhwitness.utilities.ProceduralModelFactory;
import com.seventhwitness.utilities.ProceduralTextureFactory;
import com.seventhwitness.world.LightingRig;
import com.seventhwitness.world.RoomBuilder;

/**
 * LEVEL 1: THE SEALED CASE — Municipal Records Archive.
 * Features reception, Evelyn's desk, filing cabinets, archive shelves,
 * interactive drawers, and the restricted document room.
 */
public class Level1Archive implements BaseLevel {
    private static final LevelMetadata META = new LevelMetadata(
            1,
            "Level 1: The Sealed Case",
            "Municipal Records Archive",
            new Vector3f(0f, 0f, 5.4f),
            0f,
            "Speak with Evelyn D'Souza, locate Case File A-111, verify the timeline, and decode the Fourth Drawer."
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
                SceneTheme.ARCHIVE_DUST_AMBIENT,
                new ColorRGBA(0.62f, 0.58f, 0.52f, 1f),
                new Vector3f(-0.4f, -0.8f, -0.35f),
                settings);
        lightingRig.addPointLight(new Vector3f(-2.6f, 2.3f, 2.2f), SceneTheme.WARM_LAMP.mult(1.35f), 8.5f);
        lightingRig.addPointLight(new Vector3f(3.2f, 2.5f, 1.5f), SceneTheme.COLD_CORRIDOR.mult(1.1f), 9.5f);
        lightingRig.addPointLight(new Vector3f(0f, 2.4f, -4.6f), SceneTheme.WARM_LAMP.mult(1.2f), 8.0f);

        RoomBuilder rb = new RoomBuilder(am, levelRoot, collisionWorld);
        Texture2D floorTex = ProceduralTextureFactory.getConcreteTexture("arch_floor", 68, 66, 62, true);
        Texture2D wallTex = ProceduralTextureFactory.getPlasterTexture("arch_wall", 118, 112, 102);

        // Main Archive Hall (x: -7..7, z: -2..7) + Restricted Room (x: -4..4, z: -7.5..-2)
        rb.addFloor("L1_MainFloor", 0f, 2.5f, 14f, 9f, floorTex, ColorRGBA.White);
        rb.addCeiling("L1_MainCeiling", 0f, 3.4f, 2.5f, 14f, 9f, new ColorRGBA(0.24f, 0.24f, 0.25f, 1f));
        rb.addWall("L1_SouthWall", 0f, 7.0f, 14f, 3.4f, 0.24f, wallTex, ColorRGBA.White, true);
        rb.addWall("L1_WestWall", -7.0f, 2.5f, 0.24f, 3.4f, 9f, wallTex, ColorRGBA.White, true);
        rb.addWall("L1_EastWall", 7.0f, 2.5f, 0.24f, 3.4f, 9f, wallTex, ColorRGBA.White, true);
        rb.addWallWithDoorwayX("L1_PartitionNorth", 0f, -2.0f, 14f, 3.4f, 0.24f, 1.4f, wallTex, ColorRGBA.White);

        // Restricted Document Room
        rb.addFloor("L1_RestFloor", 0f, -4.75f, 8f, 5.5f, floorTex, new ColorRGBA(0.88f, 0.85f, 0.82f, 1f));
        rb.addCeiling("L1_RestCeiling", 0f, 3.4f, -4.75f, 8f, 5.5f, new ColorRGBA(0.20f, 0.19f, 0.20f, 1f));
        rb.addWall("L1_RestNorth", 0f, -7.5f, 8f, 3.4f, 0.24f, wallTex, ColorRGBA.White, true);
        rb.addWall("L1_RestWest", -4.0f, -4.75f, 0.24f, 3.4f, 5.5f, wallTex, ColorRGBA.White, true);
        rb.addWall("L1_RestEast", 4.0f, -4.75f, 0.24f, 3.4f, 5.5f, wallTex, ColorRGBA.White, true);

        rb.addCeilingFixture("L1_Light1", new Vector3f(-2.5f, 3.35f, 2.0f), SceneTheme.WARM_LAMP);
        rb.addCeilingFixture("L1_Light2", new Vector3f(3.0f, 3.35f, 1.5f), SceneTheme.COLD_CORRIDOR);
        rb.addCeilingFixture("L1_Light3", new Vector3f(0f, 3.35f, -4.6f), SceneTheme.WARM_LAMP);
        rb.addNightWindow("L1_Window", new Vector3f(-6.85f, 1.85f, 3.2f), 2.2f, 1.3f, true);

        // Evelyn's Reception Desk
        Node evelynDesk = ProceduralModelFactory.createDesk(am, "EvelynDesk", 2.1f, 0.95f, 0.78f);
        evelynDesk.setLocalTranslation(-2.8f, 0f, 2.2f);
        levelRoot.attachChild(evelynDesk);
        rb.registerFurnitureCollider("COL_EvelynDesk", -2.8f, 2.2f, 1.05f, 0.48f);

        Node deskLamp = ProceduralModelFactory.createDeskLamp(am, "EvelynLamp");
        deskLamp.setLocalTranslation(-3.5f, 0.78f, 2.0f);
        levelRoot.attachChild(deskLamp);

        // Intro Anonymous Envelope & Old Ashwood Photo on Evelyn's desk
        Node envProp = ProceduralModelFactory.createDocumentProp(am, "Prop_Envelope", "ENVELOPE");
        envProp.setLocalTranslation(-2.6f, 0.80f, 2.25f);
        levelRoot.attachChild(envProp);
        im.register(new EvidenceProp("L1_ENV", "EV_ANONYMOUS_ENVELOPE", envProp));

        Node photoProp = ProceduralModelFactory.createFolderProp(am, "Prop_AshwoodPhoto", new ColorRGBA(0.24f, 0.26f, 0.30f, 1f));
        photoProp.setLocalTranslation(-2.15f, 0.80f, 2.15f);
        levelRoot.attachChild(photoProp);
        im.register(new EvidenceProp("L1_PHOTO", "EV_ASHWOOD_OLD_PHOTO", photoProp));

        // Evelyn D'Souza NPC behind desk
        NpcCharacter evelyn = new NpcCharacter(am, CharacterId.EVELYN_DSOUZA, new Vector3f(-2.8f, 0f, 1.25f), 0f);
        levelRoot.attachChild(evelyn.getNode());
        im.register(new CharacterInteractable(evelyn, gm ->
                gm.getPuzzleManager().isSolved("L1_HIDDEN_MESSAGE") ? "DLG_EVELYN_COMPLETE" : "DLG_EVELYN_INTRO"));

        // Filing Cabinets Aisle (Puzzle 1: Missing File A-111)
        for (int i = 0; i < 3; i++) {
            float cz = 0.2f + i * 1.45f;
            Node cab = ProceduralModelFactory.createFilingCabinet(am, "ArchCabinet_" + i, 4);
            cab.setLocalTranslation(5.6f, 0f, cz);
            cab.rotate(0f, -FastMath.HALF_PI, 0f);
            levelRoot.attachChild(cab);
            rb.registerFurnitureCollider("COL_ArchCab_" + i, 5.6f, cz, 0.35f, 0.32f);
        }

        Node fileFolderA111 = ProceduralModelFactory.createFolderProp(am, "FileA111_Station", SceneTheme.BURGUNDY_ACCENT);
        fileFolderA111.setLocalTranslation(5.55f, 1.52f, 1.65f);
        levelRoot.attachChild(fileFolderA111);
        im.register(new PuzzleProp(
                "L1_CABINET_A",
                "Search Filing Cabinet Aisle A (Missing File)",
                fileFolderA111,
                "L1_MISSING_FILE",
                null,
                null,
                "EV_CASE_FILE_A111",
                "Case File A-111 already recovered."
        ));

        // Archive Shelves & Timeline Ledger (Puzzle 2: Timeline)
        Node shelf1 = ProceduralModelFactory.createBookshelf(am, "ArchiveShelf1", 2.4f, 2.2f, 4);
        shelf1.setLocalTranslation(2.4f, 0f, -0.8f);
        levelRoot.attachChild(shelf1);
        rb.registerFurnitureCollider("COL_ArchShelf1", 2.4f, -0.8f, 1.2f, 0.22f);

        Node ledgerDesk = ProceduralModelFactory.createDesk(am, "TimelineTable", 1.5f, 0.85f, 0.78f);
        ledgerDesk.setLocalTranslation(2.4f, 0f, 2.2f);
        levelRoot.attachChild(ledgerDesk);
        rb.registerFurnitureCollider("COL_TimelineTable", 2.4f, 2.2f, 0.75f, 0.45f);

        Node ledgerDoc = ProceduralModelFactory.createDocumentProp(am, "TimelineLedger", "TIMELINE");
        ledgerDoc.setLocalTranslation(2.4f, 0.80f, 2.2f);
        levelRoot.attachChild(ledgerDoc);
        im.register(new PuzzleProp(
                "L1_TIMELINE_STATION",
                "Examine Archive Timeline Ledger",
                ledgerDoc,
                "L1_TIMELINE",
                null,
                null,
                "EV_ARCHIVE_INDEX_CARD",
                "Timeline verified. Inspect Evelyn's index card in your inventory."
        ));

        // Restricted Room Door (Unlocked after Puzzle 1)
        Door restrictedDoor = new Door(
                am, collisionWorld,
                "L1_REST_DOOR",
                "Restricted Document Room",
                new Vector3f(-0.70f, 0f, -2.0f),
                0f, 1.4f, 2.28f,
                "L1_RESTRICTED_DOOR",
                "Restricted Room is sealed. Locate Case File A-111 in Cabinet Aisle A first.",
                -1
        );
        levelRoot.attachChild(restrictedDoor.getSpatial());
        im.register(restrictedDoor);

        // Restricted Document Room Furniture & Interactive Fourth Drawer (Puzzle 3)
        Node restCabinet = ProceduralModelFactory.createFilingCabinet(am, "RestrictedCabinet", 3);
        restCabinet.setLocalTranslation(0f, 0f, -6.4f);
        levelRoot.attachChild(restCabinet);
        rb.registerFurnitureCollider("COL_RestCab", 0f, -6.4f, 0.35f, 0.35f);

        Drawer fourthDrawer = new Drawer(
                am,
                "L1_FOURTH_DRAWER",
                "Fourth Restricted Drawer",
                new Vector3f(0f, 1.22f, -6.12f),
                new Vector3f(0f, 0f, 0.32f),
                "L1_HIDDEN_MESSAGE",
                "EV_SEALED_REFERENCE_SLIP",
                "Restricted slip recovered."
        );
        levelRoot.attachChild(fourthDrawer.getSpatial());
        im.register(fourthDrawer);

        // Level Exit Door to Ashwood Residency (Level 2)
        Node exitFrame = new Node("L1_ExitMarker");
        Geometry exitSign = new Geometry("ExitSign1", new Box(0.55f, 0.14f, 0.04f));
        exitSign.setMaterial(ProceduralModelFactory.emissiveUnshaded(am, SceneTheme.BURGUNDY_ACCENT));
        exitSign.setLocalTranslation(3.8f, 2.55f, 6.84f);
        exitFrame.attachChild(exitSign);
        levelRoot.attachChild(exitFrame);

        Door levelExitDoor = new Door(
                am, collisionWorld,
                "L1_EXIT_TO_L2",
                "Ashwood Residency (Level 2)",
                new Vector3f(3.1f, 0f, 6.86f),
                0f, 1.4f, 2.28f,
                "LEVEL_2_UNLOCKED",
                "Finish investigating the Restricted Fourth Drawer before leaving the archive.",
                2
        );
        levelRoot.attachChild(levelExitDoor.getSpatial());
        im.register(levelExitDoor);
    }
}
