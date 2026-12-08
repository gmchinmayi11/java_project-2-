# THE SEVENTH WITNESS

A complete, first-person 3D detective mystery desktop game built in **Java 21** and **jMonkeyEngine 3.8.1-stable** using **Gradle**.

## Story Premise
Seven years ago, **Elena Vale** (24) disappeared from Ashwood Residency. Six witnesses gave fragmented accounts, and the police closed Case A-111 as a voluntary departure. Seven years later, **Alex Rowan** (26) receives an anonymous envelope containing an old photograph of Ashwood Residency, a photocopy of the closure report, and a note:

> *"Six people told the police what they saw. One person told them what they needed to hear. Find the seventh witness."*

Explore five connected 3D locations, question witnesses, inspect evidence, solve 15 investigative puzzles, and uncover the truth behind the seventh chair.

---

## Requirements (Windows Desktop)
- **JDK 21** (Eclipse Temurin / Oracle JDK 21)
- **Gradle 8.10+** (or generate/use Gradle Wrapper)
- **Visual Studio Code** with *Extension Pack for Java* and *Gradle for Java* (optional)
- OpenGL 3.3+ compatible GPU drivers

---

## Build & Run Guide (Windows)

### Option 1: Using Gradle CLI
1. Open a terminal in the project root directory.
2. Verify Java 21 is active:
   ```bat
   java -version
   ```
3. Run unit tests:
   ```bat
   gradle test
   ```
4. Launch the 3D desktop game:
   ```bat
   gradle run
   ```
5. Build a standalone fat JAR (with all LWJGL3 natives):
   ```bat
   gradle fatJar
   java -jar build\libs\TheSeventhWitness-1.0.0-all.jar
   ```

### Option 2: Visual Studio Code
1. Open this folder in Visual Studio Code (`File -> Open Folder...`).
2. Install recommended extensions when prompted (`vscjava.vscode-java-pack`, `vscjava.vscode-gradle`).
3. Wait for Gradle import to finish, then press **F5** (uses `.vscode/launch.json`) or run `Main.java`.

---

## Controls
- **W / A / S / D** (or Arrow Keys): Move
- **Mouse**: First-person camera look
- **Shift**: Sprint
- **E**: Interact (talk to characters, open doors/drawers, inspect evidence, activate monitors/puzzles)
- **F**: Toggle flashlight
- **J**: Open/close Investigation Journal
- **I**: Open/close Evidence Inventory & Inspection
- **B**: Open/close Evidence Board & Fast Travel
- **ESC**: Pause Menu / Close active overlay

---

## Save Files Location
Progress and settings are automatically saved locally in JSON format:
- **Windows**: `%USERPROFILE%\.seventhwitness\savegame.json` and `%USERPROFILE%\.seventhwitness\settings.json`
- **Linux/macOS**: `~/.seventhwitness/savegame.json` and `~/.seventhwitness/settings.json`

---

## Asset Setup Notes
All 3D rooms, furniture, stylised characters, documents, CCTV feeds, photographs, sound effects, ambient drones, and suspense music are generated procedurally in Java at startup—no paid or external downloads are required. See `src/main/resources/README_ASSETS.txt` if you want to add custom texture/audio overrides.

---

## Project Structure
```
src/main/java/com/seventhwitness/
  Main.java
  core/          (GameManager, GameState, GameSettings, SceneTheme)
  utilities/     (ProceduralTextureFactory, ProceduralModelFactory, MathUtils, TextWrapUtils)
  audio/         (ProceduralSoundGenerator, AudioManager)
  save/          (SaveData, SaveManager)
  evidence/      (EvidenceCategory, EvidenceItem, EvidenceRegistry, EvidenceManager, WitnessProfile, TimelineEntry, EvidenceConnection, InvestigationJournal)
  puzzles/       (PuzzleType, PuzzleDefinition, PuzzleRegistry, PuzzleManager, PuzzleResult)
  dialogue/      (DialogueLine, DialogueChoice, DialogueSequence, DialogueRegistry, DialogueManager)
  characters/    (CharacterId, CharacterModelFactory, NpcCharacter)
  interaction/   (Interactable, Door, Drawer, EvidenceProp, MonitorProp, SafeProp, PuzzleProp, CharacterInteractable, InteractionManager)
  player/        (CollisionWorld, FirstPersonCamera, PlayerController)
  world/         (RoomBuilder, LightingRig, WorldManager)
  levels/        (BaseLevel, LevelMetadata, LevelManager, Level1Archive..Level5Interrogation)
  ui/            (UITheme, UIWidget, UIButton, UITextField, UIManager, MainMenu, IntroCinematicScreen, GameHUD, DialogueScreen, EvidenceInspectScreen, PuzzleScreen, JournalScreen, EvidenceBoardScreen, PauseMenu, EndingScreen)
src/test/java/com/seventhwitness/
  evidence/EvidenceManagerTest.java
  puzzles/PuzzleRegistryTest.java
  save/SaveDataTest.java
  player/CollisionWorldTest.java
```
