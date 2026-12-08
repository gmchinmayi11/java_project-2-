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
import com.seventhwitness.interaction.InteractionManager;
import com.seventhwitness.interaction.PuzzleProp;
import com.seventhwitness.player.CollisionWorld;
import com.seventhwitness.utilities.ProceduralModelFactory;
import com.seventhwitness.utilities.ProceduralTextureFactory;
import com.seventhwitness.world.LightingRig;
import com.seventhwitness.world.RoomBuilder;

/**
 * LEVEL 3: THE CONTRADICTION — Elena's Former Apartment.
 * Features living room, bedroom, bookshelves, personal desk, calendar, photographs,
 * letters, Maya Sen, and Daniel Price.
 */
public class Level3Apartment implements BaseLevel {
    private static final LevelMetadata META = new LevelMetadata(
            3,
            "Level 3: The Contradiction",
            "Elena Vale's Former Apartment",
            new Vector3f(0f, 0f, 5.2f),
            0f,
            "Speak with Maya Sen, compare witness contradictions against the maintenance record, decode the calendar, and reconstruct Elena's letter."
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
                new ColorRGBA(0.20f, 0.18f, 0.17f, 1f),
                SceneTheme.WARM_LAMP.mult(0.85f),
                new Vector3f(-0.35f, -0.8f, 0.3f),
                settings);
        lightingRig.addPointLight(new Vector3f(-1.5f, 2.3f, 2.2f), SceneTheme.WARM_LAMP.mult(1.35f), 8.5f);
        lightingRig.addPointLight(new Vector3f(0.5f, 2.3f, -4.4f), SceneTheme.WARM_LAMP.mult(1.25f), 8.5f);

        RoomBuilder rb = new RoomBuilder(am, levelRoot, collisionWorld);
        Texture2D woodFloor = ProceduralTextureFactory.getWoodTexture("apt_floor", 98, 70, 48);
        Texture2D warmWall = ProceduralTextureFactory.getPlasterTexture("apt_wall", 142, 134, 120);

        // Living Room (x: -6..6, z: -1..6.5) + Bedroom (x: -5..5, z: -7..-1)
        rb.addFloor("L3_LivingFloor", 0f, 2.75f, 12f, 7.5f, woodFloor, ColorRGBA.White);
        rb.addCeiling("L3_LivingCeiling", 0f, 3.2f, 2.75f, 12f, 7.5f, new ColorRGBA(0.28f, 0.26f, 0.25f, 1f));
        rb.addWall("L3_SouthWall", 0f, 6.5f, 12f, 3.2f, 0.22f, warmWall, ColorRGBA.White, true);
        rb.addWall("L3_WestWall", -6.0f, 2.75f, 0.22f, 3.2f, 7.5f, warmWall, ColorRGBA.White, true);
        rb.addWall("L3_EastWall", 6.0f, 2.75f, 0.22f, 3.2f, 7.5f, warmWall, ColorRGBA.White, true);
        rb.addWallWithDoorwayX("L3_BedroomPartition", 0f, -1.0f, 12f, 3.2f, 0.22f, 1.35f, warmWall, ColorRGBA.White);

        rb.addFloor("L3_BedFloor", 0f, -4.0f, 10f, 6f, woodFloor, ColorRGBA.White);
        rb.addCeiling("L3_BedCeiling", 0f, 3.2f, -4.0f, 10f, 6f, new ColorRGBA(0.26f, 0.24f, 0.24f, 1f));
        rb.addWall("L3_BedNorth", 0f, -7.0f, 10f, 3.2f, 0.22f, warmWall, ColorRGBA.White, true);
        rb.addWall("L3_BedWest", -5.0f, -4.0f, 0.22f, 3.2f, 6f, warmWall, ColorRGBA.White, true);
        rb.addWall("L3_BedEast", 5.0f, -4.0f, 0.22f, 3.2f, 6f, warmWall, ColorRGBA.White, true);

        rb.addCeilingFixture("L3_Fix1", new Vector3f(0f, 3.15f, 2.6f), SceneTheme.WARM_LAMP);
        rb.addCeilingFixture("L3_Fix2", new Vector3f(0f, 3.15f, -4.0f), SceneTheme.WARM_LAMP);
        rb.addNightWindow("L3_LivingWindow", new Vector3f(-5.86f, 1.75f, 2.5f), 2.4f, 1.4f, true);

        // Living Room Bookshelves & Sofa
        Node shelf1 = ProceduralModelFactory.createBookshelf(am, "ElenaShelf", 2.2f, 2.1f, 4);
        shelf1.setLocalTranslation(4.6f, 0f, 1.5f);
        shelf1.rotate(0f, -FastMath.HALF_PI, 0f);
        levelRoot.attachChild(shelf1);
        rb.registerFurnitureCollider("COL_ElenaShelf", 4.6f, 1.5f, 0.25f, 1.1f);

        // Maya Sen in Living Room
        NpcCharacter maya = new NpcCharacter(am, CharacterId.MAYA_SEN, new Vector3f(-2.6f, 0f, 2.2f), FastMath.HALF_PI * 0.4f);
        levelRoot.attachChild(maya.getNode());
        im.register(new CharacterInteractable(maya, gm ->
                gm.getPuzzleManager().isSolved("L3_PERSONAL_LETTER") ? "DLG_MAYA_REVELATION" : "DLG_MAYA_INTRO"));

        // Daniel Price waiting near the apartment hallway
        NpcCharacter daniel = new NpcCharacter(am, CharacterId.DANIEL_PRICE, new Vector3f(3.8f, 0f, 4.4f), -FastMath.HALF_PI * 0.7f);
        levelRoot.attachChild(daniel.getNode());
        im.register(new CharacterInteractable(daniel, gm -> "DLG_DANIEL_WITNESS"));

        // Living Room Table with Maintenance Record (Puzzle 7: Contradictions)
        Node coffeeTable = ProceduralModelFactory.createDesk(am, "LivingTable", 1.8f, 0.9f, 0.74f);
        coffeeTable.setLocalTranslation(-1.2f, 0f, 1.8f);
        levelRoot.attachChild(coffeeTable);
        rb.registerFurnitureCollider("COL_LivingTable", -1.2f, 1.8f, 0.9f, 0.45f);

        Node maintDoc = ProceduralModelFactory.createFolderProp(am, "MaintRecordProp", SceneTheme.BURGUNDY_ACCENT);
        maintDoc.setLocalTranslation(-1.2f, 0.76f, 1.8f);
        levelRoot.attachChild(maintDoc);
        im.register(new PuzzleProp(
                "L3_CONTRADICTION_STATION",
                "Compare Witness Statements & Maintenance Record",
                maintDoc,
                "L3_CONTRADICTIONS",
                null,
                null,
                "EV_MAINTENANCE_RECORD",
                "Maintenance Record contradictions confirmed."
        ));

        // Bedroom Door
        Door bedroomDoor = new Door(
                am, collisionWorld,
                "L3_BEDROOM_DOOR",
                "Elena's Bedroom",
                new Vector3f(-0.675f, 0f, -1.0f),
                0f, 1.35f, 2.26f,
                null, null, -1
        );
        levelRoot.attachChild(bedroomDoor.getSpatial());
        im.register(bedroomDoor);

        // Bedroom Bed
        Node bed = new Node("ElenaBed");
        Geometry mattress = new Geometry("Mattress", new Box(1.0f, 0.25f, 1.15f));
        mattress.setMaterial(ProceduralModelFactory.litColor(am, new ColorRGBA(0.84f, 0.80f, 0.74f, 1f), 4f));
        mattress.setLocalTranslation(-3.2f, 0.35f, -4.6f);
        bed.attachChild(mattress);
        Geometry frame = new Geometry("BedFrame", new Box(1.06f, 0.16f, 1.22f));
        frame.setMaterial(ProceduralModelFactory.litColor(am, SceneTheme.WOOD_DARK, 10f));
        frame.setLocalTranslation(-3.2f, 0.16f, -4.6f);
        bed.attachChild(frame);
        levelRoot.attachChild(bed);
        rb.registerFurnitureCollider("COL_Bed", -3.2f, -4.6f, 1.08f, 1.24f);

        // Wall Calendar (Puzzle 8: TRUST THE LETTER)
        Geometry calendar = new Geometry("WallCalendar", new Box(0.32f, 0.40f, 0.02f));
        calendar.setMaterial(ProceduralModelFactory.screenTextured(am, ProceduralTextureFactory.getDocumentTexture("CALENDAR")));
        calendar.setLocalTranslation(1.8f, 1.65f, -6.86f);
        levelRoot.attachChild(calendar);
        im.register(new PuzzleProp(
                "L3_CALENDAR_PROP",
                "Inspect Elena's Wall Calendar",
                calendar,
                "L3_CALENDAR",
                null,
                null,
                "EV_ELENA_CALENDAR",
                "Calendar decoded: TRUST THE LETTER."
        ));

        // Personal Desk in Bedroom (Puzzle 9: Personal Letter)
        Node personalDesk = ProceduralModelFactory.createDesk(am, "ElenaPersonalDesk", 1.8f, 0.85f, 0.78f);
        personalDesk.setLocalTranslation(3.0f, 0f, -4.2f);
        levelRoot.attachChild(personalDesk);
        rb.registerFurnitureCollider("COL_PersonalDesk", 3.0f, -4.2f, 0.9f, 0.45f);

        Node deskLamp = ProceduralModelFactory.createDeskLamp(am, "ElenaDeskLamp");
        deskLamp.setLocalTranslation(3.6f, 0.78f, -4.4f);
        levelRoot.attachChild(deskLamp);

        Node letterProp = ProceduralModelFactory.createDocumentProp(am, "PersonalLetter", "LETTER");
        letterProp.setLocalTranslation(2.9f, 0.80f, -4.15f);
        levelRoot.attachChild(letterProp);
        im.register(new PuzzleProp(
                "L3_LETTER_PROP",
                "Reconstruct Elena's Incomplete Letter",
                letterProp,
                "L3_PERSONAL_LETTER",
                "L3_CALENDAR",
                "Decode Elena's wall calendar first to locate the hidden letter clue.",
                "EV_ELENA_PERSONAL_LETTER",
                "Elena's personal letter reconstructed."
        ));

        // Framed Ashwood Photograph on Bedroom Wall
        Geometry wallPhoto = new Geometry("WallPhoto", new Box(0.28f, 0.20f, 0.02f));
        wallPhoto.setMaterial(ProceduralModelFactory.screenTextured(am, ProceduralTextureFactory.getAshwoodPhotoTexture(false)));
        wallPhoto.setLocalTranslation(-1.2f, 1.65f, -6.86f);
        levelRoot.attachChild(wallPhoto);

        // Exit Door to Courthouse Basement (Level 4)
        Door exitToLevel4 = new Door(
                am, collisionWorld,
                "L3_EXIT_TO_L4",
                "Courthouse Records Basement (Level 4)",
                new Vector3f(2.8f, 0f, 6.36f),
                0f, 1.4f, 2.26f,
                "LEVEL_4_UNLOCKED",
                "Compare the contradictory statements, decode the calendar, and reconstruct Elena's letter first.",
                4
        );
        levelRoot.attachChild(exitToLevel4.getSpatial());
        im.register(exitToLevel4);
    }
}
