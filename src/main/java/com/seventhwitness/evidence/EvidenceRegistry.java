package com.seventhwitness.evidence;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Canonical catalog of all evidence items across the intro envelope and all five levels.
 */
public final class EvidenceRegistry {
    private static final Map<String, EvidenceItem> ITEMS = new LinkedHashMap<>();

    static {
        register(new EvidenceItem(
                "EV_ANONYMOUS_ENVELOPE",
                "Anonymous Envelope & Note",
                "Delivered to Alex Rowan seven years after Elena Vale's disappearance.",
                EvidenceCategory.DOCUMENT,
                1,
                "POSTMARK: UNTRACED.\nInside: an old photograph of Ashwood Residency, a photocopy of the original police closure report, and a handwritten note:\n\n\"Six people told the police what they saw. One person told them what they needed to hear. Find the seventh witness.\"",
                "Initiates the reopening of Elena Vale's disappearance.",
                "DOC_ENVELOPE"
        ));
        register(new EvidenceItem(
                "EV_ASHWOOD_OLD_PHOTO",
                "Old Photograph of Ashwood Residency",
                "A weathered print of Ashwood Residency taken seven years ago.",
                EvidenceCategory.PHOTOGRAPH,
                1,
                "Ashwood Residency photographed from the street at dusk. The service passage door on the eastern flank is visible near the stairwell.",
                "Links the investigation back to Ashwood Residency.",
                "PHOTO_ASHWOOD"
        ));
        register(new EvidenceItem(
                "EV_CASE_FILE_A111",
                "Case File A-111 (Elena Vale)",
                "Original municipal archive summary folder retrieved from cabinet aisle A.",
                EvidenceCategory.DOCUMENT,
                1,
                "CASE NO: A-111 | SUBJECT: ELENA VALE (AGE 24)\nOFFICIAL CONCLUSION: VOLUNTARY DEPARTURE.\nWITNESS REFERENCES INDEXED: 7.\nACCESSIBLE STATEMENTS: 6 (Thomas Reed, Maya Sen, Raghav Menon, Daniel Price, Noor Patel, Evelyn D'Souza).\nSTATEMENT #7: [RESTRICTED / SEALED BY INSPECTOR DEV MALHOTRA].",
                "Proves a seventh witness existed whose statement was sealed.",
                "DOC_A111"
        ));
        register(new EvidenceItem(
                "EV_ARCHIVE_INDEX_CARD",
                "Evelyn's Encoded Index Card",
                "A handwritten archive card tucked beside the municipal timeline ledger.",
                EvidenceCategory.DOCUMENT,
                1,
                "INDEX KEY: Read the first letter of each archive cross-reference line:\n\nF-104 Filed Oct 14\nO-108 Original log\nU-110 Unredacted index\nR-112 Redacted copy\nT-115 Transfer slip\nH-119 Hallway note\n\nD-201 Desk drawer\nR-204 Restricted key\nA-209 Ashwood ledger\nW-212 Witness roster\nE-216 Evidence copy\nR-219 Record seal",
                "Spells FOURTH DRAWER, guiding Alex to Evelyn's restricted drawer.",
                "DOC_INDEX"
        ));
        register(new EvidenceItem(
                "EV_SEALED_REFERENCE_SLIP",
                "Restricted Witness Reference Slip",
                "Retrieved from the fourth drawer in the Restricted Document Room.",
                EvidenceCategory.RESTRICTED_FILE,
                1,
                "ARCHIVE CLERK MEMO (EVELYN D'SOUZA):\n\"Seven statements were logged. Six were left open for review. The seventh was sealed before morning.\nYou are looking in the wrong place. Check the building where it all began.\"",
                "Unlocks Ashwood Residency (Level 2).",
                "DOC_SEALED"
        ));
        register(new EvidenceItem(
                "EV_VISITOR_REGISTER",
                "Ashwood Visitor Register",
                "Raghav Menon's security desk register from the night Elena left.",
                EvidenceCategory.LOGBOOK,
                2,
                "ASHWOOD RESIDENCY VISITOR LOG:\n- Visitor A: 7:10 PM (Delivery)\n- Visitor B: 7:35 PM (Guest - Apt 2B)\n- [REDACTED / ANOMALY]: 8:05 PM (30 minutes after Visitor B — Visitor C entry altered)\n- Visitor D: 8:40 PM (Resident return)\n\nMargin note: 'Do not enter actual departure time.'",
                "Proves Raghav falsified the 8:05 PM visitor-register entry to conceal Elena's departure.",
                "DOC_REGISTER"
        ));
        register(new EvidenceItem(
                "EV_CCTV_LOG",
                "Security Camera Diagnostic Sheet",
                "Four-camera status printout from Ashwood's security monitor bank.",
                EvidenceCategory.LOGBOOK,
                2,
                "CAM-01 MAIN LOBBY: ONLINE (Continuous)\nCAM-02 FRONT GATE: ONLINE (Continuous)\nCAM-03 SERVICE STAIRCASE: OFFLINE 7:55 PM - 8:25 PM (Manual override)\nCAM-04 REAR COURTYARD: ONLINE (Obstructed view)\n\nNote: Override switch accessed with manager key.",
                "Proves Thomas Reed disabled the corridor/service-staircase camera.",
                "DOC_CCTV"
        ));
        register(new EvidenceItem(
                "EV_BLUE_UMBRELLA_PHOTO",
                "Photograph: Elena's Blue Umbrella",
                "Evidence photograph matching Noor Patel's description from that rainy night.",
                EvidenceCategory.PHOTOGRAPH,
                2,
                "Noor Patel reported seeing someone hurrying toward the rear gate carrying Elena's blue umbrella—identifiable by the small white triangular mark painted near its wooden handle.",
                "Confirms someone escorted Elena away under her blue umbrella.",
                "PHOTO_UMBRELLA"
        ));
        register(new EvidenceItem(
                "EV_SERVICE_PASSAGE_KEYLOG",
                "Service Passage & Gate Inspection Note",
                "Raghav's confession note after the security office contradictions are exposed.",
                EvidenceCategory.DOCUMENT,
                2,
                "\"The camera was shut off from inside the building, and the service passage latch was unlocked from the maintenance side. I didn't see her disappear. I saw her leave.\"",
                "Unlocks Elena's Former Apartment (Level 3).",
                "DOC_PASSAGE"
        ));
        register(new EvidenceItem(
                "EV_MAINTENANCE_RECORD",
                "Ashwood Maintenance Work Record",
                "Log signed by Daniel Price contradicting the public witness statements.",
                EvidenceCategory.LOGBOOK,
                3,
                "MAINTENANCE RECORD — SERVICE PASSAGE:\n8:00 PM: Rear service corridor latch unbolted by Daniel Price.\nContrast with official statements:\n- Thomas claimed the service passage was locked all evening.\n- Raghav claimed the rear gate remained closed after 8:00 PM.\n- Daniel claimed no maintenance was scheduled.",
                "Proves all six witnesses coordinated alibis to protect Elena's exit.",
                "DOC_MAINT"
        ));
        register(new EvidenceItem(
                "EV_ELENA_CALENDAR",
                "Elena's Wall Calendar & Diary Page",
                "A marked month from seven years ago with circled weekdays.",
                EvidenceCategory.PERSONAL_ITEM,
                3,
                "Repeated weekday initials match diary margin letters:\nT-R-U-S-T  T-H-E  L-E-T-T-E-R.\n\nMargin note beside Friday: 'He won't ask why. He'll just be at the stairs.'",
                "Points directly to Elena's hidden personal letter.",
                "DOC_CALENDAR"
        ));
        register(new EvidenceItem(
                "EV_ELENA_PERSONAL_LETTER",
                "Elena's Reconstructed Letter",
                "Kept safe by Maya Sen for seven years inside Elena's apartment.",
                EvidenceCategory.PERSONAL_ITEM,
                3,
                "\"Maya, if anything ever happens before I can reach out, know I chose to go. Thomas cut the feed, Daniel opened the passage, and Raghav covered the book.\nAnd the one waiting by the old staircase—he promised to help me leave and keep my name buried until it is safe.\"",
                "Reveals Elena left voluntarily with someone she trusted completely; unlocks Level 4.",
                "DOC_LETTER"
        ));
        register(new EvidenceItem(
                "EV_SAFE_CASE_FILE",
                "Protected Seventh Witness Dossier",
                "Recovered from the Courthouse Basement safe using code 713.",
                EvidenceCategory.RESTRICTED_FILE,
                4,
                "COURTHOUSE VAULT — CASE A-111 ADDENDUM:\nOriginal Closure Report + Confidential Correspondence + Restricted Statement.\nStatus: SEALED UNDER PROTECTION by Inspector Dev Malhotra.\nAddressed to: ALEX ROWAN.",
                "Proves the seventh statement was preserved for Alex.",
                "DOC_VAULT"
        ));
        register(new EvidenceItem(
                "EV_COURTHOUSE_TAPE",
                "Basement Interrogation Tape Segment",
                "Reel-to-reel audio recovered from Dev's investigation room.",
                EvidenceCategory.AUDIO,
                4,
                "TRANSCRIPT:\nVoice 1 (Dev): \"She is not being taken. She is leaving.\"\nVoice 2: \"Then who is helping her?\"\nVoice 1 (Dev): \"Someone who promised they would.\"\n\nElena's Voice Clip: \"Alex, if you are listening to this, it means you finally came back.\"",
                "Unlocks the Original Interrogation Room (Level 5).",
                "DOC_TAPE"
        ));
        register(new EvidenceItem(
                "EV_ALEX_SEALED_STATEMENT",
                "Alex Rowan's Sealed Statement",
                "The protected seventh witness testimony kept in the interrogation room.",
                EvidenceCategory.RESTRICTED_FILE,
                5,
                "\"I confirm that Elena Vale was not taken from Ashwood Residency. I confirm that she left voluntarily. I helped her leave. I agreed to protect her identity. I understand that my statement must remain confidential until she is safe.\"",
                "Confirms Alex Rowan is the seventh witness.",
                "DOC_FINAL_STMT"
        ));
        register(new EvidenceItem(
                "EV_FINAL_PHOTO_MEMORY",
                "Alex & Elena — Ashwood Residency",
                "A photograph of Alex and Elena standing outside Ashwood Residency seven years earlier.",
                EvidenceCategory.PHOTOGRAPH,
                5,
                "FRONT: Alex Rowan and Elena Vale outside Ashwood Residency seven years earlier.\nBACK INSCRIPTION: \"Some promises are worth remembering.\"",
                "Final keepsake completing the investigation.",
                "PHOTO_FINAL"
        ));
    }

    private EvidenceRegistry() {}

    private static void register(EvidenceItem item) {
        ITEMS.put(item.getId(), item);
    }

    public static EvidenceItem get(String id) {
        return ITEMS.get(id);
    }

    public static Collection<EvidenceItem> all() {
        return Collections.unmodifiableCollection(ITEMS.values());
    }
}
