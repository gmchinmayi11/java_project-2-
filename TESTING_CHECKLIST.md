# THE SEVENTH WITNESS — QA & Testing Checklist

## Build & Unit Tests
- [ ] `gradle test` passes all tests in `PuzzleRegistryTest`, `EvidenceManagerTest`, `SaveDataTest`, and `CollisionWorldTest`
- [ ] `gradle run` launches a 1280x720 LWJGL3 window titled **The Seventh Witness**

## Main Menu & Intro
- [ ] Main Menu displays **New Investigation**, **Continue** (disabled when no save exists), **Settings**, **Credits**, and **Exit**
- [ ] Settings adjust mouse sensitivity, master/music volume, FOV, shadows, and Y-invert
- [ ] Clicking **New Investigation** opens the Intro Cinematic with Ashwood photograph and handwritten note

## Level 1: Municipal Records Archive
- [ ] Talk to Evelyn D'Souza (`[E]`) and test branching questions
- [ ] Inspect Anonymous Envelope & Old Ashwood Photo on Evelyn's desk
- [ ] Puzzle 1 (Filing Cabinet Aisle A): `A-111` unlocks the Restricted Document Room door
- [ ] Puzzle 2 (Timeline Ledger): Order `6:40 PM -> 7:15 PM -> 8:05 PM -> 9:30 PM` reveals Index Card
- [ ] Puzzle 3 (Fourth Drawer inside Restricted Room): `FOURTH DRAWER` unlocks Level 2 exit door

## Level 2: Ashwood Residency
- [ ] Talk to Raghav Menon, Thomas Reed, and Noor Patel
- [ ] Puzzle 4 (Visitor Register): `Visitor C (8:05 PM)`
- [ ] Puzzle 5 (CCTV Monitors): `CAM-03: Service Staircase` unlocks Service Passage door
- [ ] Puzzle 6 (Umbrella Photos): `Photo 2: Blue umbrella with white triangular mark` unlocks Level 3 exit door

## Level 3: Elena's Former Apartment
- [ ] Talk to Maya Sen and Daniel Price
- [ ] Puzzle 7 (Contradictions): `All three witnesses coordinated their statements`
- [ ] Puzzle 8 (Wall Calendar): `TRUST THE LETTER`
- [ ] Puzzle 9 (Personal Desk Letter): `OLD STAIRCASE` unlocks Level 4 exit door

## Level 4: Courthouse Records Basement
- [ ] Talk to Inspector Dev Malhotra
- [ ] Puzzle 10 (Vault Safe): `713` unlocks Dev's Investigation Room
- [ ] Puzzle 11 (Archive Index): `They were sealed under protection until Elena was safe`
- [ ] Puzzle 12 (Reel-to-Reel Tape): Order `"She is not being taken. She is leaving." -> "Then who is helping her?" -> "Someone who promised they would."` unlocks Level 5

## Level 5: Original Interrogation Room & Ending
- [ ] Verify 6 witness chairs + 1 burgundy seventh chair + one-way mirror + evidence display + monitor
- [ ] Puzzle 13 (Evidence Display): Complete 7-step chronological chain
- [ ] Puzzle 14 (Sealed Testimony): `ALEX ROWAN`
- [ ] Puzzle 15 (Central Monitor): `I REMEMBER` triggers canonical 4-stage Ending Sequence
- [ ] Ending displays Alex's statement, Elena's recording, Alex & Elena photograph with `"Some promises are worth remembering."`, and `CASE CLOSED.`

## Persistence & Controls
- [ ] `F` toggles flashlight; `J` opens Journal; `I` opens Evidence Inventory; `B` opens Evidence Board; `ESC` pauses
- [ ] Save & exit, relaunch, and click **Continue** to restore level, position, evidence, and solved puzzles
