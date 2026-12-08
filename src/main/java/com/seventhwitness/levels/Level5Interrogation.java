package com.seventhwitness.levels;

import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;
import com.jme3.texture.Texture2D;
import com.seventhwitness.core.GameSettings;
import com.seventhwitness.core.SceneTheme;
import com.seventhwitness.interaction.InteractionManager;
import com.seventhwitness.interaction.MonitorProp;
import com.seventhwitness.interaction.PuzzleProp;
import com.seventhwitness.player.CollisionWorld;
import com.seventhwitness.utilities.ProceduralModelFactory;
import com.seventhwitness.utilities.ProceduralTextureFactory;
import com.seventhwitness.world.LightingRig;
import com.seventhwitness.world.RoomBuilder;

/**
 * LEVEL 5: THE FINAL TESTIMONY — Original Interrogation Room.
 * Features six empty chairs, a seventh chair set apart, central desk,
 * monitor, sealed document, and evidence display wall.
 */
public class Level5Interrogation implements BaseLevel {
    private static final LevelMetadata META = new LevelMetadata(
            5,
            "Level 5: The Final Testimony",
            "Original Interrogation Room",
            new Vector3f(0f, 0f, 4.6f),
            0f,
            "Reconstruct the seven-step sequence on the Evidence Display, inspect the Sealed Document, and complete the Final Promise on the Monitor."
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
                SceneTheme.INTERROGATION_AMBIENT,
                new ColorRGBA(0.45f, 0.48f, 0.54f, 1f),
                new Vector3f(0f, -0.95f, -0.2f),
                settings);
        lightingRig.addPointLight(new Vector3f(0f, 2.55f, 0f), SceneTheme.WARM_LAMP.mult(1.4f), 9.0f);
        lightingRig.addPointLight(new Vector3f(0f, 2.2f, -4.4f), SceneTheme.COLD_CORRIDOR.mult(0.9f), 7.0f);

        RoomBuilder rb = new RoomBuilder(am, levelRoot, collisionWorld);
        Texture2D floorTex = ProceduralTextureFactory.getConcreteTexture("int_floor", 44, 46, 50, true);
        Texture2D wallTex = ProceduralTextureFactory.getPlasterTexture("int_wall", 72, 76, 82);

        // Interrogation Room (x: -5.5..5.5, z: -5.5..5.5)
        rb.addFloor("L5_Floor", 0f, 0f, 11f, 11f, floorTex, ColorRGBA.White);
        rb.addCeiling("L5_Ceiling", 0f, 3.2f, 0f, 11f, 11f, new ColorRGBA(0.14f, 0.15f, 0.17f, 1f));
        rb.addWall("L5_North", 0f, -5.5f, 11f, 3.2f, 0.24f, wallTex, ColorRGBA.White, true);
        rb.addWall("L5_South", 0f, 5.5f, 11f, 3.2f, 0.24f, wallTex, ColorRGBA.White, true);
        rb.addWall("L5_West", -5.5f, 0f, 0.24f, 3.2f, 11f, wallTex, ColorRGBA.White, true);
        rb.addWall("L5_East", 5.5f, 0f, 0.24f, 3.2f, 11f, wallTex, ColorRGBA.White, true);

        rb.addCeilingFixture("L5_OverheadLight", new Vector3f(0f, 3.15f, 0f), SceneTheme.WARM_LAMP);

        // One-Way Observation Mirror on West Wall
        Geometry mirror = new Geometry("ObservationMirror", new Box(0.03f, 0.75f, 2.1f));
        mirror.setMaterial(ProceduralModelFactory.litColor(am, new ColorRGBA(0.12f, 0.16f, 0.22f, 1f), 96f));
        mirror.setLocalTranslation(-5.34f, 1.65f, 0f);
        levelRoot.attachChild(mirror);

        // Central Desk
        Node centralDesk = ProceduralModelFactory.createDesk(am, "InterrogationDesk", 2.4f, 1.25f, 0.78f);
        centralDesk.setLocalTranslation(0f, 0f, 0f);
        levelRoot.attachChild(centralDesk);
        rb.registerFurnitureCollider("COL_IntDesk", 0f, 0f, 1.2f, 0.65f);

        // Six Empty Witness Chairs Arranged in a Semicircle
        ColorRGBA witnessChairColor = new ColorRGBA(0.24f, 0.26f, 0.28f, 1f);
        Vector3f[] sixChairPos = {
                new Vector3f(-2.1f, 0f, -1.6f),
                new Vector3f(-1.25f, 0f, -2.15f),
                new Vector3f(-0.42f, 0f, -2.35f),
                new Vector3f(0.42f, 0f, -2.35f),
                new Vector3f(1.25f, 0f, -2.15f),
                new Vector3f(2.1f, 0f, -1.6f)
        };
        for (int i = 0; i < 6; i++) {
            Node chair = ProceduralModelFactory.createChair(am, "WitnessChair_" + (i + 1), witnessChairColor);
            chair.setLocalTranslation(sixChairPos[i]);
            chair.lookAt(new Vector3f(0f, 0f, 0f), Vector3f.UNIT_Y);
            levelRoot.attachChild(chair);
        }

        // The Seventh Chair — Set Apart on the Player's Side in Deep Burgundy
        Node seventhChair = ProceduralModelFactory.createChair(am, "SeventhChair", SceneTheme.BURGUNDY_ACCENT);
        seventhChair.setLocalTranslation(0f, 0f, 1.35f);
        seventhChair.rotate(0f, FastMath.PI, 0f);
        levelRoot.attachChild(seventhChair);

        // Evidence Display Board on North Wall (Puzzle 13: Reconstruct the Night)
        Geometry displayBoard = new Geometry("EvidenceDisplayBoard", new Box(2.2f, 0.95f, 0.05f));
        displayBoard.setMaterial(ProceduralModelFactory.litTextured(am,
                ProceduralTextureFactory.getWoodTexture("board_frame", 60, 40, 28), ColorRGBA.White, 8f));
        displayBoard.setLocalTranslation(0f, 1.68f, -5.32f);
        levelRoot.attachChild(displayBoard);

        Geometry boardSurface = new Geometry("EvidenceBoardPinned", new Box(2.05f, 0.82f, 0.02f));
        boardSurface.setMaterial(ProceduralModelFactory.screenTextured(am,
                ProceduralTextureFactory.getDocumentTexture("EVIDENCE_DISPLAY")));
        boardSurface.setLocalTranslation(0f, 1.68f, -5.28f);
        levelRoot.attachChild(boardSurface);

        im.register(new PuzzleProp(
                "L5_EVIDENCE_DISPLAY",
                "Reconstruct the Night on the Evidence Display",
                boardSurface,
                "L5_RECONSTRUCT_NIGHT",
                null,
                null,
                null,
                "All seven events of that night reconstructed."
        ));

        // Sealed Document on Central Desk (Puzzle 14: Identify the Seventh Witness)
        Node sealedDoc = ProceduralModelFactory.createFolderProp(am, "SealedTestimonyFolder", SceneTheme.BURGUNDY_ACCENT);
        sealedDoc.setLocalTranslation(-0.62f, 0.80f, 0.10f);
        levelRoot.attachChild(sealedDoc);
        im.register(new PuzzleProp(
                "L5_SEALED_DOC",
                "Examine the Sealed Seventh Testimony",
                sealedDoc,
                "L5_SEVENTH_WITNESS",
                "L5_RECONSTRUCT_NIGHT",
                "First reconstruct the seven events on the Evidence Display Board on the far wall.",
                "EV_ALEX_SEALED_STATEMENT",
                "Seventh Witness confirmed: Alex Rowan."
        ));

        // Central Monitor (Puzzle 15: Reconstruct the Final Promise -> Triggers Ending)
        Node monitor = ProceduralModelFactory.createCctvMonitor(am, "FinalMonitor", 0, false);
        monitor.setLocalTranslation(0.48f, 1.00f, -0.10f);
        levelRoot.attachChild(monitor);
        im.register(new MonitorProp(
                "L5_FINAL_MONITOR",
                "Interrogation Monitor (Final Promise)",
                monitor,
                "L5_FINAL_PROMISE",
                "EV_FINAL_PHOTO_MEMORY"
        ));
    }
}
