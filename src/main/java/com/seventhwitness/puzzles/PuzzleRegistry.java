package com.seventhwitness.puzzles;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Registry of all 15 main investigative puzzles across Levels 1 to 5.
 */
public final class PuzzleRegistry {
    private static final Map<String, PuzzleDefinition> PUZZLES = new LinkedHashMap<>();

    static {
        // LEVEL 1: THE SEALED CASE
        register(new PuzzleDefinition(
                "L1_MISSING_FILE",
                1,
                "Puzzle 1: The Missing Archive File",
                "Locate the missing Elena Vale case folder in Archive Aisle A.\n"
                        + "Clues:\n"
                        + "- The file code is strictly between A-107 and A-112.\n"
                        + "- The number is odd.\n"
                        + "- It is NOT A-109.\n"
                        + "Enter the exact file code:",
                "Odd numbers between 107 and 112 are 109 and 111. Exclude A-109.",
                PuzzleType.TEXT_INPUT,
                List.of(),
                List.of(),
                List.of("A-111", "A111"),
                "EV_CASE_FILE_A111",
                "File A-111 lists 7 witness references, yet only 6 statements are present.",
                "L1_RESTRICTED_DOOR",
                "File A-111 retrieved! Seven witness references exist, yet the seventh statement is RESTRICTED/SEALED."
        ));

        register(new PuzzleDefinition(
                "L1_TIMELINE",
                1,
                "Puzzle 2: Reconstruct the Evening Timeline",
                "Arrange the four logged events from the night Elena vanished in strict chronological order (earliest to latest):\n"
                        + "Click each item in order from 1st to 4th.",
                "Start with Elena's office departure (6:40 PM), then Maya's call (7:15 PM), the Security log (8:05 PM), and finally the Disappearance report (9:30 PM).",
                PuzzleType.SEQUENCE_ORDER,
                List.of(
                        "Security log: 8:05 PM",
                        "Elena's last office visit: 6:40 PM",
                        "Disappearance report: 9:30 PM",
                        "Maya's call: 7:15 PM"
                ),
                List.of(1, 3, 0, 2),
                List.of(),
                "EV_ARCHIVE_INDEX_CARD",
                "Timeline verified: 6:40 PM Office -> 7:15 PM Maya's Call -> 8:05 PM Security Log -> 9:30 PM Report.",
                null,
                "Timeline verified! Beside the ledger you uncover Evelyn's encoded index card."
        ));

        register(new PuzzleDefinition(
                "L1_HIDDEN_MESSAGE",
                1,
                "Puzzle 3: Decode Evelyn's Index Card",
                "Read the acrostic first letters on Evelyn's index card:\n"
                        + "F-104 | O-108 | U-110 | R-112 | T-115 | H-119\n"
                        + "D-201 | R-204 | A-209 | W-212 | E-216 | R-219\n"
                        + "Enter the decoded two-word location:",
                "Take the initial letter of each line in order: F-O-U-R-T-H  D-R-A-W-E-R.",
                PuzzleType.TEXT_INPUT,
                List.of(),
                List.of(),
                List.of("FOURTH DRAWER", "4TH DRAWER"),
                "EV_SEALED_REFERENCE_SLIP",
                "Decoded FOURTH DRAWER. Clues point directly back to Ashwood Residency.",
                "LEVEL_2_UNLOCKED",
                "Decoded: FOURTH DRAWER. Inside lies the note: 'You are looking in the wrong place. Check the building where it all began.'"
        ));

        // LEVEL 2: THE EYEWITNESS
        register(new PuzzleDefinition(
                "L2_VISITOR_REGISTER",
                2,
                "Puzzle 4: Ashwood Visitor Register Gap",
                "Inspect Raghav's visitor register:\n"
                        + "- Visitor A: 7:10 PM\n"
                        + "- Visitor B: 7:35 PM\n"
                        + "- Visitor C: 8:05 PM (Altered entry)\n"
                        + "- Visitor D: 8:40 PM\n"
                        + "Which entry occurs exactly 30 minutes after Visitor B?",
                "7:35 PM + 30 minutes = 8:05 PM (Visitor C).",
                PuzzleType.MULTIPLE_CHOICE,
                List.of(
                        "Visitor A (7:10 PM)",
                        "Visitor B (7:35 PM)",
                        "Visitor C (8:05 PM)",
                        "Visitor D (8:40 PM)"
                ),
                List.of(),
                List.of("2", "VISITOR C", "8:05 PM", "VISITOR C (8:05 PM)"),
                "EV_VISITOR_REGISTER",
                "Raghav falsified the 8:05 PM Visitor C entry to mask Elena's departure.",
                null,
                "Correct. The 8:05 PM Visitor C entry was fabricated to cover the exact window Elena left."
        ));

        register(new PuzzleDefinition(
                "L2_CCTV_RECONSTRUCTION",
                2,
                "Puzzle 5: CCTV Camera Reconstruction",
                "Review the four Ashwood camera feeds and identify which camera was deliberately disabled during the 8:05 PM window:",
                "Check the security monitors on Raghav's desk: CAM-03 overlooks the Service Staircase and shows signal loss.",
                PuzzleType.MULTIPLE_CHOICE,
                List.of(
                        "CAM-01: Main Lobby (Continuous)",
                        "CAM-02: Front Gate (Continuous)",
                        "CAM-03: Service Staircase (Disabled 7:55-8:25 PM)",
                        "CAM-04: Rear Courtyard (Continuous)"
                ),
                List.of(),
                List.of("2", "CAM-03", "SERVICE STAIRCASE"),
                "EV_CCTV_LOG",
                "CAM-03 (Service Staircase) was intentionally shut off between 7:55 PM and 8:25 PM.",
                "L2_REAR_PASSAGE_DOOR",
                "Confirmed: CAM-03 overlooking the Service Staircase was disabled manually from inside the building."
        ));

        register(new PuzzleDefinition(
                "L2_BLUE_UMBRELLA",
                2,
                "Puzzle 6: Identify Elena's Blue Umbrella",
                "Noor Patel saw someone carrying Elena's blue umbrella near the rear gate.\n"
                        + "Inspect the three recovered evidence photographs and select Elena's umbrella:",
                "Noor specifically noted a blue umbrella with a small white triangular mark on its handle (Photo 2).",
                PuzzleType.MULTIPLE_CHOICE,
                List.of(
                        "Photo 1: Black umbrella with curved silver grip",
                        "Photo 2: Blue umbrella with white triangular mark on handle",
                        "Photo 3: Plain blue umbrella with scratched wooden handle"
                ),
                List.of(),
                List.of("1", "PHOTO 2"),
                "EV_BLUE_UMBRELLA_PHOTO",
                "Noor saw someone walking Elena out under the blue umbrella with the white triangle mark.",
                "LEVEL_3_UNLOCKED",
                "Match confirmed. Raghav admits: 'I didn't see her disappear. I saw her leave.' Elena's apartment is now accessible."
        ));

        // LEVEL 3: THE CONTRADICTION
        register(new PuzzleDefinition(
                "L3_CONTRADICTIONS",
                3,
                "Puzzle 7: Contradictory Witness Statements",
                "Compare the three statements against the Maintenance Record:\n"
                        + "- Thomas says the service passage was locked all evening.\n"
                        + "- Raghav says the rear gate remained closed after 8:00 PM.\n"
                        + "- Daniel says no maintenance was scheduled.\n"
                        + "Yet the Maintenance Record logs the service corridor unbolted at 8:00 PM. Who is contradicted by this record?",
                "All three statements directly conflict with the 8:00 PM passage opening and departure.",
                PuzzleType.MULTIPLE_CHOICE,
                List.of(
                        "Only Thomas Reed",
                        "Only Daniel Price",
                        "All three witnesses coordinated their statements",
                        "None of them; it was a clerical typo"
                ),
                List.of(),
                List.of("2", "ALL THREE"),
                "EV_MAINTENANCE_RECORD",
                "Thomas, Raghav, and Daniel all lied together—not to hide a crime, but to protect Elena.",
                null,
                "The contradiction is deliberate: all three men aligned their stories to keep the service-passage exit off the record."
        ));

        register(new PuzzleDefinition(
                "L3_CALENDAR",
                3,
                "Puzzle 8: Elena's Wall Calendar Cipher",
                "Match Elena's circled weekdays on the wall calendar with the marked diary letters:\n"
                        + "Mon(T) Tue(R) Wed(U) Thu(S) Fri(T) | Mon(T) Tue(H) Wed(E) | Mon(L) Tue(E) Wed(T) Thu(T) Fri(E) Sat(R)\n"
                        + "Enter the three-word message:",
                "Read the parenthesized letters sequentially across the three groups.",
                PuzzleType.TEXT_INPUT,
                List.of(),
                List.of(),
                List.of("TRUST THE LETTER"),
                "EV_ELENA_CALENDAR",
                "Calendar decoded: TRUST THE LETTER.",
                null,
                "Message decoded: TRUST THE LETTER. Check Elena's personal desk for the unfinished letter."
        ));

        register(new PuzzleDefinition(
                "L3_PERSONAL_LETTER",
                3,
                "Puzzle 9: Reconstruct Elena's Personal Letter",
                "Complete the missing location in Maya's copy of Elena's final letter:\n"
                        + "\"He won't ask for explanations. He promised to meet me by the ________ ________ and help me leave.\"",
                "Look at Elena's diary note: 'He'll just be at the old staircase.'",
                PuzzleType.TEXT_INPUT,
                List.of(),
                List.of(),
                List.of("OLD STAIRCASE", "SERVICE STAIRCASE"),
                "EV_ELENA_PERSONAL_LETTER",
                "Elena trusted someone by the old staircase to keep her secret until she was safe.",
                "LEVEL_4_UNLOCKED",
                "Letter reconstructed. Maya asks softly: 'You really don't remember that night, do you?' Courthouse Basement unlocked."
        ));

        // LEVEL 4: THE SEVENTH FILE
        register(new PuzzleDefinition(
                "L4_SAFE_COMBINATION",
                4,
                "Puzzle 10: Courthouse Vault Combination",
                "Unlock Inspector Dev Malhotra's confidential safe.\n"
                        + "Clue etched on the ledger:\n"
                        + "- Seven witnesses\n"
                        + "- One disabled camera\n"
                        + "- Three missing pages\n"
                        + "Enter the 3-digit safe combination:",
                "Seven (7), One (1), Three (3) -> 713.",
                PuzzleType.TEXT_INPUT,
                List.of(),
                List.of(),
                List.of("713"),
                "EV_SAFE_CASE_FILE",
                "Safe 713 opened! Inside is a sealed envelope addressed to ALEX ROWAN.",
                "L4_DEV_INNER_ROOM",
                "The safe clicks open. Inside lies the protected seventh witness dossier, addressed to ALEX ROWAN."
        ));

        register(new PuzzleDefinition(
                "L4_ARCHIVE_INDEX",
                4,
                "Puzzle 11: Connect the Restricted Index",
                "Link the three documents stored in Dev's basement index to establish their true status:\n"
                        + "1) Restricted Statement #7\n"
                        + "2) Confidential Correspondence\n"
                        + "3) Original Closure Report\n"
                        + "Why were these three grouped together?",
                "The seventh statement was not lost or destroyed—Dev intentionally sealed it for protection.",
                PuzzleType.MULTIPLE_CHOICE,
                List.of(
                        "They were marked for shredding",
                        "They were sealed under protection until Elena was safe",
                        "They were misfiled from another precinct",
                        "They proved Elena never lived at Ashwood"
                ),
                List.of(),
                List.of("1", "SEALED UNDER PROTECTION"),
                null,
                "Dev sealed the restricted statement alongside the closure report to shield Witness #7.",
                null,
                "Verified: the seventh statement was preserved under protective seal, never destroyed."
        ));

        register(new PuzzleDefinition(
                "L4_AUDIO_RECONSTRUCTION",
                4,
                "Puzzle 12: Reconstruct the Basement Recording",
                "Order the three damaged tape fragments from Dev's interrogation archive in their original spoken sequence:",
                "Start with Dev's assertion ('She is not being taken...'), then the question ('Then who is helping her?'), then the answer ('Someone who promised they would.').",
                PuzzleType.SEQUENCE_ORDER,
                List.of(
                        "\"Someone who promised they would.\"",
                        "\"She is not being taken. She is leaving.\"",
                        "\"Then who is helping her?\""
                ),
                List.of(1, 2, 0),
                List.of(),
                "EV_COURTHOUSE_TAPE",
                "Elena's message on the tape: 'Alex, if you are listening to this, it means you finally came back.'",
                "LEVEL_5_UNLOCKED",
                "Recording restored! Elena's voice plays: 'Alex, if you are listening to this, it means you finally came back.' Final Interrogation Room unlocked."
        ));

        // LEVEL 5: THE FINAL TESTIMONY
        register(new PuzzleDefinition(
                "L5_RECONSTRUCT_NIGHT",
                5,
                "Puzzle 13: Reconstruct the Night at Ashwood",
                "Arrange all seven events of that night in true chronological order from start to finish:",
                "Maya -> Thomas (camera) -> Daniel (passage) -> Raghav (log) -> Noor (umbrella) -> Alex (escort) -> Dev (seals statement).",
                PuzzleType.SEQUENCE_ORDER,
                List.of(
                        "Raghav records the false visitor entry.",
                        "Alex helps Elena leave.",
                        "Elena meets Maya.",
                        "Inspector Dev seals the statement.",
                        "Daniel opens the service passage.",
                        "Noor sees the blue umbrella.",
                        "Thomas disables the corridor camera."
                ),
                List.of(2, 6, 4, 0, 5, 1, 3),
                List.of(),
                null,
                "Complete 7-step chain of events reconstructed.",
                null,
                "Every single piece of the night fits cleanly without a single contradiction."
        ));

        register(new PuzzleDefinition(
                "L5_SEVENTH_WITNESS",
                5,
                "Puzzle 14: Identify the Seventh Witness",
                "Six people stood guard over parts of Elena's departure:\n"
                        + "Thomas, Maya, Raghav, Daniel, Noor, and Evelyn.\n"
                        + "Who sat in the seventh chair, helped Elena through the service passage, and gave the protected statement?",
                "Look at who the sealed envelope in the courthouse was addressed to.",
                PuzzleType.TEXT_INPUT,
                List.of(),
                List.of(),
                List.of("ALEX ROWAN", "ALEX"),
                "EV_ALEX_SEALED_STATEMENT",
                "Confirmed: Alex Rowan is the Seventh Witness.",
                null,
                "The seventh chair was yours. Your sealed statement unlocks on the interrogation desk."
        ));

        register(new PuzzleDefinition(
                "L5_FINAL_PROMISE",
                5,
                "Puzzle 15: The Final Promise",
                "Read Elena's words from the monitor:\n"
                        + "\"You promised to help me leave. You did. You promised to keep my secret. You did. But you also promised that one day, when it was safe, you would help me tell the truth.\"\n\n"
                        + "Enter the final verification phrase to unseal the case:",
                "Type: I REMEMBER",
                PuzzleType.TEXT_INPUT,
                List.of(),
                List.of(),
                List.of("I REMEMBER"),
                "EV_FINAL_PHOTO_MEMORY",
                "Verification complete: I REMEMBER. Case A-111 is officially closed.",
                "ENDING_UNLOCKED",
                "Statement unsealed. Elena's final recording is ready."
        ));
    }

    private PuzzleRegistry() {}

    private static void register(PuzzleDefinition def) {
        PUZZLES.put(def.getId(), def);
    }

    public static PuzzleDefinition get(String id) {
        return PUZZLES.get(id);
    }

    public static Collection<PuzzleDefinition> all() {
        return Collections.unmodifiableCollection(PUZZLES.values());
    }
}
