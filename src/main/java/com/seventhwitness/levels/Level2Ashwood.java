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
import com.seventhwitness.interaction.MonitorProp;
import com.seventhwitness.interaction.PuzzleProp;
import com.seventhwitness.player.CollisionWorld;
import com.seventhwitness.utilities.ProceduralModelFactory;
import com.seventhwitness.utilities.ProceduralTextureFactory;
import com.seventhwitness.world.LightingRig;
import com.seventhwitness.world.RoomBuilder;

/**
 * LEVEL 2: THE EYEWITNESS — Ashwood Residency Security Office & Grounds.
 * Features building entrance, reception, security office, 4 CCTV monitors,
 * hallways, staircase, rear gate, and service passage.
 */
public class Level2Ashwood implements BaseLevel {
    private static final LevelMetadata META = new LevelMetadata(
            2,
            "Level 2: The Eyewitness",
            "Ashwood Residency — Security Office & Service Passage",
            new Vector3f(0f, 0f, 6.2f),
            0f,
            "Confront Raghav Menon, inspect the Visitor Register, reconstruct the CCTV outage, and examine the umbrella photographs."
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
                new ColorRGBA(0.15f, 0.17f, 0.21f, 1f),
                SceneTheme.COLD_CORRIDOR.mult(0.8f),
                new Vector3f(0.35f, -0.8f, -0.45f),
                settings);
        lightingRig.addPointLight(new Vector3f(-3.2f, 2.4f, 3.0f), SceneTheme.WARM_LAMP.mult(1.3f), 8.5f);
        lightingRig.addPointLight(new Vector3f(2.5f, 2.6f, 2.5f), SceneTheme.COLD_CORRIDOR.mult(1.2f), 9.0f);
        lightingRig.addPointLight(new Vector3f(0f, 2.5f, -4.5f), SceneTheme.COLD_CORRIDOR.mult(1.1f), 9.0f);

        RoomBuilder rb = new RoomBuilder(am, levelRoot, collisionWorld);
        Texture2D lobbyFloor = ProceduralTextureFactory.getConcreteTexture("ash_lobby", 62, 64, 68, true);
        Texture2D corridorWall = ProceduralTextureFactory.getPlasterTexture("ash_wall", 96, 102, 108);

        // Building Entrance & Reception + Security Office (x: -7..7, z: -2..8)
        rb.addFloor("L2_LobbyFloor", 0f, 3f, 14f, 10f, lobbyFloor, ColorRGBA.White);
        rb.addCeiling("L2_LobbyCeiling", 0f, 3.4f, 3f, 14f, 10f, new ColorRGBA(0.18f, 0.19f, 0.22f, 1f));
        rb.addWall("L2_SouthWall", 0f, 8.0f, 14f, 3.4f, 0.24f, corridorWall, ColorRGBA.White, true);
        rb.addWall("L2_WestWall", -7.0f, 3.0f, 0.24f, 3.4f, 10f, corridorWall, ColorRGBA.White, true);
        rb.addWall("L2_EastWall", 7.0f, 3.0f, 0.24f, 3.4f, 10f, corridorWall, ColorRGBA.White, true);
        rb.addWallWithDoorwayX("L2_PassageWall", 0f, -2.0f, 14f, 3.4f, 0.24f, 1.5f, corridorWall, ColorRGBA.White);

        // Service Passage & Rear Gate Courtyard (x: -5..5, z: -8.5..-2)
        rb.addFloor("L2_RearFloor", 0f, -5.25f, 10f, 6.5f,
                ProceduralTextureFactory.getConcreteTexture("ash_rear", 46, 48, 50, true), ColorRGBA.White);
        rb.addCeiling("L2_RearCeiling", 0f, 3.4f, -5.25f, 10f, 6.5f, new ColorRGBA(0.10f, 0.12f, 0.16f, 1f));
        rb.addWall("L2_RearNorth", 0f, -8.5f, 10f, 3.4f, 0.24f, corridorWall, new ColorRGBA(0.7f, 0.72f, 0.75f, 1f), true);
        rb.addWall("L2_RearWest", -5.0f, -5.25f, 0.24f, 3.4f, 6.5f, corridorWall, ColorRGBA.White, true);
        rb.addWall("L2_RearEast", 5.0f, -5.25f, 0.24f, 3.4f, 6.5f, corridorWall, ColorRGBA.White, true);

        rb.addCeilingFixture("L2_Fix1", new Vector3f(-3.2f, 3.35f, 2.8f), SceneTheme.WARM_LAMP);
        rb.addCeilingFixture("L2_Fix2", new Vector3f(2.4f, 3.35f, 3.0f), SceneTheme.COLD_CORRIDOR);
        rb.addCeilingFixture("L2_Fix3", new Vector3f(0f, 3.35f, -4.5f), SceneTheme.COLD_CORRIDOR);
        rb.addNightWindow("L2_EntranceWindow", new Vector3f(-6.85f, 1.85f, 5.2f), 2.8f, 1.5f, true);

        // Security Desk & Raghav Menon
        Node secDesk = ProceduralModelFactory.createDesk(am, "SecurityDesk", 2.4f, 1.0f, 0.78f);
        secDesk.setLocalTranslation(-3.4f, 0f, 2.8f);
        levelRoot.attachChild(secDesk);
        rb.registerFurnitureCollider("COL_SecDesk", -3.4f, 2.8f, 1.2f, 0.5f);

        Node secLamp = ProceduralModelFactory.createDeskLamp(am, "SecLamp");
        secLamp.setLocalTranslation(-4.2f, 0.78f, 2.6f);
        levelRoot.attachChild(secLamp);

        NpcCharacter raghav = new NpcCharacter(am, CharacterId.RAGHAV_MENON, new Vector3f(-3.4f, 0f, 1.75f), 0f);
        levelRoot.attachChild(raghav.getNode());
        im.register(new CharacterInteractable(raghav, gm ->
                gm.getPuzzleManager().isLevelComplete(2) ? "DLG_RAGHAV_CONFESSION" : "DLG_RAGHAV_INTRO"));

        // Thomas Reed standing near reception desk
        NpcCharacter thomas = new NpcCharacter(am, CharacterId.THOMAS_REED, new Vector3f(4.2f, 0f, 3.2f), -FastMath.HALF_PI * 0.6f);
        levelRoot.attachChild(thomas.getNode());
        im.register(new CharacterInteractable(thomas, gm -> "DLG_THOMAS_WITNESS"));

        // Puzzle 4: Visitor Register on Security Desk
        Node registerProp = ProceduralModelFactory.createDocumentProp(am, "VisitorRegister", "REGISTER");
        registerProp.setLocalTranslation(-2.85f, 0.80f, 2.95f);
        levelRoot.attachChild(registerProp);
        im.register(new PuzzleProp(
                "L2_REGISTER_PROP",
                "Inspect Visitor Register Logbook",
                registerProp,
                "L2_VISITOR_REGISTER",
                null,
                null,
                "EV_VISITOR_REGISTER",
                "Visitor Register anomaly already logged."
        ));

        // Puzzle 5: Four CCTV Monitors on Security Console
        Node monitorBench = ProceduralModelFactory.createDesk(am, "CctvBench", 2.5f, 0.65f, 0.72f);
        monitorBench.setLocalTranslation(-3.4f, 0f, 0.25f);
        levelRoot.attachChild(monitorBench);
        rb.registerFurnitureCollider("COL_CctvBench", -3.4f, 0.25f, 1.25f, 0.35f);

        for (int c = 0; c < 4; c++) {
            boolean offline = (c == 2); // CAM-03 disabled!
            Node mon = ProceduralModelFactory.createCctvMonitor(am, "CCTV_CAM_" + (c + 1), c + 1, offline);
            mon.setLocalTranslation(-4.35f + c * 0.62f, 0.96f, 0.25f);
            levelRoot.attachChild(mon);
            im.register(new MonitorProp(
                    "L2_MONITOR_" + (c + 1),
                    "CCTV Monitor CAM-0" + (c + 1),
                    mon,
                    "L2_CCTV_RECONSTRUCTION",
                    "EV_CCTV_LOG"
            ));
        }

        // Architectural 3D Staircase in East Hallway
        for (int s = 0; s < 7; s++) {
            Geometry step = new Geometry("StairStep_" + s, new Box(0.95f, 0.14f, 0.32f));
            step.setMaterial(ProceduralModelFactory.litTextured(am,
                    ProceduralTextureFactory.getConcreteTexture("stairs", 78, 78, 82, false), ColorRGBA.White, 6f));
            step.setLocalTranslation(5.3f, 0.14f + s * 0.24f, 0.8f - s * 0.34f);
            levelRoot.attachChild(step);
        }
        rb.registerFurnitureCollider("COL_Staircase", 5.3f, -0.3f, 0.95f, 1.4f);

        // Door to Service Passage & Rear Gate (unlocked after CCTV puzzle)
        Door passageDoor = new Door(
                am, collisionWorld,
                "L2_PASSAGE_DOOR",
                "Service Passage & Rear Gate",
                new Vector3f(-0.75f, 0f, -2.0f),
                0f, 1.5f, 2.28f,
                "L2_REAR_PASSAGE_DOOR",
                "Reconstruct the CCTV outage on the security monitors to trace this corridor.",
                -1
        );
        levelRoot.attachChild(passageDoor.getSpatial());
        im.register(passageDoor);

        // Rear Gate & Noor Patel + Blue Umbrella Evidence Table
        NpcCharacter noor = new NpcCharacter(am, CharacterId.NOOR_PATEL, new Vector3f(-2.6f, 0f, -5.2f), FastMath.HALF_PI * 0.5f);
        levelRoot.attachChild(noor.getNode());
        im.register(new CharacterInteractable(noor, gm -> "DLG_NOOR_WITNESS"));

        Node rearGate = new Node("RearGateVisual");
        for (int bar = -4; bar <= 4; bar++) {
            Geometry picket = new Geometry("GateBar_" + bar, new Box(0.03f, 1.15f, 0.03f));
            picket.setMaterial(ProceduralModelFactory.litColor(am, new ColorRGBA(0.18f, 0.20f, 0.22f, 1f), 40f));
            picket.setLocalTranslation(bar * 0.28f, 1.15f, -8.28f);
            rearGate.attachChild(picket);
        }
        levelRoot.attachChild(rearGate);

        // Three Umbrella Evidence Photo Boards on Rear Bench (Puzzle 6)
        Node photoTable = ProceduralModelFactory.createDesk(am, "UmbrellaPhotoBench", 2.0f, 0.85f, 0.78f);
        photoTable.setLocalTranslation(2.0f, 0f, -5.4f);
        levelRoot.attachChild(photoTable);
        rb.registerFurnitureCollider("COL_UmbrellaBench", 2.0f, -5.4f, 1.0f, 0.45f);

        for (int p = 0; p < 3; p++) {
            Geometry photo = new Geometry("UmbrellaPhoto_" + p, new Box(0.24f, 0.01f, 0.18f));
            photo.setMaterial(ProceduralModelFactory.screenTextured(am, ProceduralTextureFactory.getUmbrellaPhotoTexture(p)));
            photo.setLocalTranslation(1.35f + p * 0.65f, 0.80f, -5.4f);
            levelRoot.attachChild(photo);
            im.register(new PuzzleProp(
                    "L2_UMBRELLA_PHOTO_" + p,
                    "Examine Umbrella Photograph #" + (p + 1),
                    photo,
                    "L2_BLUE_UMBRELLA",
                    null,
                    null,
                    "EV_BLUE_UMBRELLA_PHOTO",
                    "Elena's blue umbrella with the white triangular mark confirmed."
            ));
        }

        // Level Exit Door to Elena's Former Apartment (Level 3)
        Door exitToLevel3 = new Door(
                am, collisionWorld,
                "L2_EXIT_TO_L3",
                "Elena's Former Apartment (Level 3)",
                new Vector3f(2.6f, 0f, 7.86f),
                0f, 1.4f, 2.28f,
                "LEVEL_3_UNLOCKED",
                "Complete the Visitor Register, CCTV, and Umbrella investigations first.",
                3
        );
        levelRoot.attachChild(exitToLevel3.getSpatial());
        im.register(exitToLevel3);
    }
}
